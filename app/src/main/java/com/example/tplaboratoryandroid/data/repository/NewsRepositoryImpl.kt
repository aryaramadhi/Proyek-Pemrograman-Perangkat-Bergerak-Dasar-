package com.example.tplaboratoryandroid.data.repository

import com.example.tplaboratoryandroid.core.common.Resource
import com.example.tplaboratoryandroid.core.network.safeApiCall
import com.example.tplaboratoryandroid.core.network.toMultipartPart
import com.example.tplaboratoryandroid.core.network.toTextRequestBody
import com.example.tplaboratoryandroid.data.local.database.dao.NewsArticleDao
import com.example.tplaboratoryandroid.data.mapper.toDomain
import com.example.tplaboratoryandroid.data.mapper.toEntityOrNull
import com.example.tplaboratoryandroid.data.remote.api.NewsApiService
import com.example.tplaboratoryandroid.domain.model.NewsArticle
import com.example.tplaboratoryandroid.domain.model.NewsUpsertInput
import com.example.tplaboratoryandroid.domain.repository.NewsRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.RequestBody

class NewsRepositoryImpl(
    private val apiService: NewsApiService,
    private val dao: NewsArticleDao,
    private val gson: Gson
) : NewsRepository {

    override fun observeNewsArticles(): Flow<List<NewsArticle>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeNewsArticle(id: Int): Flow<NewsArticle?> =
        dao.observeById(id).map { entity -> entity?.toDomain() }

    override suspend fun refreshNewsArticles(): Resource<List<NewsArticle>> {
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

    override suspend fun fetchNewsArticleDetail(id: Int): Resource<NewsArticle> {
        val result = safeApiCall(
            gson = gson,
            apiCall = { apiService.getById(id) },
            transform = { dto ->
                dto.toEntityOrNull()
                    ?: throw IllegalStateException("Detail berita tidak valid.")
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

    override suspend fun createNewsArticle(input: NewsUpsertInput): Resource<NewsArticle> {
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
                    ?: throw IllegalStateException("Respons pembuatan berita tidak valid.")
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

    override suspend fun updateNewsArticle(id: Int, input: NewsUpsertInput): Resource<NewsArticle> {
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
                    ?: throw IllegalStateException("Respons pembaruan berita tidak valid.")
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

    override suspend fun deleteNewsArticle(id: Int): Resource<Unit> {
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

    private fun NewsUpsertInput.toPartMap(includeRemovalFlags: Boolean): Map<String, RequestBody> {
        val parts = linkedMapOf<String, RequestBody>(
            "judul_berita" to title.toTextRequestBody()
        )
        author?.let { parts["penulis"] = it.toTextRequestBody() }
        releaseDate?.let { parts["tanggal_rilis"] = it.toTextRequestBody() }
        content?.let { parts["isi_artikel_ringkas"] = it.toTextRequestBody() }
        topic?.let { parts["topik_utama"] = it.toTextRequestBody() }
        if (includeRemovalFlags && removeSupportingImages) {
            parts["remove_supporting_image_1"] = "1".toTextRequestBody()
            parts["remove_supporting_image_2"] = "1".toTextRequestBody()
        }
        return parts
    }
}
