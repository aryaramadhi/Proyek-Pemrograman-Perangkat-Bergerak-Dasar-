package com.example.tplaboratoryandroid.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ResearchProjectDto(
    @SerializedName("proyek_id")
    val proyekId: Int? = null,
    @SerializedName("judul_penelitian_simulasi")
    val judulPenelitianSimulasi: String? = null,
    @SerializedName("penulis")
    val penulis: String? = null,
    @SerializedName("deskripsi_singkat")
    val deskripsiSingkat: String? = null,
    @SerializedName("dokumentasi_visual_utama")
    val dokumentasiVisualUtama: String? = null,
    @SerializedName("gambar_pendukung_1")
    val gambarPendukung1: String? = null,
    @SerializedName("gambar_pendukung_2")
    val gambarPendukung2: String? = null,
    @SerializedName("tanggal_mulai")
    val tanggalMulai: String? = null,
    @SerializedName("tanggal_selesai")
    val tanggalSelesai: String? = null,
    @SerializedName("status_proyek")
    val statusProyek: String? = null,
    @SerializedName("admin_id")
    val adminId: Int? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    @SerializedName("supporting_image_1_url")
    val supportingImage1Url: String? = null,
    @SerializedName("supporting_image_2_url")
    val supportingImage2Url: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    @SerializedName("admin")
    val admin: AdminDto? = null,
    @SerializedName("publikasi_hibah")
    val publikasiHibah: List<PublicationGrantDto>? = null,
    @SerializedName("prestasi_pencapaian")
    val prestasiPencapaian: List<AchievementDto>? = null
)
