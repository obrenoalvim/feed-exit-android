package com.feedexit

data class Uso(val dia: Long, val ms: Long) {
    fun em(hoje: Long) = if (dia == hoje) this else Uso(hoje, 0)
    fun mais(tempo: Long) = copy(ms = ms + tempo)
    fun cabeEm(minutos: Int) = ms < minutos * 60_000L
}

fun acabouOTempo(limiteMinutos: Int, usoDeHoje: Uso) = limiteMinutos > 0 && !usoDeHoje.cabeEm(limiteMinutos)
