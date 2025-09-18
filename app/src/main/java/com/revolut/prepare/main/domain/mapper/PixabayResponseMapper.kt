package com.revolut.prepare.main.domain.mapper

import com.revolut.prepare.main.data.model.PixabayImage
import com.revolut.prepare.main.domain.entity.PixabayItemEntity

fun PixabayImage.toEntity(): PixabayItemEntity.Image {
    return PixabayItemEntity.Image(
        serverId = id,
        type = type,
        tags = tags,
        previewURL = webformatURL,
        views = views,
        user = user,
        userImageURL = userImageURL
    )
}