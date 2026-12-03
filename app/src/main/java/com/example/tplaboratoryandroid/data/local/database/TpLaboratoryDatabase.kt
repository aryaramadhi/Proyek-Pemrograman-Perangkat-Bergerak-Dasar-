package com.example.tplaboratoryandroid.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.tplaboratoryandroid.data.local.database.dao.AchievementDao
import com.example.tplaboratoryandroid.data.local.database.dao.NewsArticleDao
import com.example.tplaboratoryandroid.data.local.database.dao.PublicationGrantDao
import com.example.tplaboratoryandroid.data.local.database.dao.ResearchProjectDao
import com.example.tplaboratoryandroid.data.local.database.entity.AchievementEntity
import com.example.tplaboratoryandroid.data.local.database.entity.NewsArticleEntity
import com.example.tplaboratoryandroid.data.local.database.entity.PublicationGrantEntity
import com.example.tplaboratoryandroid.data.local.database.entity.ResearchProjectEntity

@Database(
    entities = [
        ResearchProjectEntity::class,
        PublicationGrantEntity::class,
        NewsArticleEntity::class,
        AchievementEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class TpLaboratoryDatabase : RoomDatabase() {
    abstract fun researchProjectDao(): ResearchProjectDao
    abstract fun publicationGrantDao(): PublicationGrantDao
    abstract fun newsArticleDao(): NewsArticleDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        private const val DATABASE_NAME = "tp_laboratory_cache.db"

        fun create(context: Context): TpLaboratoryDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                TpLaboratoryDatabase::class.java,
                DATABASE_NAME
            ).build()
        }
    }
}
