package com.feedexit

private val CAMINHOS_CURTOS = listOf(
    Regex("""([^/?]+\.)?youtube\.com/([^?]+/)?shorts([/?].*)?"""),
    Regex("""([^/?]+\.)?instagram\.com/([^/]+/)?reels?([/?].*)?"""),
    Regex("""([^/?]+\.)?facebook\.com/(([^/]+/)?reels?|share/r|([^?]*/)?reels_tab)([/?].*)?"""),
    Regex("""([^/?]+\.)?facebook\.com/[^?]*\?(.*&)?sk=reels_tab([&#].*)?"""),
    Regex("""([^/?]+\.)?snapchat\.com/([^?]+/)?spotlight([/?].*)?"""),
    Regex("""([^/?]+\.)?(vk\.com|vk\.ru|vkvideo\.ru)/(clips?(-?\d[\d_]*)?([/?].*)?|[^?]*\?(.*&)?z=clip.*)"""),
    Regex("""([^/?]+\.)?ok\.ru/video/shorts([/?].*)?"""),
    Regex("""([^/?]+\.)?rumble\.com/shorts([/?].*)?"""),
    Regex("""([^/?]+\.)?sharechat\.com/video/feed([/?].*)?"""),
    Regex("""([^/?]+\.)?(tiktok\.com|kwai\.com|kwai-video\.com|likee\.video|sv\.shopee\.com\.br|snackvideo\.com|douyin\.com|iesdouyin\.com|kuaishou\.com|kw\.ai|xiaohongshu\.com|rednote\.com|mojapp\.in|clapperapp\.com|coub\.com|reelshort\.com|dramabox\.com)([/?].*)?"""),
)

fun enderecoCurto(endereco: String): Boolean {
    val limpo = endereco.substringAfter("://")
    return CAMINHOS_CURTOS.any { it.matches(limpo) }
}
