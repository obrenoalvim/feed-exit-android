package com.feedexit

import android.Manifest.permission.POST_NOTIFICATIONS
import android.Manifest.permission.WRITE_SECURE_SETTINGS
import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import androidx.annotation.StringRes

private const val CANAL = "pausa"
private const val AVISO = 1
private const val DURACAO_DA_PAUSA_MS = 5 * 60_000L
private const val JANELA_DE_USO_MS = 60 * 60_000L
private const val INTERVALO_DA_VIGIA_MS = 3_000L
private const val ESPERA_FORA_DO_BANCO_MS = 60_000L
private const val ESPERA_PARA_RELIGAR_MS = 3_000L
private const val TENTATIVAS_DE_RELIGAR = 3
private const val ESPERA_DO_RECEPTOR_MS = 9_000L
private const val TEMPO_PARA_RELIGAR_MS = ESPERA_PARA_RELIGAR_MS * 2 * TENTATIVAS_DE_RELIGAR

val Context.podeReligar get() = checkSelfPermission(WRITE_SECURE_SETTINGS) == PERMISSION_GRANTED

val Context.podeAvisar
    get() = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || checkSelfPermission(POST_NOTIFICATIONS) == PERMISSION_GRANTED

private val Context.volta
    get() = PendingIntent.getBroadcast(this, 0, Intent(this, VoltaDaPausa::class.java), PendingIntent.FLAG_IMMUTABLE)

private val Context.componente get() = ComponentName(this, FeedExitService::class.java)

private fun Context.mudarComponente(estado: Int) =
    packageManager.setComponentEnabledSetting(componente, estado, PackageManager.DONT_KILL_APP)

fun Context.pausarParaBanco() {
    if (pausadoParaBanco) return
    comecarPausa()
    servico?.disableSelf()
    mudarComponente(PackageManager.COMPONENT_ENABLED_STATE_DISABLED)
    Log.i("FeedExit", "pausou para o banco")
}

fun Context.sairDaPausa() {
    pausadoParaBanco = false
    mudarComponente(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
    if (podeReligar) religar() else avisarPausa()
    Log.i("FeedExit", "saiu da pausa, religa sozinho: $podeReligar")
}

private fun Context.comecarPausa() {
    pausadoParaBanco = true
    if (podeVerApps) startForegroundService(Intent(this, VigiaDoBanco::class.java)) else avisarPausa()
    agendarVolta()
}

private fun Context.agendarVolta() {
    getSystemService(AlarmManager::class.java)
        .setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, SystemClock.elapsedRealtime() + DURACAO_DA_PAUSA_MS, volta)
}

fun Context.terminarPausa() {
    pausadoParaBanco = false
    getSystemService(AlarmManager::class.java).cancel(volta)
    getSystemService(NotificationManager::class.java).cancel(AVISO)
}

val Context.podeVerApps
    get() = getSystemService(AppOpsManager::class.java)
        .unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName) == AppOpsManager.MODE_ALLOWED

fun Context.bancoAberto(): Boolean {
    val agora = System.currentTimeMillis()
    val eventos = getSystemService(UsageStatsManager::class.java).queryEvents(agora - JANELA_DE_USO_MS, agora)
    val evento = UsageEvents.Event()
    var naFrente: String? = null
    while (eventos.getNextEvent(evento)) {
        if (evento.eventType == UsageEvents.Event.ACTIVITY_RESUMED) naFrente = evento.packageName
    }
    return naFrente in bancos
}

val Context.servicosLigados
    get() = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        .orEmpty().split(':').mapNotNull(ComponentName::unflattenFromString).toSet()

private fun Context.gravarServicos(servicos: Set<ComponentName>) = Settings.Secure.putString(
    contentResolver,
    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
    servicos.joinToString(":") { it.flattenToString() },
)

fun Context.religar(tentativas: Int = TENTATIVAS_DE_RELIGAR) {
    if (servico != null || tentativas == 0) return
    if (servicoCaiu) gravarServicos(servicosLigados - componente)
    Handler(Looper.getMainLooper()).postDelayed({
        gravarServicos(servicosLigados + componente)
        Settings.Secure.putInt(contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
        Handler(Looper.getMainLooper()).postDelayed({ religar(tentativas - 1) }, ESPERA_PARA_RELIGAR_MS)
    }, ESPERA_PARA_RELIGAR_MS)
}

private fun Context.avisarPausa() {
    if (podeAvisar) getSystemService(NotificationManager::class.java).notify(AVISO, avisoDePausa(R.string.aviso_religue))
}

private fun Context.avisoDePausa(@StringRes texto: Int): Notification {
    getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(CANAL, getString(R.string.canal_pausa), NotificationManager.IMPORTANCE_DEFAULT))
    val abrir = PendingIntent.getActivity(this, 0, Intent(this, TelaPrincipal::class.java), PendingIntent.FLAG_IMMUTABLE)
    return Notification.Builder(this, CANAL)
        .setSmallIcon(R.drawable.aviso)
        .setContentTitle(getString(R.string.pausado))
        .setContentText(getString(texto))
        .setContentIntent(abrir)
        .build()
}

class VoltaDaPausa : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!context.pausadoParaBanco) return
        if (context.podeVerApps && context.bancoAberto()) return context.agendarVolta()
        context.sairDaPausa()
        val espera = goAsync()
        Handler(Looper.getMainLooper()).postDelayed(espera::finish, ESPERA_DO_RECEPTOR_MS)
    }
}

class VigiaDoBanco : Service() {
    private val relogio = Handler(Looper.getMainLooper())
    private var foraDesde: Long? = null

    override fun onBind(intent: Intent) = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(AVISO, avisoDePausa(if (podeReligar) R.string.aviso_volta_sozinho else R.string.aviso_religue))
        relogio.removeCallbacksAndMessages(null)
        foraDesde = null
        relogio.postDelayed(::conferirBanco, INTERVALO_DA_VIGIA_MS)
        return START_NOT_STICKY
    }

    override fun onDestroy() = relogio.removeCallbacksAndMessages(null)

    private fun conferirBanco() {
        val agora = SystemClock.elapsedRealtime()
        foraDesde = if (bancoAberto()) null else foraDesde ?: agora
        val saiu = foraDesde?.let { agora - it >= ESPERA_FORA_DO_BANCO_MS } == true
        if (!saiu && pausadoParaBanco) {
            relogio.postDelayed(::conferirBanco, INTERVALO_DA_VIGIA_MS)
            return
        }
        if (!podeReligar) stopForeground(STOP_FOREGROUND_REMOVE)
        if (pausadoParaBanco) sairDaPausa()
        relogio.postDelayed(::stopSelf, if (podeReligar) TEMPO_PARA_RELIGAR_MS else 0)
    }
}
