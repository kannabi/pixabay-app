package com.pixabay.app.main.data

import com.pixabay.app.main.data.model.PixabayResponse

interface PixabayApiRepository {
    suspend fun loadImages(request: String, page: Int = 1): PixabayResponse
}