package com.feedexit

import org.junit.Assert.assertEquals
import org.junit.Test

class VideoDeConversaTest {
    private fun veio(vararg naTela: String, comentando: Boolean = false) = veioDeConversa(comentando) { it in naTela }

    @Test
    fun videoRecebidoFicaAberto() {
        assertEquals(true, veio("sender_username_or_fullname", "sender_timestamp", "reply_bar_edittext"))
    }

    @Test
    fun segurarParaAcelerarOuComentarNaoFecha() {
        assertEquals(true, veio("reply_bar_edittext"))
        assertEquals(true, veio(comentando = true))
    }

    @Test
    fun sugestaoDepoisDoVideoRecebidoFecha() {
        assertEquals(false, veio())
        assertEquals(false, veio("sender_username_or_fullname", "reply_bar_edittext", "suggested_title"))
        assertEquals(false, veio("suggested_title", comentando = true))
    }
}
