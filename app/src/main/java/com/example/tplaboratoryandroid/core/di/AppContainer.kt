package com.example.tplaboratoryandroid.core.di

import android.content.Context
import com.example.tplaboratoryandroid.core.network.NetworkConfig
import com.example.tplaboratoryandroid.data.local.database.TpLaboratoryDatabase
import com.example.tplaboratoryandroid.data.local.database.dao.AchievementDao
import com.example.tplaboratoryandroid.data.local.database.dao.NewsArticleDao
import com.example.tplaboratoryandroid.data.local.database.dao.PublicationGrantDao
import com.example.tplaboratoryandroid.data.local.database.dao.ResearchProjectDao
import com.example.tplaboratoryandroid.data.local.preferences.AuthPreferencesDataStore
import com.example.tplaboratoryandroid.data.remote.api.AchievementApiService
import com.example.tplaboratoryandroid.data.remote.api.AuthApiService
import com.example.tplaboratoryandroid.data.remote.api.NewsApiService
import com.example.tplaboratoryandroid.data.remote.api.PublicationApiService
import com.example.tplaboratoryandroid.data.remote.api.ResearchApiService
import com.example.tplaboratoryandroid.data.remote.interceptor.AuthInterceptor
import com.example.tplaboratoryandroid.data.repository.AchievementRepositoryImpl
import com.example.tplaboratoryandroid.data.repository.AuthRepositoryImpl
import com.example.tplaboratoryandroid.data.repository.NewsRepositoryImpl
import com.example.tplaboratoryandroid.data.repository.PublicationRepositoryImpl
import com.example.tplaboratoryandroid.data.repository.ResearchRepositoryImpl
import com.example.tplaboratoryandroid.domain.repository.AchievementRepository
import com.example.tplaboratoryandroid.domain.repository.AuthRepository
import com.example.tplaboratoryandroid.domain.repository.NewsRepository
import com.example.tplaboratoryandroid.domain.repository.PublicationRepository
import com.example.tplaboratoryandroid.domain.repository.ResearchRepository
import com.google.gson.Gson
import okhttp3.OkHttpClient
import retrofit2.Retrofit

interface AppContainer {
    val authPreferencesDataStore: AuthPreferencesDataStore
    val database: TpLaboratoryDatabase
    val researchProjectDao: ResearchProjectDao
    val publicationGrantDao: PublicationGrantDao
    val newsArticleDao: NewsArticleDao
    val achievementDao: AchievementDao
    val okHttpClient: OkHttpClient
    val retrofit: Retrofit
    val authApiService: AuthApiService
    val researchApiService: ResearchApiService
    val publicationApiService: PublicationApiService
    val newsApiService: NewsApiService
    val achievementApiService: AchievementApiService
    val authRepository: AuthRepository
    val researchRepository: ResearchRepository
    val publicationRepository: PublicationRepository
    val newsRepository: NewsRepository
    val achievementRepository: AchievementRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val appContext = context.applicationContext

    private val gson: Gson by lazy { NetworkConfig.createGson() }

    override val authPreferencesDataStore: AuthPreferencesDataStore by lazy {
        AuthPreferencesDataStore(appContext)
    }

    override val database: TpLaboratoryDatabase by lazy {
        TpLaboratoryDatabase.create(appContext)
    }

    override val researchProjectDao: ResearchProjectDao by lazy {
        database.researchProjectDao()
    }

    override val publicationGrantDao: PublicationGrantDao by lazy {
        database.publicationGrantDao()
    }

    override val newsArticleDao: NewsArticleDao by lazy {
        database.newsArticleDao()
    }

    override val achievementDao: AchievementDao by lazy {
        database.achievementDao()
    }

    private val authInterceptor: AuthInterceptor by lazy {
        AuthInterceptor(authPreferencesDataStore)
    }

    override val okHttpClient: OkHttpClient by lazy {
        NetworkConfig.createOkHttpClient(authInterceptor)
    }

    override val retrofit: Retrofit by lazy {
        NetworkConfig.createRetrofit(okHttpClient, gson)
    }

    override val authApiService: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }

    override val researchApiService: ResearchApiService by lazy {
        retrofit.create(ResearchApiService::class.java)
    }

    override val publicationApiService: PublicationApiService by lazy {
        retrofit.create(PublicationApiService::class.java)
    }

    override val newsApiService: NewsApiService by lazy {
        retrofit.create(NewsApiService::class.java)
    }

    override val achievementApiService: AchievementApiService by lazy {
        retrofit.create(AchievementApiService::class.java)
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(authApiService, authPreferencesDataStore, gson)
    }

    override val researchRepository: ResearchRepository by lazy {
        ResearchRepositoryImpl(researchApiService, researchProjectDao, gson)
    }

    override val publicationRepository: PublicationRepository by lazy {
        PublicationRepositoryImpl(publicationApiService, publicationGrantDao, gson)
    }

    override val newsRepository: NewsRepository by lazy {
        NewsRepositoryImpl(newsApiService, newsArticleDao, gson)
    }

    override val achievementRepository: AchievementRepository by lazy {
        AchievementRepositoryImpl(achievementApiService, achievementDao, gson)
    }
}
