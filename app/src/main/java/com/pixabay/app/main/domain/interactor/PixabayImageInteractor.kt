package com.pixabay.app.main.domain.interactor

import com.pixabay.app.common.DispatchersProvider
import com.pixabay.app.main.data.PixabayApiRepository
import com.pixabay.app.main.data.model.PixabayResponse
import com.pixabay.app.main.domain.entity.PixabayResponseEntity
import com.pixabay.app.main.domain.entity.PixabayItemEntity
import com.pixabay.app.main.domain.entity.PixabayResponseItemEntity
import com.pixabay.app.main.domain.mapper.toEntity
import com.pixabay.app.main.domain.usecase.PixabayUseCase
import jakarta.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import kotlin.math.max

class PixabayImageInteractor @Inject constructor(
    private val pixabayApiRepository: PixabayApiRepository,
    private val dispatchers: DispatchersProvider
): PixabayUseCase {
    override suspend fun loadImages(request: String): PixabayResponseEntity {
        return supervisorScope {
            val originalDeferred = async(dispatchers.io) {
                getPixabayResult(request)
            }
            val graffitiDeferred = async(dispatchers.io) {
                getPixabayResult("$request $GRAFFITI_TAG")
            }
            val original = originalDeferred.await()
            val graffiti = graffitiDeferred.await()

            if (original is PixabayResult.Error && graffiti is PixabayResult.Error) {
                throw original.error
            }

            val resultItemsSize = max(original.size, graffiti.size)
            return@supervisorScope PixabayResponseEntity(
                hits = (0 until resultItemsSize).map { i ->
                    PixabayResponseItemEntity(
                        original = original.getEntity(i),
                        graffiti = graffiti.getEntity(i)
                    )
                }
            )
        }
    }

    private suspend fun getPixabayResult(request: String): PixabayResult = try {
        PixabayResult.Success(pixabayApiRepository.loadImages(request))
    } catch (e: Exception) {
        PixabayResult.Error(e)
    }

    private fun PixabayResult.getEntity(i: Int) =
        when (this) {
            is PixabayResult.Error -> PixabayItemEntity.Error(this.error)
            is PixabayResult.Success -> this.data.hits.getOrNull(i)?.toEntity() ?: PixabayItemEntity.Empty
        }

    companion object {
        private const val GRAFFITI_TAG = "graffiti"
    }

    private sealed class PixabayResult {

        abstract val size: Int
        data class Success(val data: PixabayResponse) : PixabayResult() {
            override val size: Int = data.hits.size
        }
        data class Error(val error: Throwable) : PixabayResult() {
            override val size: Int = 0
        }
    }
}