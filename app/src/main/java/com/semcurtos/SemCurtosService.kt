package com.semcurtos

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

private const val INSTAGRAM = "com.instagram.android"
private const val YOUTUBE = "com.google.android.youtube"
private const val ESPERA_ENTRE_SAIDAS_MS = 700L
private const val LIBERAR_CONVERSAS = "liberar_conversas"
private const val SO_CONVERSAS = "so_conversas"

private val Context.preferencias get() = getSharedPreferences("preferencias", Context.MODE_PRIVATE)

var Context.liberarConversas: Boolean
    get() = preferencias.getBoolean(LIBERAR_CONVERSAS, true)
    set(valor) = preferencias.edit().putBoolean(LIBERAR_CONVERSAS, valor).apply()

var Context.soConversas: Boolean
    get() = preferencias.getBoolean(SO_CONVERSAS, false)
    set(valor) = preferencias.edit().putBoolean(SO_CONVERSAS, valor).apply()

var servicoLigado by mutableStateOf(false)
    private set

class SemCurtosService : AccessibilityService() {
    private var ultimaSaida = 0L

    override fun onServiceConnected() {
        servicoLigado = true
    }

    override fun onDestroy() {
        servicoLigado = false
        super.onDestroy()
    }

    override fun onAccessibilityEvent(evento: AccessibilityEvent) {
        if (SystemClock.uptimeMillis() - ultimaSaida < ESPERA_ENTRE_SAIDAS_MS) return
        val tela = rootInActiveWindow ?: return
        val saiu = when (tela.packageName?.toString()) {
            INSTAGRAM -> when {
                tela.mostra("$INSTAGRAM:id/clips_viewer_view_pager") -> !videoDeConversaLiberado(tela) && sairDoReels(tela)
                tela.mostra("$INSTAGRAM:id/context_menu_options_list") -> previaDeVideo() && performGlobalAction(GLOBAL_ACTION_BACK)
                else -> soConversas && irParaConversas(tela)
            }
            YOUTUBE -> tela.mostra("$YOUTUBE:id/reel_recycler") && performGlobalAction(GLOBAL_ACTION_BACK)
            in NAVEGADORES -> tela.abriuEnderecoCurto() && performGlobalAction(GLOBAL_ACTION_BACK)
            in APPS_SO_DE_CURTOS -> performGlobalAction(GLOBAL_ACTION_HOME)
            else -> false
        }
        if (!saiu) return
        ultimaSaida = SystemClock.uptimeMillis()
        Log.i("SemCurtos", "saiu de ${tela.packageName}")
    }

    override fun onInterrupt() = Unit

    private fun sairDoReels(tela: AccessibilityNodeInfo): Boolean {
        if (soConversas && irParaConversas(tela)) return true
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

    private companion object {
        val NAVEGADORES = setOf("com.brave.browser", "com.android.chrome")
        val APPS_SO_DE_CURTOS = setOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill", "com.kwai.video")
    }
}
