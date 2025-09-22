package com.pixabay.app.main.data.impl

import com.pixabay.app.main.data.KeyStoreRepository
import com.pixabay.app.main.data.PixabayApiRepository
import com.pixabay.app.main.data.model.PixabayResponse
import com.pixabay.app.main.data.retrofit.PixabayApiService
import javax.inject.Inject

class PixabayApiRepositoryImpl @Inject constructor(
    private val pixabayApiService: PixabayApiService,
    private val keyStoreRepository: KeyStoreRepository,
) : PixabayApiRepository {

    override suspend fun loadImages(request: String, page: Int): PixabayResponse {
        return pixabayApiService.findImages(
            key = keyStoreRepository.key,
            q = request,
            page = page,
            perPage = 10
        )
    }
}