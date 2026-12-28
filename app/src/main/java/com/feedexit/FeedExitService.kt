package com.feedexit

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate

private const val INSTAGRAM = "com.instagram.android"
private const val YOUTUBE = "com.google.android.youtube"
private const val ESPERA_ENTRE_SAIDAS_MS = 700L
private const val INTERVALO_DO_RELOGIO_MS = 1_000L

var servico by mutableStateOf<FeedExitService?>(null)
    private set

class FeedExitService : AccessibilityService() {
    private val relogio = Handler(Looper.getMainLooper())
    private var ultimaSaida = 0L
    private var vistoEm: Long? = null

    override fun onServiceConnected() {
        servico = this
        terminarPausa()
        observarBancos()
        relogio.postDelayed({ if (rootInActiveWindow?.packageName?.toString() in bancos) pausarParaBanco() }, INTERVALO_DO_RELOGIO_MS)
    }

    override fun onDestroy() {
        relogio.removeCallbacksAndMessages(null)
        servico = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(evento: AccessibilityEvent) {
        if (evento.packageName?.toString() in bancos) pausarParaBanco() else conferirTela()
    }

    override fun onInterrupt() = Unit

    fun observarBancos() {
        serviceInfo = serviceInfo.apply { packageNames = (APPS_DE_VIDEO + bancos).toTypedArray() }
    }

    fun pausarParaBanco() {
        if (pausadoParaBanco) return
        comecarPausa()
        disableSelf()
        Log.i("FeedExit", "pausou para o banco")
    }

    private fun conferirTela() {
        relogio.removeCallbacksAndMessages(null)
        if (!getSystemService(PowerManager::class.java).isInteractive) return
        if (SystemClock.uptimeMillis() - ultimaSaida < ESPERA_ENTRE_SAIDAS_MS) return
        val tela = rootInActiveWindow ?: return
        val foiParaConversas = tela.packageName?.toString() == INSTAGRAM && soConversas && irParaConversas(tela)
        val sair = if (foiParaConversas) null else saidaDoCurto(tela)
        if (sair != null && aindaPodeVer()) {
            relogio.postDelayed(::conferirTela, INTERVALO_DO_RELOGIO_MS)
            return
        }
        vistoEm = null
        if (!foiParaConversas && sair?.invoke() != true) return
        ultimaSaida = SystemClock.uptimeMillis()
        Log.i("FeedExit", "saiu de ${tela.packageName}")
    }

    private fun saidaDoCurto(tela: AccessibilityNodeInfo): (() -> Boolean)? {
        val voltar = { performGlobalAction(GLOBAL_ACTION_BACK) }
        val irParaInicio = { performGlobalAction(GLOBAL_ACTION_HOME) }
        val fecharReels = { sairDoReels(tela) }
        return when (tela.packageName?.toString()) {
            INSTAGRAM -> when {
                tela.mostra("$INSTAGRAM:id/clips_viewer_view_pager") -> fecharReels.takeUnless { videoDeConversaLiberado(tela) }
                tela.mostra("$INSTAGRAM:id/context_menu_options_list") -> voltar.takeIf { previaDeVideo() }
                else -> null
            }
            YOUTUBE -> voltar.takeIf { tela.mostra("$YOUTUBE:id/reel_recycler") }
            in NAVEGADORES -> voltar.takeIf { tela.abriuEnderecoCurto() }
            in APPS_SO_DE_CURTOS -> irParaInicio
            else -> null
        }
    }

    private fun aindaPodeVer(): Boolean {
        val limite = limiteMinutos
        if (limite == 0) return false
        val agora = SystemClock.uptimeMillis()
        val passou = vistoEm?.let { agora - it } ?: 0
        if (passou in 1 until INTERVALO_DO_RELOGIO_MS) return true
        vistoEm = agora
        val usoDeHoje = uso.em(LocalDate.now().toEpochDay()).mais(passou.coerceAtMost(2 * INTERVALO_DO_RELOGIO_MS))
        uso = usoDeHoje
        return usoDeHoje.cabeEm(limite)
    }

    private fun sairDoReels(tela: AccessibilityNodeInfo): Boolean {
        val naAbaReels = tela.visivel("$INSTAGRAM:id/clips_tab")?.isSelected == true
        val inicio = tela.visivel("$INSTAGRAM:id/feed_tab")
        if (naAbaReels && inicio?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) return true
        return performGlobalAction(GLOBAL_ACTION_BACK)
    }

    private fun irParaConversas(tela: AccessibilityNodeInfo): Boolean {
        val conversas = tela.visivel("$INSTAGRAM:id/direct_tab") ?: return false
        return !conversas.isSelected && conversas.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun videoDeConversaLiberado(tela: AccessibilityNodeInfo) =
        liberarConversas && tela.mostra("$INSTAGRAM:id/sender_username_or_fullname")

    private fun previaDeVideo() = windows
        .firstNotNullOfOrNull { it.root?.visivel("$INSTAGRAM:id/peek_container") }
        ?.mostra("$INSTAGRAM:id/row_feed_photo_imageview") == false

    private fun AccessibilityNodeInfo.visivel(id: String) =
        findAccessibilityNodeInfosByViewId(id).firstOrNull { it.isVisibleToUser }

    private fun AccessibilityNodeInfo.mostra(id: String) = visivel(id) != null

    private fun AccessibilityNodeInfo.abriuEnderecoCurto(): Boolean {
        val barra = findAccessibilityNodeInfosByViewId("$packageName:id/url_bar").firstOrNull() ?: return false
        return !barra.isFocused && enderecoCurto(barra.text?.toString().orEmpty())
    }

    companion object {
        private val NAVEGADORES = setOf("com.brave.browser", "com.android.chrome")
        private val APPS_SO_DE_CURTOS = setOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill", "com.kwai.video")
        val APPS_DE_VIDEO = NAVEGADORES + APPS_SO_DE_CURTOS + INSTAGRAM + YOUTUBE
    }
}
