package com.revolut.prepare.main.data.retrofit

import com.revolut.prepare.main.data.model.PixabayResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface PixabayApiService {

    @GET("forecast.json")
    suspend fun findImages(
        @Query("key") key: String,
        @Query("q") q: String,
    ): PixabayResponse
}
