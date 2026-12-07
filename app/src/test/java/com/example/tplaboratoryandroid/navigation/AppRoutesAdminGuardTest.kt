package com.example.tplaboratoryandroid.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppRoutesAdminGuardTest {

    @Test
    fun visitorRoutesAreNotMarkedAsAdminRoutes() {
        assertFalse(AppRoutes.isAdminRoute(AppRoutes.HOME))
        assertFalse(AppRoutes.isAdminRoute(AppRoutes.RESEARCH_CATALOG))
        assertFalse(AppRoutes.isAdminRoute(AppRoutes.researchDetail(1)))
        assertFalse(AppRoutes.isAdminRoute(AppRoutes.PUBLICATIONS))
        assertFalse(AppRoutes.isAdminRoute(AppRoutes.NEWS))
        assertFalse(AppRoutes.isAdminRoute(AppRoutes.newsDetail(2)))
        assertFalse(AppRoutes.isAdminRoute(AppRoutes.ACHIEVEMENTS))
        assertFalse(AppRoutes.isAdminRoute(AppRoutes.achievementDetail(3)))
        assertFalse(AppRoutes.isAdminRoute(AppRoutes.ACCOUNT))
        assertFalse(AppRoutes.isAdminRoute(AppRoutes.LOGIN))
        assertFalse(AppRoutes.isAdminRoute(null))
    }

    @Test
    fun adminRoutesAreMarkedAsProtected() {
        assertTrue(AppRoutes.isAdminRoute(AppRoutes.ADMIN_RESEARCH))
        assertTrue(AppRoutes.isAdminRoute(AppRoutes.ADMIN_RESEARCH_ADD))
        assertTrue(AppRoutes.isAdminRoute(AppRoutes.adminResearchEdit(10)))
        assertTrue(AppRoutes.isAdminRoute(AppRoutes.ADMIN_PUBLICATIONS))
        assertTrue(AppRoutes.isAdminRoute(AppRoutes.ADMIN_PUBLICATION_ADD))
        assertTrue(AppRoutes.isAdminRoute(AppRoutes.adminPublicationEdit(20)))
        assertTrue(AppRoutes.isAdminRoute(AppRoutes.ADMIN_NEWS))
        assertTrue(AppRoutes.isAdminRoute(AppRoutes.ADMIN_NEWS_ADD))
        assertTrue(AppRoutes.isAdminRoute(AppRoutes.adminNewsEdit(30)))
        assertTrue(AppRoutes.isAdminRoute(AppRoutes.ADMIN_ACHIEVEMENTS))
        assertTrue(AppRoutes.isAdminRoute(AppRoutes.ADMIN_ACHIEVEMENT_ADD))
        assertTrue(AppRoutes.isAdminRoute(AppRoutes.adminAchievementEdit(40)))
    }

    @Test
    fun adminEditRouteBuildersFormatIdsCorrectly() {
        assertEquals("admin/riset/edit/7", AppRoutes.adminResearchEdit(7))
        assertEquals("admin/publikasi/edit/8", AppRoutes.adminPublicationEdit(8))
        assertEquals("admin/berita/edit/9", AppRoutes.adminNewsEdit(9))
        assertEquals("admin/prestasi/edit/11", AppRoutes.adminAchievementEdit(11))
    }
}
