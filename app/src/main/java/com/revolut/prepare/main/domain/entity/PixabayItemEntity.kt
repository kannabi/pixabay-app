package com.revolut.prepare.main.domain.entity

sealed class PixabayItemEntity {
    data class Image(
        val id: Int,
        val type: String,
        val tags: String,
        val previewURL: String,
        val views: Int,
        val user: String,
        val userImageURL: String,
    ) : PixabayItemEntity()

    object Empty: PixabayItemEntity()
}

data class PixabayResponseItemEntity(
    val original: PixabayItemEntity,
    val graffiti: PixabayItemEntity
)

