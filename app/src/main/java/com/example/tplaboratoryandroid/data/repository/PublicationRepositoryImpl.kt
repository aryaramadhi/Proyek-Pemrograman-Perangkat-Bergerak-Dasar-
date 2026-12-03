package com.example.tplaboratoryandroid.data.repository

import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.core.network.safeApiCall
import com.example.tplaboratoryandroid.data.local.database.dao.PublicationGrantDao
import com.example.tplaboratoryandroid.data.mapper.toDomain
import com.example.tplaboratoryandroid.data.mapper.toEntityOrNull
import com.example.tplaboratoryandroid.data.mapper.toRequestDto
import com.example.tplaboratoryandroid.data.remote.api.PublicationApiService
import com.example.tplaboratoryandroid.domain.model.PublicationGrant
import com.example.tplaboratoryandroid.domain.model.PublicationUpsertInput
import com.example.tplaboratoryandroid.domain.repository.PublicationRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PublicationRepositoryImpl(
    private val apiService: PublicationApiService,
    private val dao: PublicationGrantDao,
    private val gson: Gson
) : PublicationRepository {

    override fun observePublications(): Flow<List<PublicationGrant>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observePublication(id: Int): Flow<PublicationGrant?> =
        dao.observeById(id).map { entity -> entity?.toDomain() }

    override suspend fun refreshPublications(): Resource<List<PublicationGrant>> {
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

    override suspend fun fetchPublicationDetail(id: Int): Resource<PublicationGrant> {
        val result = safeApiCall(
            gson = gson,
            apiCall = { apiService.getById(id) },
            transform = { dto ->
                dto.toEntityOrNull()
                    ?: throw IllegalStateException("Detail publikasi tidak valid.")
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

    override suspend fun createPublication(input: PublicationUpsertInput): Resource<PublicationGrant> {
        val result = safeApiCall(
            gson = gson,
            apiCall = { apiService.create(input.toRequestDto()) },
            transform = { envelope ->
                envelope.data?.toEntityOrNull()
                    ?: throw IllegalStateException("Respons pembuatan publikasi tidak valid.")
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

    override suspend fun updatePublication(id: Int, input: PublicationUpsertInput): Resource<PublicationGrant> {
        val result = safeApiCall(
            gson = gson,
            apiCall = { apiService.update(id, input.toRequestDto()) },
            transform = { envelope ->
                envelope.data?.toEntityOrNull()
                    ?: throw IllegalStateException("Respons pembaruan publikasi tidak valid.")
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

    override suspend fun deletePublication(id: Int): Resource<Unit> {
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
}
