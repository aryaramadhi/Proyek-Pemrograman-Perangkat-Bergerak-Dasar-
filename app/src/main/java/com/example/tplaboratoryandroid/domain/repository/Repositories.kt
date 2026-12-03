package com.example.tplaboratoryandroid.domain.repository

import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.domain.model.Achievement
import com.example.tplaboratoryandroid.domain.model.AchievementUpsertInput
import com.example.tplaboratoryandroid.domain.model.AdminProfile
import com.example.tplaboratoryandroid.domain.model.AdminSession
import com.example.tplaboratoryandroid.domain.model.NewsArticle
import com.example.tplaboratoryandroid.domain.model.NewsUpsertInput
import com.example.tplaboratoryandroid.domain.model.PublicationGrant
import com.example.tplaboratoryandroid.domain.model.PublicationUpsertInput
import com.example.tplaboratoryandroid.domain.model.ResearchProject
import com.example.tplaboratoryandroid.domain.model.ResearchUpsertInput
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val sessionFlow: Flow<AdminSession?>
    suspend fun login(email: String, password: String): Resource<AdminSession>
    suspend fun fetchCurrentAdmin(): Resource<AdminProfile>
    suspend fun logout(): Resource<Unit>
    suspend fun clearLocalSession()
}

interface ResearchRepository {
    fun observeResearchProjects(): Flow<List<ResearchProject>>
    fun observeResearchProject(id: Int): Flow<ResearchProject?>
    suspend fun refreshResearchProjects(): Resource<List<ResearchProject>>
    suspend fun fetchResearchProjectDetail(id: Int): Resource<ResearchProject>
    suspend fun createResearchProject(input: ResearchUpsertInput): Resource<ResearchProject>
    suspend fun updateResearchProject(id: Int, input: ResearchUpsertInput): Resource<ResearchProject>
    suspend fun deleteResearchProject(id: Int): Resource<Unit>
}

interface PublicationRepository {
    fun observePublications(): Flow<List<PublicationGrant>>
    fun observePublication(id: Int): Flow<PublicationGrant?>
    suspend fun refreshPublications(): Resource<List<PublicationGrant>>
    suspend fun fetchPublicationDetail(id: Int): Resource<PublicationGrant>
    suspend fun createPublication(input: PublicationUpsertInput): Resource<PublicationGrant>
    suspend fun updatePublication(id: Int, input: PublicationUpsertInput): Resource<PublicationGrant>
    suspend fun deletePublication(id: Int): Resource<Unit>
}

interface NewsRepository {
    fun observeNewsArticles(): Flow<List<NewsArticle>>
    fun observeNewsArticle(id: Int): Flow<NewsArticle?>
    suspend fun refreshNewsArticles(): Resource<List<NewsArticle>>
    suspend fun fetchNewsArticleDetail(id: Int): Resource<NewsArticle>
    suspend fun createNewsArticle(input: NewsUpsertInput): Resource<NewsArticle>
    suspend fun updateNewsArticle(id: Int, input: NewsUpsertInput): Resource<NewsArticle>
    suspend fun deleteNewsArticle(id: Int): Resource<Unit>
}

interface AchievementRepository {
    fun observeAchievements(): Flow<List<Achievement>>
    fun observeAchievement(id: Int): Flow<Achievement?>
    suspend fun refreshAchievements(): Resource<List<Achievement>>
    suspend fun fetchAchievementDetail(id: Int): Resource<Achievement>
    suspend fun createAchievement(input: AchievementUpsertInput): Resource<Achievement>
    suspend fun updateAchievement(id: Int, input: AchievementUpsertInput): Resource<Achievement>
    suspend fun deleteAchievement(id: Int): Resource<Unit>
}
