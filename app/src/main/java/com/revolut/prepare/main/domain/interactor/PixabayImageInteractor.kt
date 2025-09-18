package com.revolut.prepare.main.domain.interactor

import com.revolut.prepare.main.data.PixabayApiRepository
import com.revolut.prepare.main.data.model.PixabayResponse
import com.revolut.prepare.main.domain.entity.PixabayResponseEntity
import com.revolut.prepare.main.domain.entity.PixabayItemEntity
import com.revolut.prepare.main.domain.entity.PixabayResponseItemEntity
import com.revolut.prepare.main.domain.mapper.toEntity
import com.revolut.prepare.main.domain.usecase.PixabayUseCase
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import kotlin.math.max

class PixabayImageInteractor @Inject constructor(
    private val pixabayApiRepository: PixabayApiRepository
): PixabayUseCase {
    override suspend fun loadImages(refresh: Boolean, request: String): PixabayResponseEntity {
        return supervisorScope {
            val originalDeferred = async(Dispatchers.IO) {
                pixabayApiRepository.loadImages(refresh, request)
            }
            val graffitiDeferred = async(Dispatchers.IO) {
                pixabayApiRepository.loadImages(refresh, "$request $GRAFFITI_TAG")
            }
            val original = originalDeferred.await()
            val graffiti = graffitiDeferred.await()

            val resultItemsSize = max(original.hits.size, graffiti.hits.size)
            return@supervisorScope PixabayResponseEntity(
                hits = (0 until resultItemsSize).map { i ->
                    PixabayResponseItemEntity(
                        original = original.getEntityOrEmpty(i),
                        graffiti = graffiti.getEntityOrEmpty(i)
                    )
                }
            )
        }
    }

    private fun PixabayResponse.getEntityOrEmpty(i: Int) =
        hits.getOrNull(i)?.toEntity() ?: PixabayItemEntity.Empty

    companion object {
        private const val GRAFFITI_TAG = "graffiti"
    }
}