package com.pixabay.app.main.data.impl

import com.pixabay.app.main.data.KeyStoreRepository
import com.pixabay.app.main.data.PixabayApiRepository
import com.pixabay.app.main.data.model.PixabayResponse
import com.pixabay.app.main.data.retrofit.PixabayApiService
import java.lang.ref.SoftReference
import javax.inject.Inject

class PixabayApiRepositoryImpl @Inject constructor(
    private val weatherApiService: PixabayApiService,
    private val keyStoreRepository: KeyStoreRepository,
) : PixabayApiRepository {

    override suspend fun loadImages(request: String): PixabayResponse {
        return weatherApiService.findImages(
            key = keyStoreRepository.key,
            q = request,
            page = 1,
            perPage = 10
        )
    }
}