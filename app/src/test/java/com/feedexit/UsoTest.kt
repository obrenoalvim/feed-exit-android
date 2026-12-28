package com.feedexit

import org.junit.Assert.assertEquals
import org.junit.Test

class UsoTest {
    @Test
    fun limiteAcabaEVoltaNoOutroDia() {
        val quaseNoFim = Uso(dia = 10, ms = 0).em(10).mais(299_999)
        assertEquals(true, quaseNoFim.cabeEm(5))
        val acabou = quaseNoFim.mais(1)
        assertEquals(false, acabou.em(10).cabeEm(5))
        assertEquals(true, acabou.em(11).cabeEm(5))
        assertEquals(false, Uso(10, 0).cabeEm(0))
    }
}
