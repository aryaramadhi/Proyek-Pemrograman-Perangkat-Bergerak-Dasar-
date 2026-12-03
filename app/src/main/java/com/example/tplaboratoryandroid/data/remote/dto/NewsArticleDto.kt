package com.example.tplaboratoryandroid.data.remote.dto

import com.google.gson.annotations.SerializedName

data class NewsArticleDto(
    @SerializedName("berita_id")
    val beritaId: Int? = null,
    @SerializedName("judul_berita")
    val judulBerita: String? = null,
    @SerializedName("penulis")
    val penulis: String? = null,
    @SerializedName("tanggal_rilis")
    val tanggalRilis: String? = null,
    @SerializedName("isi_artikel_ringkas")
    val isiArtikelRingkas: String? = null,
    @SerializedName("gambar_pendukung")
    val gambarPendukung: String? = null,
    @SerializedName("gambar_pendukung_1")
    val gambarPendukung1: String? = null,
    @SerializedName("gambar_pendukung_2")
    val gambarPendukung2: String? = null,
    @SerializedName("topik_utama")
    val topikUtama: String? = null,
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
    val admin: AdminDto? = null
)
