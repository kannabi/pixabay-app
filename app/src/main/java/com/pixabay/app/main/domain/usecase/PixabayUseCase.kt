package com.pixabay.app.main.domain.usecase

import com.pixabay.app.main.domain.entity.PixabayResponseEntity

interface PixabayUseCase {
    suspend fun loadImages(refresh: Boolean, request: String): PixabayResponseEntity
}