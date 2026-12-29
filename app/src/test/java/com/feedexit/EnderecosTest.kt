package com.feedexit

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
            "facebook.com/profile.php?id=1&sk=reels_tab",
            "vk.com/clip",
            "vk.com/clips",
            "vk.com/clip-123_456",
            "vk.com/clip123_456",
            "vk.com/feed?z=clip-123_456",
            "vk.ru/video-1_2?z=clip",
            "vkvideo.ru/clip-1_2",
            "ok.ru/video/shorts",
            "rumble.com/shorts",
            "sharechat.com/video/feed",
            "snackvideo.com",
            "douyin.com",
            "iesdouyin.com",
            "kuaishou.com",
            "kw.ai",
            "xiaohongshu.com",
            "rednote.com",
            "mojapp.in",
            "clapperapp.com",
            "coub.com",
            "reelshort.com",
            "dramabox.com",
        )
        val normais = listOf(
            "m.youtube.com",
            "m.youtube.com/watch?v=dQw4w9WgXcQ",
            "m.youtube.com/results?search_query=shorts",
            "instagram.com/reelsbrasil/",
            "naotiktok.com",
            "loja.com/shorts/",
            "shorts youtube",
            "m.youtube.com/results?search_query=a/shorts",
            "m.youtube.com/@shorts",
            "snapchat.com/discover?q=a/spotlight",
            "vk.com/clipsbrasil",
            "vk.com/feed",
            "ok.ru/video/123",
            "rumble.com/v123-titulo.html",
            "naodouyin.com",
            "google.com/search?q=www.tiktok.com",
            "google.com/search?q=m.youtube.com/shorts",
        )
        curtos.forEach { assertEquals(it, true, enderecoCurto(it)) }
        normais.forEach { assertEquals(it, false, enderecoCurto(it)) }
    }
}
