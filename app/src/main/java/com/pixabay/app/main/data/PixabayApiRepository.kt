package com.pixabay.app.main.data

import com.pixabay.app.main.data.model.PixabayResponse

interface PixabayApiRepository {
    suspend fun loadImages(refresh: Boolean, request: String): PixabayResponse

    fun clearCacheFor(request: String)
}