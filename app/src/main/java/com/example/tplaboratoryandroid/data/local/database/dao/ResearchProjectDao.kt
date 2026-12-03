package com.example.tplaboratoryandroid.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.tplaboratoryandroid.data.local.database.entity.ResearchProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ResearchProjectDao {
    @Query("SELECT * FROM proyek_riset ORDER BY created_at DESC, proyek_id DESC")
    fun observeAll(): Flow<List<ResearchProjectEntity>>

    @Query("SELECT * FROM proyek_riset WHERE proyek_id = :id LIMIT 1")
    fun observeById(id: Int): Flow<ResearchProjectEntity?>

    @Query("SELECT * FROM proyek_riset WHERE proyek_id = :id LIMIT 1")
    suspend fun getById(id: Int): ResearchProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ResearchProjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ResearchProjectEntity)

    @Query("DELETE FROM proyek_riset WHERE proyek_id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM proyek_riset")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<ResearchProjectEntity>) {
        clearAll()
        upsertAll(items)
    }
}
