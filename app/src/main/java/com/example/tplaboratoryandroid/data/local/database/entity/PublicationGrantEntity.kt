package com.example.tplaboratoryandroid.data.local.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "publikasi_hibah")
data class PublicationGrantEntity(
    @PrimaryKey
    @ColumnInfo(name = "publikasi_hibah_id")
    val publikasiHibahId: Int,
    @ColumnInfo(name = "jenis")
    val jenis: String?,
    @ColumnInfo(name = "judul_karya_hibah")
    val judulKaryaHibah: String,
    @ColumnInfo(name = "penulis")
    val penulis: String?,
    @ColumnInfo(name = "nama_jurnal_skema")
    val namaJurnalSkema: String?,
    @ColumnInfo(name = "tahun")
    val tahun: Int?,
    @ColumnInfo(name = "deskripsi_pencapaian")
    val deskripsiPencapaian: String?,
    @ColumnInfo(name = "tautan_eksternal")
    val tautanEksternal: String?,
    @ColumnInfo(name = "proyek_id")
    val proyekId: Int?,
    @ColumnInfo(name = "admin_id")
    val adminId: Int?,
    @ColumnInfo(name = "created_at")
    val createdAt: String?,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String?
)
