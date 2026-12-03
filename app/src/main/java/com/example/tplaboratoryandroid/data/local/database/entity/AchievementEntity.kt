package com.example.tplaboratoryandroid.data.local.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prestasi_pencapaian")
data class AchievementEntity(
    @PrimaryKey
    @ColumnInfo(name = "prestasi_id")
    val prestasiId: Int,
    @ColumnInfo(name = "nama_prestasi")
    val namaPrestasi: String,
    @ColumnInfo(name = "penulis")
    val penulis: String?,
    @ColumnInfo(name = "penyelenggara")
    val penyelenggara: String?,
    @ColumnInfo(name = "tingkat")
    val tingkat: String?,
    @ColumnInfo(name = "tahun_diperoleh")
    val tahunDiperoleh: Int?,
    @ColumnInfo(name = "deskripsi")
    val deskripsi: String?,
    @ColumnInfo(name = "gambar_utama")
    val gambarUtama: String?,
    @ColumnInfo(name = "image_url")
    val imageUrl: String?,
    @ColumnInfo(name = "dokumentasi_bukti")
    val dokumentasiBukti: String?,
    @ColumnInfo(name = "document_url")
    val documentUrl: String?,
    @ColumnInfo(name = "gambar_pendukung_1")
    val gambarPendukung1: String?,
    @ColumnInfo(name = "supporting_image_1_url")
    val supportingImage1Url: String?,
    @ColumnInfo(name = "gambar_pendukung_2")
    val gambarPendukung2: String?,
    @ColumnInfo(name = "supporting_image_2_url")
    val supportingImage2Url: String?,
    @ColumnInfo(name = "proyek_id")
    val proyekId: Int?,
    @ColumnInfo(name = "created_at")
    val createdAt: String?,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String?
)
