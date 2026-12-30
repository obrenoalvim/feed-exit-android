package com.feedexit

const val CAIXA_DE_COMENTARIO = "layout_comment_thread_edittext_multiline"
private const val SUGESTAO = "suggested_title"
private val PARTES_DA_CONVERSA = listOf("sender_username_or_fullname", "sender_timestamp", "reply_bar_edittext")

fun veioDeConversa(comentando: Boolean, mostra: (String) -> Boolean) =
    !mostra(SUGESTAO) && (comentando || PARTES_DA_CONVERSA.any(mostra))
