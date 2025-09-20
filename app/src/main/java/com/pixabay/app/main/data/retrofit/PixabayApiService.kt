package com.pixabay.app.main.data.retrofit

import com.pixabay.app.main.data.model.PixabayResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface PixabayApiService {

    @GET("/api")
    suspend fun findImages(
        @Query("key") key: String,
        @Query("q") q: String,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int,
    ): PixabayResponse
}
