package com.example.tplaboratoryandroid.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.tplaboratoryandroid.data.local.database.entity.NewsArticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsArticleDao {
    @Query("SELECT * FROM berita_isu ORDER BY created_at DESC, berita_id DESC")
    fun observeAll(): Flow<List<NewsArticleEntity>>

    @Query("SELECT * FROM berita_isu WHERE berita_id = :id LIMIT 1")
    fun observeById(id: Int): Flow<NewsArticleEntity?>

    @Query("SELECT * FROM berita_isu WHERE berita_id = :id LIMIT 1")
    suspend fun getById(id: Int): NewsArticleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<NewsArticleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: NewsArticleEntity)

    @Query("DELETE FROM berita_isu WHERE berita_id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM berita_isu")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<NewsArticleEntity>) {
        clearAll()
        upsertAll(items)
    }
}
