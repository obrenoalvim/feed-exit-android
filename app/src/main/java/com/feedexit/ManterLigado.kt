package com.feedexit

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.Process
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import androidx.annotation.StringRes

private const val CANAL = "parado"
private const val AVISO = 2
private const val INTERVALO_MS = 15 * 60_000L
private const val ESPERA_DO_SERVICO_MS = 5_000L
private const val INICIO_AUTOMATICO_NO_HYPEROS = 10008

val Context.servicoCaiu get() = servico == null && ComponentName(this, FeedExitService::class.java) in servicosLigados

val Context.semRestricaoDeBateria get() = getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName)

val Context.inicioAutomaticoDesligado
    get() = runCatching {
        AppOpsManager::class.java
            .getMethod("checkOpNoThrow", Int::class.java, Int::class.java, String::class.java)
            .invoke(getSystemService(AppOpsManager::class.java), INICIO_AUTOMATICO_NO_HYPEROS, Process.myUid(), packageName) != AppOpsManager.MODE_ALLOWED
    }.getOrDefault(false) && telaDeInicioAutomatico.resolveActivity(packageManager) != null

val telaDeInicioAutomatico: Intent
    get() = Intent().setClassName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")

val Context.pedidoDeBateria: Intent
    @SuppressLint("BatteryLife")
    get() = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName"))

fun Context.agendarVigia() {
    val vigia = PendingIntent.getBroadcast(this, 0, Intent(this, VigiaDoServico::class.java), PendingIntent.FLAG_IMMUTABLE)
    getSystemService(AlarmManager::class.java)
        .setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, SystemClock.elapsedRealtime() + INTERVALO_MS, vigia)
}

fun Context.tirarAvisoDeParada() = getSystemService(NotificationManager::class.java).cancel(AVISO)

fun Context.avisarInicioAutomatico() {
    if (inicioAutomaticoDesligado) avisar(R.string.sem_inicio_automatico, R.string.aviso_inicio_automatico)
}

private fun Context.avisar(@StringRes titulo: Int, @StringRes texto: Int) {
    if (!podeAvisar) return
    val avisos = getSystemService(NotificationManager::class.java)
    avisos.createNotificationChannel(NotificationChannel(CANAL, getString(R.string.canal_parado), NotificationManager.IMPORTANCE_HIGH))
    val abrir = PendingIntent.getActivity(this, 0, Intent(this, TelaPrincipal::class.java), PendingIntent.FLAG_IMMUTABLE)
    avisos.notify(
        AVISO,
        Notification.Builder(this, CANAL)
            .setSmallIcon(R.drawable.aviso)
            .setContentTitle(getString(titulo))
            .setContentText(getString(texto))
            .setContentIntent(abrir)
            .setAutoCancel(true)
            .build(),
    )
}

class VigiaDoServico : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val espera = goAsync()
        context.agendarVigia()
        if (intent.action == Intent.ACTION_BOOT_COMPLETED && context.pausadoParaBanco) context.sairDaPausa()
        Handler(Looper.getMainLooper()).postDelayed({
            if (context.servicoCaiu) {
                Log.i("FeedExit", "servico caiu, religa sozinho: ${context.podeReligar}")
                if (context.podeReligar) context.religar() else context.avisar(R.string.parado, R.string.aviso_parado)
            }
            espera.finish()
        }, ESPERA_DO_SERVICO_MS)
    }
}
