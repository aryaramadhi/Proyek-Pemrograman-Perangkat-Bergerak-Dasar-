package com.example.tplaboratoryandroid.data.repository

import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.core.network.safeApiCall
import com.example.tplaboratoryandroid.core.network.toMultipartPart
import com.example.tplaboratoryandroid.core.network.toTextRequestBody
import com.example.tplaboratoryandroid.data.local.database.dao.AchievementDao
import com.example.tplaboratoryandroid.data.mapper.toDomain
import com.example.tplaboratoryandroid.data.mapper.toEntityOrNull
import com.example.tplaboratoryandroid.data.remote.api.AchievementApiService
import com.example.tplaboratoryandroid.domain.model.Achievement
import com.example.tplaboratoryandroid.domain.model.AchievementUpsertInput
import com.example.tplaboratoryandroid.domain.repository.AchievementRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.RequestBody

class AchievementRepositoryImpl(
    private val apiService: AchievementApiService,
    private val dao: AchievementDao,
    private val gson: Gson
) : AchievementRepository {

    override fun observeAchievements(): Flow<List<Achievement>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeAchievement(id: Int): Flow<Achievement?> =
        dao.observeById(id).map { entity -> entity?.toDomain() }

    override suspend fun refreshAchievements(): Resource<List<Achievement>> {
        val result = safeApiCall(
            gson = gson,
            apiCall = { apiService.getAll() },
            transform = { items ->
                items.mapNotNull { it.toEntityOrNull() }
            }
        )

        return when (result) {
            is Resource.Success -> {
                dao.replaceAll(result.data)
                Resource.Success(result.data.map { it.toDomain() })
            }
            is Resource.Error -> result
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun fetchAchievementDetail(id: Int): Resource<Achievement> {
        val result = safeApiCall(
            gson = gson,
            apiCall = { apiService.getById(id) },
            transform = { dto ->
                dto.toEntityOrNull()
                    ?: throw IllegalStateException("Detail prestasi tidak valid.")
            }
        )

        return when (result) {
            is Resource.Success -> {
                dao.upsert(result.data)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> result
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun createAchievement(input: AchievementUpsertInput): Resource<Achievement> {
        val result = safeApiCall(
            gson = gson,
            apiCall = {
                apiService.create(
                    fields = input.toPartMap(includeRemovalFlags = false),
                    image = input.mainImage?.toMultipartPart("image"),
                    document = input.proofDocument?.toMultipartPart("document"),
                    supportingImage1 = input.supportingImage1?.toMultipartPart("supporting_image_1"),
                    supportingImage2 = input.supportingImage2?.toMultipartPart("supporting_image_2")
                )
            },
            transform = { envelope ->
                envelope.data?.toEntityOrNull()
                    ?: throw IllegalStateException("Respons pembuatan prestasi tidak valid.")
            }
        )

        return when (result) {
            is Resource.Success -> {
                dao.upsert(result.data)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> result
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun updateAchievement(id: Int, input: AchievementUpsertInput): Resource<Achievement> {
        val result = safeApiCall(
            gson = gson,
            apiCall = {
                apiService.update(
                    id = id,
                    fields = input.toPartMap(includeRemovalFlags = true),
                    image = input.mainImage?.toMultipartPart("image"),
                    document = input.proofDocument?.toMultipartPart("document"),
                    supportingImage1 = input.supportingImage1?.toMultipartPart("supporting_image_1"),
                    supportingImage2 = input.supportingImage2?.toMultipartPart("supporting_image_2")
                )
            },
            transform = { envelope ->
                envelope.data?.toEntityOrNull()
                    ?: throw IllegalStateException("Respons pembaruan prestasi tidak valid.")
            }
        )

        return when (result) {
            is Resource.Success -> {
                dao.upsert(result.data)
                Resource.Success(result.data.toDomain())
            }
            is Resource.Error -> result
            Resource.Loading -> Resource.Loading
        }
    }

    override suspend fun deleteAchievement(id: Int): Resource<Unit> {
        val result = safeApiCall(
            gson = gson,
            apiCall = { apiService.delete(id) },
            transform = { Unit }
        )

        if (result is Resource.Success) {
            dao.deleteById(id)
        }
        return result
    }

    private fun AchievementUpsertInput.toPartMap(includeRemovalFlags: Boolean): Map<String, RequestBody> {
        val parts = linkedMapOf<String, RequestBody>(
            "nama_prestasi" to title.toTextRequestBody()
        )
        author?.let { parts["penulis"] = it.toTextRequestBody() }
        organizer?.let { parts["penyelenggara"] = it.toTextRequestBody() }
        level?.let { parts["tingkat"] = it.toTextRequestBody() }
        year?.let { parts["tahun_diperoleh"] = it.toString().toTextRequestBody() }
        description?.let { parts["deskripsi"] = it.toTextRequestBody() }
        projectId?.let { parts["proyek_id"] = it.toString().toTextRequestBody() }
        if (includeRemovalFlags && removeSupportingImages) {
            parts["remove_supporting_image_1"] = "1".toTextRequestBody()
            parts["remove_supporting_image_2"] = "1".toTextRequestBody()
        }
        return parts
    }
}
