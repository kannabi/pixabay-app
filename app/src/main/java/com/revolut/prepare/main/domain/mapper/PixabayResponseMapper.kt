package com.revolut.prepare.main.domain.mapper

import com.revolut.prepare.main.data.model.PixabayResponse
import com.revolut.prepare.main.data.model.PixabayImage
import com.revolut.prepare.main.domain.entity.PixabayItemEntity
import com.revolut.prepare.main.domain.entity.PixabayResponseEntity
import com.revolut.prepare.main.domain.entity.PixabayResponseItemEntity

fun PixabayImage.toEntity(): PixabayItemEntity.Image {
    return PixabayItemEntity.Image(
        id = id,
        type = type,
        tags = tags,
        previewURL = previewURL,
        views = views,
        user = user,
        userImageURL = userImageURL
    )
}