package com.semcurtos

import org.junit.Assert.assertEquals
import org.junit.Test

class EnderecosTest {
    @Test
    fun separaCurtosDoResto() {
        val curtos = listOf(
            "m.youtube.com/shorts/Q1hQkU4zV6g",
            "https://www.youtube.com/@MrBeast/shorts",
            "instagram.com/reels/",
            "www.instagram.com/instagram/reel/DhTF1cXBg-z",
            "facebook.com/share/r/abc/",
            "tiktok.com",
            "vm.tiktok.com/abc",
        )
        val normais = listOf(
            "m.youtube.com",
            "m.youtube.com/watch?v=dQw4w9WgXcQ",
            "m.youtube.com/results?search_query=shorts",
            "instagram.com/reelsbrasil/",
            "naotiktok.com",
            "loja.com/shorts/",
            "shorts youtube",
        )
        curtos.forEach { assertEquals(it, true, enderecoCurto(it)) }
        normais.forEach { assertEquals(it, false, enderecoCurto(it)) }
    }
}
