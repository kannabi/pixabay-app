package com.revolut.prepare.main.domain.usecase

import com.revolut.prepare.main.domain.entity.PixabayResponseEntity

interface PixabayUseCase {
    suspend fun loadImages(refresh: Boolean, request: String): PixabayResponseEntity
}