package com.example.tplaboratoryandroid.data.local.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "proyek_riset")
data class ResearchProjectEntity(
    @PrimaryKey
    @ColumnInfo(name = "proyek_id")
    val proyekId: Int,
    @ColumnInfo(name = "judul_penelitian_simulasi")
    val judulPenelitianSimulasi: String,
    @ColumnInfo(name = "penulis")
    val penulis: String?,
    @ColumnInfo(name = "deskripsi_singkat")
    val deskripsiSingkat: String,
    @ColumnInfo(name = "dokumentasi_visual_utama")
    val dokumentasiVisualUtama: String?,
    @ColumnInfo(name = "image_url")
    val imageUrl: String?,
    @ColumnInfo(name = "gambar_pendukung_1")
    val gambarPendukung1: String?,
    @ColumnInfo(name = "supporting_image_1_url")
    val supportingImage1Url: String?,
    @ColumnInfo(name = "gambar_pendukung_2")
    val gambarPendukung2: String?,
    @ColumnInfo(name = "supporting_image_2_url")
    val supportingImage2Url: String?,
    @ColumnInfo(name = "tanggal_mulai")
    val tanggalMulai: String?,
    @ColumnInfo(name = "tanggal_selesai")
    val tanggalSelesai: String?,
    @ColumnInfo(name = "status_proyek")
    val statusProyek: String,
    @ColumnInfo(name = "admin_id")
    val adminId: Int?,
    @ColumnInfo(name = "admin_name")
    val adminName: String?,
    @ColumnInfo(name = "created_at")
    val createdAt: String?,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String?
)
