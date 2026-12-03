package com.example.tplaboratoryandroid.navigation

object AppRoutes {
    const val HOME = "beranda"
    const val RESEARCH_CATALOG = "riset"
    const val RESEARCH_DETAIL_ARG = "researchId"
    const val RESEARCH_DETAIL = "riset/{$RESEARCH_DETAIL_ARG}"
    const val PUBLICATIONS = "publikasi"
    const val NEWS = "kabar/berita"
    const val NEWS_DETAIL_ARG = "newsId"
    const val NEWS_DETAIL = "berita/{$NEWS_DETAIL_ARG}"
    const val ACHIEVEMENTS = "kabar/prestasi"
    const val ACHIEVEMENT_DETAIL_ARG = "achievementId"
    const val ACHIEVEMENT_DETAIL = "prestasi/{$ACHIEVEMENT_DETAIL_ARG}"
    const val ACCOUNT = "akun"
    const val LOGIN = "masuk"

    fun researchDetail(researchId: Int): String = "riset/$researchId"
    fun newsDetail(newsId: Int): String = "berita/$newsId"
    fun achievementDetail(achievementId: Int): String = "prestasi/$achievementId"
}
