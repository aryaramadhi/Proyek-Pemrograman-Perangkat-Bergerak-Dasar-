package com.example.tplaboratoryandroid.data.repository

import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.core.network.safeApiCall
import com.example.tplaboratoryandroid.core.network.toMultipartPart
import com.example.tplaboratoryandroid.core.network.toTextRequestBody
import com.example.tplaboratoryandroid.data.local.database.dao.ResearchProjectDao
import com.example.tplaboratoryandroid.data.mapper.toDomain
import com.example.tplaboratoryandroid.data.mapper.toEntityOrNull
import com.example.tplaboratoryandroid.data.remote.api.ResearchApiService
import com.example.tplaboratoryandroid.domain.model.ResearchProject
import com.example.tplaboratoryandroid.domain.model.ResearchUpsertInput
import com.example.tplaboratoryandroid.domain.repository.ResearchRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.RequestBody

class ResearchRepositoryImpl(
    private val apiService: ResearchApiService,
    private val dao: ResearchProjectDao,
    private val gson: Gson
) : ResearchRepository {

    override fun observeResearchProjects(): Flow<List<ResearchProject>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeResearchProject(id: Int): Flow<ResearchProject?> =
        dao.observeById(id).map { entity -> entity?.toDomain() }

    override suspend fun refreshResearchProjects(): Resource<List<ResearchProject>> {
        val result = safeApiCall(
            gson = gson,
            apiCall = { apiService.getAll() },
            transform = { envelope ->
                envelope.data.orEmpty().mapNotNull { it.toEntityOrNull() }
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

    override suspend fun fetchResearchProjectDetail(id: Int): Resource<ResearchProject> {
        val result = safeApiCall(
            gson = gson,
            apiCall = { apiService.getById(id) },
            transform = { envelope ->
                envelope.data?.toEntityOrNull()
                    ?: throw IllegalStateException("Detail proyek riset tidak valid.")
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

    override suspend fun createResearchProject(input: ResearchUpsertInput): Resource<ResearchProject> {
        val result = safeApiCall(
            gson = gson,
            apiCall = {
                apiService.create(
                    fields = input.toPartMap(includeRemovalFlags = false),
                    image = input.mainImage?.toMultipartPart("image"),
                    supportingImage1 = input.supportingImage1?.toMultipartPart("supporting_image_1"),
                    supportingImage2 = input.supportingImage2?.toMultipartPart("supporting_image_2")
                )
            },
            transform = { envelope ->
                envelope.data?.toEntityOrNull()
                    ?: throw IllegalStateException("Respons pembuatan proyek riset tidak valid.")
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

    override suspend fun updateResearchProject(id: Int, input: ResearchUpsertInput): Resource<ResearchProject> {
        val result = safeApiCall(
            gson = gson,
            apiCall = {
                apiService.update(
                    id = id,
                    fields = input.toPartMap(includeRemovalFlags = true),
                    image = input.mainImage?.toMultipartPart("image"),
                    supportingImage1 = input.supportingImage1?.toMultipartPart("supporting_image_1"),
                    supportingImage2 = input.supportingImage2?.toMultipartPart("supporting_image_2")
                )
            },
            transform = { envelope ->
                envelope.data?.toEntityOrNull()
                    ?: throw IllegalStateException("Respons pembaruan proyek riset tidak valid.")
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

    override suspend fun deleteResearchProject(id: Int): Resource<Unit> {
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

    private fun ResearchUpsertInput.toPartMap(includeRemovalFlags: Boolean): Map<String, RequestBody> {
        val parts = linkedMapOf<String, RequestBody>(
            "judul_penelitian_simulasi" to title.toTextRequestBody(),
            "deskripsi_singkat" to description.toTextRequestBody(),
            "tanggal_mulai" to startDate.toTextRequestBody(),
            "status_proyek" to status.toTextRequestBody()
        )
        author?.let { parts["penulis"] = it.toTextRequestBody() }
        endDate?.let { parts["tanggal_selesai"] = it.toTextRequestBody() }
        if (includeRemovalFlags && removeSupportingImages) {
            parts["remove_supporting_image_1"] = "1".toTextRequestBody()
            parts["remove_supporting_image_2"] = "1".toTextRequestBody()
        }
        return parts
    }
}
