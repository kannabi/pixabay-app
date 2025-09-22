package com.pixabay.app.main.domain.entity


data class PixabayResponseEntity(
    val hits: List<PixabayResponseItemEntity>,
    val total: Int,
    val totalHits: Int,
    val hasMorePages: Boolean
)