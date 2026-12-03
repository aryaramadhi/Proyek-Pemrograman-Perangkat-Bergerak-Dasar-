package com.example.tplaboratoryandroid.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.tplaboratoryandroid.data.local.database.entity.AchievementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementDao {
    @Query("SELECT * FROM prestasi_pencapaian ORDER BY created_at DESC, prestasi_id DESC")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM prestasi_pencapaian WHERE prestasi_id = :id LIMIT 1")
    fun observeById(id: Int): Flow<AchievementEntity?>

    @Query("SELECT * FROM prestasi_pencapaian WHERE prestasi_id = :id LIMIT 1")
    suspend fun getById(id: Int): AchievementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<AchievementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AchievementEntity)

    @Query("DELETE FROM prestasi_pencapaian WHERE prestasi_id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM prestasi_pencapaian")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<AchievementEntity>) {
        clearAll()
        upsertAll(items)
    }
}
