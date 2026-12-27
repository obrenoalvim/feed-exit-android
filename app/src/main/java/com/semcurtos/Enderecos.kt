package com.semcurtos

private val CAMINHOS_CURTOS = listOf(
    Regex("""(.+\.)?youtube\.com/(.+/)?shorts([/?].*)?"""),
    Regex("""(.+\.)?instagram\.com/([^/]+/)?reels?([/?].*)?"""),
    Regex("""(.+\.)?facebook\.com/(([^/]+/)?reels?|share/r)([/?].*)?"""),
    Regex("""(.+\.)?snapchat\.com/(.+/)?spotlight([/?].*)?"""),
    Regex("""(.+\.)?(tiktok\.com|kwai\.com|kwai-video\.com|likee\.video|sv\.shopee\.com\.br)([/?].*)?"""),
)

fun enderecoCurto(endereco: String): Boolean {
    val limpo = endereco.substringAfter("://")
    return CAMINHOS_CURTOS.any { it.matches(limpo) }
}
