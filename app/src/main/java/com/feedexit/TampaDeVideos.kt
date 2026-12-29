package com.feedexit

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.util.TypedValue
import android.view.View
import android.view.WindowManager
import android.view.WindowManager.LayoutParams

private const val TAMANHO_DO_TEXTO_SP = 16f

class TampaDeVideos(private val servico: AccessibilityService) {
    private val janelas = servico.getSystemService(WindowManager::class.java)
    private var tampa: Tampa? = null
    val visivel get() = tampa != null

    fun cobrir(areas: List<Rect>): Boolean {
        if (areas.isEmpty()) {
            tirar()
            return false
        }
        val atual = tampa ?: Tampa(servico).also {
            janelas.addView(it, medidas())
            tampa = it
        }
        val mudou = atual.areas != areas
        if (mudou) {
            atual.areas = areas
            atual.invalidate()
        }
        return mudou
    }

    fun tirar() {
        tampa?.let(janelas::removeViewImmediate)
        tampa = null
    }

    private fun medidas() = LayoutParams(
        LayoutParams.MATCH_PARENT,
        LayoutParams.MATCH_PARENT,
        LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        LayoutParams.FLAG_NOT_FOCUSABLE or LayoutParams.FLAG_NOT_TOUCHABLE or LayoutParams.FLAG_LAYOUT_IN_SCREEN or LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
    ).apply {
        layoutInDisplayCutoutMode = LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        fitInsetsTypes = 0
    }
}

private class Tampa(contexto: Context) : View(contexto) {
    var areas = emptyList<Rect>()
    private val fundo = Paint().apply { color = contexto.getColor(R.color.tampa_fundo) }
    private val texto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = contexto.getColor(R.color.tampa_texto)
        textAlign = Paint.Align.CENTER
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, TAMANHO_DO_TEXTO_SP, resources.displayMetrics)
    }
    private val aviso = contexto.getString(R.string.video_bloqueado)

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onDraw(tela: Canvas) = areas.forEach {
        tela.drawRect(it, fundo)
        if (it.height() > 3 * texto.textSize) tela.drawText(aviso, it.exactCenterX(), it.exactCenterY(), texto)
    }
}
