package com.feedexit

import android.content.Context
import java.time.LocalDate

private const val LIBERAR_CONVERSAS = "liberar_conversas"
private const val SO_CONVERSAS = "so_conversas"
private const val LIMITE = "limite:"
private const val USO_DIA = "uso_dia:"
private const val USO_MS = "uso_ms:"
private const val BANCOS = "bancos"
private const val PAUSADO_PARA_BANCO = "pausado_para_banco"

private val Context.preferencias get() = getSharedPreferences("preferencias", Context.MODE_PRIVATE)

var Context.liberarConversas: Boolean
    get() = preferencias.getBoolean(LIBERAR_CONVERSAS, true)
    set(valor) = preferencias.edit().putBoolean(LIBERAR_CONVERSAS, valor).apply()

var Context.soConversas: Boolean
    get() = preferencias.getBoolean(SO_CONVERSAS, false)
    set(valor) = preferencias.edit().putBoolean(SO_CONVERSAS, valor).apply()

fun Context.limiteDe(pacote: String) = preferencias.getInt(LIMITE + pacote, 0)

fun Context.mudarLimite(pacote: String, minutos: Int) = preferencias.edit().putInt(LIMITE + pacote, minutos).apply()

fun Context.usoDeHoje(pacote: String) =
    Uso(preferencias.getLong(USO_DIA + pacote, 0), preferencias.getLong(USO_MS + pacote, 0)).em(LocalDate.now().toEpochDay())

fun Context.guardarUso(pacote: String, uso: Uso) =
    preferencias.edit().putLong(USO_DIA + pacote, uso.dia).putLong(USO_MS + pacote, uso.ms).apply()

var Context.bancos: Set<String>
    get() = preferencias.getStringSet(BANCOS, null).orEmpty()
    set(valor) = preferencias.edit().putStringSet(BANCOS, valor).apply()

var Context.pausadoParaBanco: Boolean
    get() = preferencias.getBoolean(PAUSADO_PARA_BANCO, false)
    set(valor) = preferencias.edit().putBoolean(PAUSADO_PARA_BANCO, valor).apply()
