package com.feedexit

import android.Manifest.permission.POST_NOTIFICATIONS
import android.Manifest.permission.WRITE_SECURE_SETTINGS
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Build
import android.os.SystemClock
import android.provider.Settings

private const val CANAL = "pausa"
private const val AVISO = 1
private const val DURACAO_DA_PAUSA_MS = 5 * 60_000L

val Context.podeReligar get() = checkSelfPermission(WRITE_SECURE_SETTINGS) == PERMISSION_GRANTED

val Context.podeAvisar
    get() = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || checkSelfPermission(POST_NOTIFICATIONS) == PERMISSION_GRANTED

private val Context.volta
    get() = PendingIntent.getBroadcast(this, 0, Intent(this, VoltaDaPausa::class.java), PendingIntent.FLAG_IMMUTABLE)

fun Context.comecarPausa() {
    pausadoParaBanco = true
    avisarPausa()
    getSystemService(AlarmManager::class.java)
        .setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, SystemClock.elapsedRealtime() + DURACAO_DA_PAUSA_MS, volta)
}

fun Context.terminarPausa() {
    pausadoParaBanco = false
    getSystemService(AlarmManager::class.java).cancel(volta)
    getSystemService(NotificationManager::class.java).cancel(AVISO)
}

fun Context.religar() {
    val servico = ComponentName(this, FeedExitService::class.java).flattenToString()
    val ligados = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        .orEmpty().split(':').filter { it.isNotEmpty() }.toSet()
    Settings.Secure.putString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, (ligados + servico).joinToString(":"))
    Settings.Secure.putInt(contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
}

private fun Context.avisarPausa() {
    if (!podeAvisar) return
    val avisos = getSystemService(NotificationManager::class.java)
    avisos.createNotificationChannel(NotificationChannel(CANAL, getString(R.string.canal_pausa), NotificationManager.IMPORTANCE_DEFAULT))
    val abrir = PendingIntent.getActivity(this, 0, Intent(this, TelaPrincipal::class.java), PendingIntent.FLAG_IMMUTABLE)
    avisos.notify(
        AVISO,
        Notification.Builder(this, CANAL)
            .setSmallIcon(R.drawable.aviso)
            .setContentTitle(getString(R.string.pausado))
            .setContentText(getString(if (podeReligar) R.string.aviso_volta_sozinho else R.string.aviso_religue))
            .setContentIntent(abrir)
            .build(),
    )
}

class VoltaDaPausa : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!context.pausadoParaBanco) return
        if (context.podeReligar) context.religar() else context.avisarPausa()
    }
}
