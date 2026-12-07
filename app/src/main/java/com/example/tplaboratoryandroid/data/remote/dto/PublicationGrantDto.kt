package com.example.tplaboratoryandroid.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PublicationGrantDto(
    @SerializedName("publikasi_hibah_id")
    val publikasiHibahId: Int? = null,
    @SerializedName("jenis")
    val jenis: String? = null,
    @SerializedName("judul_karya_hibah")
    val judulKaryaHibah: String? = null,
    @SerializedName("penulis")
    val penulis: String? = null,
    @SerializedName("nama_jurnal_skema")
    val namaJurnalSkema: String? = null,
    @SerializedName("tahun")
    val tahun: Int? = null,
    @SerializedName("deskripsi_pencapaian")
    val deskripsiPencapaian: String? = null,
    @SerializedName("tautan_eksternal")
    val tautanEksternal: String? = null,
    @SerializedName("proyek_id")
    val proyekId: Int? = null,
    @SerializedName("admin_id")
    val adminId: Int? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    @SerializedName("admin")
    val admin: AdminDto? = null,
    @SerializedName("proyek_riset")
    val proyekRiset: ResearchProjectDto? = null
)

data class PublicationGrantRequestDto(
    @SerializedName("jenis")
    val jenis: String?,
    @SerializedName("judul_karya_hibah")
    val judulKaryaHibah: String,
    @SerializedName("penulis")
    val penulis: String?,
    @SerializedName("nama_jurnal_skema")
    val namaJurnalSkema: String?,
    @SerializedName("tahun")
    val tahun: Int?,
    @SerializedName("deskripsi_pencapaian")
    val deskripsiPencapaian: String?,
    @SerializedName("tautan_eksternal")
    val tautanEksternal: String?,
    @SerializedName("proyek_id")
    val proyekId: Int?
)
