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
    override suspend fun loadImages(request: String, page: Int): PixabayResponseEntity {
        return supervisorScope {
            val originalDeferred = async(dispatchers.io) {
                getPixabayResult(request, page)
            }
            val graffitiDeferred = async(dispatchers.io) {
                getPixabayResult("$request $GRAFFITI_TAG", page)
            }
            val original = originalDeferred.await()
            val graffiti = graffitiDeferred.await()

            if (original is PixabayResult.Error && graffiti is PixabayResult.Error) {
                throw original.error
            }

            val resultItemsSize = max(original.size, graffiti.size)
            val hasMorePages = original.hasMorePages() || graffiti.hasMorePages()
            val total = maxOf(original.total, graffiti.total)
            val totalHits = maxOf(original.totalHits, graffiti.totalHits)

            val pageString = page.toString()
            return@supervisorScope PixabayResponseEntity(
                hits = (0 until resultItemsSize).map { i ->
                    PixabayResponseItemEntity(
                        original = original.getEntity(i, pageString),
                        graffiti = graffiti.getEntity(i, pageString)
                    )
                },
                total = total,
                totalHits = totalHits,
                hasMorePages = hasMorePages
            )
        }
    }

    private suspend fun getPixabayResult(request: String, page: Int): PixabayResult = try {
        PixabayResult.Success(pixabayApiRepository.loadImages(request, page))
    } catch (e: Exception) {
        PixabayResult.Error(e)
    }

    // Pixabay может возвращать одни и те же айтемы на разных страницах.
    // нам это не подходит, поскольку мы строим из них ключи в композе
    private fun PixabayResult.getEntity(i: Int, idSalt: String): PixabayItemEntity =
        when (this) {
            is PixabayResult.Error -> PixabayItemEntity.Error(this.error)
            is PixabayResult.Success -> this.data.hits.getOrNull(i)?.toEntity(idSalt) ?: PixabayItemEntity.Empty
        }

    companion object {
        private const val GRAFFITI_TAG = "graffiti"
    }

    private sealed class PixabayResult {

        abstract val size: Int
        abstract val total: Int
        abstract val totalHits: Int

        abstract fun hasMorePages(): Boolean

        data class Success(val data: PixabayResponse) : PixabayResult() {
            override val size: Int = data.hits.size
            override val total: Int = data.total
            override val totalHits: Int = data.totalHits

            override fun hasMorePages(): Boolean {
                return data.hits.size == 10 && data.hits.size < data.totalHits
            }
        }
        data class Error(val error: Throwable) : PixabayResult() {
            override val size: Int = 0
            override val total: Int = 0
            override val totalHits: Int = 0

            override fun hasMorePages(): Boolean = false
        }
    }
}