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

    const val ADMIN_PREFIX = "admin/"
    const val ADMIN_RESEARCH = "admin/riset"
    const val ADMIN_RESEARCH_ADD = "admin/riset/tambah"
    const val ADMIN_RESEARCH_EDIT = "admin/riset/edit/{$RESEARCH_DETAIL_ARG}"

    const val ADMIN_PUBLICATIONS = "admin/publikasi"
    const val ADMIN_PUBLICATION_ADD = "admin/publikasi/tambah"
    const val ADMIN_PUBLICATION_ID_ARG = "publicationId"
    const val ADMIN_PUBLICATION_EDIT = "admin/publikasi/edit/{$ADMIN_PUBLICATION_ID_ARG}"

    const val ADMIN_NEWS = "admin/berita"
    const val ADMIN_NEWS_ADD = "admin/berita/tambah"
    const val ADMIN_NEWS_EDIT = "admin/berita/edit/{$NEWS_DETAIL_ARG}"

    const val ADMIN_ACHIEVEMENTS = "admin/prestasi"
    const val ADMIN_ACHIEVEMENT_ADD = "admin/prestasi/tambah"
    const val ADMIN_ACHIEVEMENT_EDIT = "admin/prestasi/edit/{$ACHIEVEMENT_DETAIL_ARG}"

    fun researchDetail(researchId: Int): String = "riset/$researchId"
    fun newsDetail(newsId: Int): String = "berita/$newsId"
    fun achievementDetail(achievementId: Int): String = "prestasi/$achievementId"

    fun adminResearchEdit(researchId: Int): String = "admin/riset/edit/$researchId"
    fun adminPublicationEdit(publicationId: Int): String = "admin/publikasi/edit/$publicationId"
    fun adminNewsEdit(newsId: Int): String = "admin/berita/edit/$newsId"
    fun adminAchievementEdit(achievementId: Int): String = "admin/prestasi/edit/$achievementId"

    fun isAdminRoute(route: String?): Boolean = route?.startsWith(ADMIN_PREFIX) == true
}
