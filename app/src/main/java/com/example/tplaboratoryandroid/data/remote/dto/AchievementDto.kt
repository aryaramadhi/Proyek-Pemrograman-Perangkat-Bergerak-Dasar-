package com.example.tplaboratoryandroid.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AchievementDto(
    @SerializedName("prestasi_id")
    val prestasiId: Int? = null,
    @SerializedName("nama_prestasi")
    val namaPrestasi: String? = null,
    @SerializedName("penulis")
    val penulis: String? = null,
    @SerializedName("gambar_utama")
    val gambarUtama: String? = null,
    @SerializedName("penyelenggara")
    val penyelenggara: String? = null,
    @SerializedName("tingkat")
    val tingkat: String? = null,
    @SerializedName("tahun_diperoleh")
    val tahunDiperoleh: Int? = null,
    @SerializedName("deskripsi")
    val deskripsi: String? = null,
    @SerializedName("dokumentasi_bukti")
    val dokumentasiBukti: String? = null,
    @SerializedName("gambar_pendukung_1")
    val gambarPendukung1: String? = null,
    @SerializedName("gambar_pendukung_2")
    val gambarPendukung2: String? = null,
    @SerializedName("proyek_id")
    val proyekId: Int? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    @SerializedName("document_url")
    val documentUrl: String? = null,
    @SerializedName("supporting_image_1_url")
    val supportingImage1Url: String? = null,
    @SerializedName("supporting_image_2_url")
    val supportingImage2Url: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    @SerializedName("proyek_riset")
    val proyekRiset: ResearchProjectDto? = null
)
