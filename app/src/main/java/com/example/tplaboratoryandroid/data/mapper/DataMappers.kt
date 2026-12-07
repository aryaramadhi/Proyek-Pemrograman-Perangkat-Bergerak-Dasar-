package com.example.tplaboratoryandroid.data.mapper

import com.example.tplaboratoryandroid.data.local.database.entity.AchievementEntity
import com.example.tplaboratoryandroid.data.local.database.entity.NewsArticleEntity
import com.example.tplaboratoryandroid.data.local.database.entity.PublicationGrantEntity
import com.example.tplaboratoryandroid.data.local.database.entity.ResearchProjectEntity
import com.example.tplaboratoryandroid.data.remote.dto.AchievementDto
import com.example.tplaboratoryandroid.data.remote.dto.AdminDto
import com.example.tplaboratoryandroid.data.remote.dto.NewsArticleDto
import com.example.tplaboratoryandroid.data.remote.dto.PublicationGrantDto
import com.example.tplaboratoryandroid.data.remote.dto.PublicationGrantRequestDto
import com.example.tplaboratoryandroid.data.remote.dto.ResearchProjectDto
import com.example.tplaboratoryandroid.domain.model.Achievement
import com.example.tplaboratoryandroid.domain.model.AdminProfile
import com.example.tplaboratoryandroid.domain.model.NewsArticle
import com.example.tplaboratoryandroid.domain.model.PublicationGrant
import com.example.tplaboratoryandroid.domain.model.PublicationUpsertInput
import com.example.tplaboratoryandroid.domain.model.ResearchProject

fun AdminDto.toDomainOrNull(): AdminProfile? {
    val id = adminId ?: return null
    val emailValue = email?.takeIf { it.isNotBlank() } ?: return null
    return AdminProfile(
        id = id,
        email = emailValue,
        fullName = namaLengkap,
        role = peran,
        accessEnabled = statusAkses ?: true,
        lastLogin = lastLogin
    )
}

fun ResearchProjectDto.toEntityOrNull(): ResearchProjectEntity? {
    val id = proyekId ?: return null
    return ResearchProjectEntity(
        proyekId = id,
        judulPenelitianSimulasi = judulPenelitianSimulasi.orEmpty(),
        penulis = penulis,
        deskripsiSingkat = deskripsiSingkat.orEmpty(),
        dokumentasiVisualUtama = dokumentasiVisualUtama,
        imageUrl = imageUrl,
        gambarPendukung1 = gambarPendukung1,
        supportingImage1Url = supportingImage1Url,
        gambarPendukung2 = gambarPendukung2,
        supportingImage2Url = supportingImage2Url,
        tanggalMulai = tanggalMulai,
        tanggalSelesai = tanggalSelesai,
        statusProyek = statusProyek.orEmpty(),
        adminId = adminId,
        adminName = admin?.namaLengkap,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun ResearchProjectEntity.toDomain(): ResearchProject = ResearchProject(
    id = proyekId,
    title = judulPenelitianSimulasi,
    author = penulis,
    description = deskripsiSingkat,
    mainImagePath = dokumentasiVisualUtama,
    mainImageUrl = imageUrl,
    supportingImage1Path = gambarPendukung1,
    supportingImage1Url = supportingImage1Url,
    supportingImage2Path = gambarPendukung2,
    supportingImage2Url = supportingImage2Url,
    startDate = tanggalMulai,
    endDate = tanggalSelesai,
    status = statusProyek,
    adminId = adminId,
    adminName = adminName,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun PublicationGrantDto.toEntityOrNull(): PublicationGrantEntity? {
    val id = publikasiHibahId ?: return null
    return PublicationGrantEntity(
        publikasiHibahId = id,
        jenis = jenis,
        judulKaryaHibah = judulKaryaHibah.orEmpty(),
        penulis = penulis,
        namaJurnalSkema = namaJurnalSkema,
        tahun = tahun,
        deskripsiPencapaian = deskripsiPencapaian,
        tautanEksternal = tautanEksternal,
        proyekId = proyekId,
        adminId = adminId,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun PublicationGrantEntity.toDomain(): PublicationGrant = PublicationGrant(
    id = publikasiHibahId,
    type = jenis,
    title = judulKaryaHibah,
    author = penulis,
    journalOrScheme = namaJurnalSkema,
    year = tahun,
    description = deskripsiPencapaian,
    externalLink = tautanEksternal,
    projectId = proyekId,
    adminId = adminId,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun PublicationUpsertInput.toRequestDto(): PublicationGrantRequestDto =
    PublicationGrantRequestDto(
        jenis = type,
        judulKaryaHibah = title,
        penulis = author,
        namaJurnalSkema = journalOrScheme,
        tahun = year,
        deskripsiPencapaian = description,
        tautanEksternal = externalLink,
        proyekId = projectId
    )

fun NewsArticleDto.toEntityOrNull(): NewsArticleEntity? {
    val id = beritaId ?: return null
    return NewsArticleEntity(
        beritaId = id,
        judulBerita = judulBerita.orEmpty(),
        penulis = penulis,
        tanggalRilis = tanggalRilis,
        isiArtikelRingkas = isiArtikelRingkas,
        gambarPendukung = gambarPendukung,
        imageUrl = imageUrl,
        gambarPendukung1 = gambarPendukung1,
        supportingImage1Url = supportingImage1Url,
        gambarPendukung2 = gambarPendukung2,
        supportingImage2Url = supportingImage2Url,
        topikUtama = topikUtama,
        adminId = adminId,
        adminName = admin?.namaLengkap,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun NewsArticleEntity.toDomain(): NewsArticle = NewsArticle(
    id = beritaId,
    title = judulBerita,
    author = penulis,
    releaseDate = tanggalRilis,
    content = isiArtikelRingkas,
    mainImagePath = gambarPendukung,
    mainImageUrl = imageUrl,
    supportingImage1Path = gambarPendukung1,
    supportingImage1Url = supportingImage1Url,
    supportingImage2Path = gambarPendukung2,
    supportingImage2Url = supportingImage2Url,
    topic = topikUtama,
    adminId = adminId,
    adminName = adminName,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun AchievementDto.toEntityOrNull(): AchievementEntity? {
    val id = prestasiId ?: return null
    return AchievementEntity(
        prestasiId = id,
        namaPrestasi = namaPrestasi.orEmpty(),
        penulis = penulis,
        penyelenggara = penyelenggara,
        tingkat = tingkat,
        tahunDiperoleh = tahunDiperoleh,
        deskripsi = deskripsi,
        gambarUtama = gambarUtama,
        imageUrl = imageUrl,
        dokumentasiBukti = dokumentasiBukti,
        documentUrl = documentUrl,
        gambarPendukung1 = gambarPendukung1,
        supportingImage1Url = supportingImage1Url,
        gambarPendukung2 = gambarPendukung2,
        supportingImage2Url = supportingImage2Url,
        proyekId = proyekId,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun AchievementEntity.toDomain(): Achievement = Achievement(
    id = prestasiId,
    title = namaPrestasi,
    author = penulis,
    organizer = penyelenggara,
    level = tingkat,
    year = tahunDiperoleh,
    description = deskripsi,
    mainImagePath = gambarUtama,
    mainImageUrl = imageUrl,
    proofDocumentPath = dokumentasiBukti,
    proofDocumentUrl = documentUrl,
    supportingImage1Path = gambarPendukung1,
    supportingImage1Url = supportingImage1Url,
    supportingImage2Path = gambarPendukung2,
    supportingImage2Url = supportingImage2Url,
    projectId = proyekId,
    createdAt = createdAt,
    updatedAt = updatedAt
)
