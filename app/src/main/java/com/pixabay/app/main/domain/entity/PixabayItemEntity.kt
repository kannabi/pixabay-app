package com.pixabay.app.main.domain.entity

import java.util.UUID

sealed class PixabayItemEntity(val id: String) {
    data class Image(
        val serverId: Int,
        val type: String,
        val tags: String,
        val previewURL: String,
        val views: Int,
        val user: String,
        val userImageURL: String,
    ) : PixabayItemEntity(serverId.toString())

    object Empty: PixabayItemEntity(UUID.randomUUID().toString())

    data class Error(val error: Throwable): PixabayItemEntity(UUID.randomUUID().toString())
}

data class PixabayResponseItemEntity(
    val original: PixabayItemEntity,
    val graffiti: PixabayItemEntity
)

