package com.revolut.prepare.main.data

import com.revolut.prepare.main.data.model.PixabayResponse

interface PixabayApiRepository {
    suspend fun loadImages(refresh: Boolean, request: String): PixabayResponse

    fun clearCacheFor(request: String)
}