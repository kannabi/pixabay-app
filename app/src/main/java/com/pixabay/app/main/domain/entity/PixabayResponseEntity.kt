package com.pixabay.app.main.domain.entity


data class PixabayResponseEntity(
//    val totalHits: Int,
    val hits: List<PixabayResponseItemEntity>
)