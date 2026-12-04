package com.example.tplaboratoryandroid.data.local.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "berita_isu")
data class NewsArticleEntity(
    @PrimaryKey
    @ColumnInfo(name = "berita_id")
    val beritaId: Int,
    @ColumnInfo(name = "judul_berita")
    val judulBerita: String,
    @ColumnInfo(name = "penulis")
    val penulis: String?,
    @ColumnInfo(name = "tanggal_rilis")
    val tanggalRilis: String?,
    @ColumnInfo(name = "isi_artikel_ringkas")
    val isiArtikelRingkas: String?,
    @ColumnInfo(name = "gambar_pendukung")
    val gambarPendukung: String?,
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
    @ColumnInfo(name = "topik_utama")
    val topikUtama: String?,
    @ColumnInfo(name = "admin_id")
    val adminId: Int?,
    @ColumnInfo(name = "admin_name")
    val adminName: String?,
    @ColumnInfo(name = "created_at")
    val createdAt: String?,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String?
)
