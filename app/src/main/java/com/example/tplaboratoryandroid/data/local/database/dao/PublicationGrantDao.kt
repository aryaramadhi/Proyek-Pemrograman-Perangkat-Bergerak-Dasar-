package com.example.tplaboratoryandroid.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.tplaboratoryandroid.data.local.database.entity.PublicationGrantEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PublicationGrantDao {
    @Query("SELECT * FROM publikasi_hibah ORDER BY tahun DESC, created_at DESC, publikasi_hibah_id DESC")
    fun observeAll(): Flow<List<PublicationGrantEntity>>

    @Query("SELECT * FROM publikasi_hibah WHERE publikasi_hibah_id = :id LIMIT 1")
    fun observeById(id: Int): Flow<PublicationGrantEntity?>

    @Query("SELECT * FROM publikasi_hibah WHERE publikasi_hibah_id = :id LIMIT 1")
    suspend fun getById(id: Int): PublicationGrantEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<PublicationGrantEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PublicationGrantEntity)

    @Query("DELETE FROM publikasi_hibah WHERE publikasi_hibah_id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM publikasi_hibah")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<PublicationGrantEntity>) {
        clearAll()
        upsertAll(items)
    }
}
