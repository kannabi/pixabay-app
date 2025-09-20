package com.pixabay.app.main.data.impl

import com.pixabay.app.main.data.KeyStoreRepository
import com.pixabay.app.main.data.PixabayApiRepository
import com.pixabay.app.main.data.model.PixabayResponse
import com.pixabay.app.main.data.retrofit.PixabayApiService
import java.lang.ref.SoftReference
import javax.inject.Inject

class PixabayApiRepositoryImpl @Inject constructor(
    private val weatherApiService: PixabayApiService,
    private val keyStoreRepository: KeyStoreRepository
) : PixabayApiRepository {

    private val responseCache: MutableMap<String, SoftReference<PixabayResponse>> = mutableMapOf()

    override suspend fun loadImages(refresh: Boolean, request: String): PixabayResponse {
        if (refresh) {
            return loadImagesAndCache(request)
        }

        val ref = responseCache[request]
        val value = ref?.get()
        if (ref != null && value == null) {
            responseCache.remove(request)
            return loadImagesAndCache(request)
        }

        return value ?: loadImagesAndCache(request)
    }

    override fun clearCacheFor(request: String) {
        responseCache.remove(request)
    }

    private suspend fun loadImagesAndCache(request: String): PixabayResponse {
        return weatherApiService.findImages(
            key = keyStoreRepository.key,
            q = request,
            page = 1,
            perPage = 10
        )
        .also { response -> responseCache[request] = SoftReference(response) }
    }
}