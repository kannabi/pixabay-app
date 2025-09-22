package com.pixabay.app.main.domain.mapper

import com.pixabay.app.main.data.model.PixabayImage
import com.pixabay.app.main.domain.entity.PixabayItemEntity

fun PixabayImage.toEntity(idSalt: String): PixabayItemEntity.Image {
    return PixabayItemEntity.Image(
        id = "${id}_$idSalt",
        type = type,
        tags = tags,
        previewURL = webformatURL,
        views = views,
        user = user,
        userImageURL = userImageURL
    )
}