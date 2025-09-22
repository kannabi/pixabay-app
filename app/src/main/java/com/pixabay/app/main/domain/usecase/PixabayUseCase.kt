package com.pixabay.app.main.domain.usecase

import com.pixabay.app.main.domain.entity.PixabayResponseEntity

interface PixabayUseCase {
    suspend fun loadImages(request: String, page: Int = 1): PixabayResponseEntity
}