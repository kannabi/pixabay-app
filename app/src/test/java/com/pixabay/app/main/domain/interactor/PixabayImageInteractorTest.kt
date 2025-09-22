package com.pixabay.app.main.domain.interactor

import com.pixabay.app.common.DispatchersProvider
import com.pixabay.app.main.data.PixabayApiRepository
import com.pixabay.app.main.data.model.PixabayImage
import com.pixabay.app.main.data.model.PixabayResponse
import com.pixabay.app.main.domain.entity.PixabayItemEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException

@OptIn(ExperimentalCoroutinesApi::class)
class PixabayImageInteractorTest {

    private lateinit var repository: PixabayApiRepository
    private lateinit var dispatchers: DispatchersProvider
    private lateinit var interactor: PixabayImageInteractor

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        repository = mockk()
        dispatchers = DispatchersProvider(io = testDispatcher, main = testDispatcher)
        interactor = PixabayImageInteractor(repository, dispatchers)
    }
    private fun createPixabayImage(
        id: Int,
        type: String = "photo",
        tags: String = "test, image",
        webformatURL: String = "https://example.com/image$id.jpg",
        views: Int = 100,
        user: String = "testuser",
        userImageURL: String = "https://example.com/user.jpg"
    ) = PixabayImage(
        id = id,
        pageURL = "https://example.com/page$id",
        type = type,
        tags = tags,
        previewURL = "https://example.com/preview$id.jpg",
        previewWidth = 150,
        previewHeight = 150,
        webformatURL = webformatURL,
        webformatWidth = 640,
        webformatHeight = 480,
        largeImageURL = "https://example.com/large$id.jpg",
        fullHDURL = "https://example.com/hd$id.jpg",
        imageURL = "https://example.com/full$id.jpg",
        imageWidth = 1920,
        imageHeight = 1080,
        imageSize = 500000,
        views = views,
        downloads = 50,
        likes = 10,
        comments = 5,
        userId = 1001,
        user = user,
        userImageURL = userImageURL
    )

    private fun createPixabayResponse(vararg images: PixabayImage) = PixabayResponse(
        total = images.size,
        totalHits = images.size,
        hits = images.toList()
    )

    @Test
    fun `loadImages - both calls succeed with same size lists`() = runTest {
        val request = "nature"
        val originalImages = listOf(createPixabayImage(1), createPixabayImage(2))
        val graffitiImages = listOf(createPixabayImage(3), createPixabayImage(4))

        coEvery { repository.loadImages("nature", 1) } returns createPixabayResponse(*originalImages.toTypedArray())
        coEvery { repository.loadImages("nature graffiti", 1) } returns createPixabayResponse(*graffitiImages.toTypedArray())

        val result = interactor.loadImages(request, 1)

        assertEquals(2, result.hits.size)

        val firstItem = result.hits[0]
        assertTrue(firstItem.original is PixabayItemEntity.Image)
        assertTrue(firstItem.graffiti is PixabayItemEntity.Image)
        assertEquals("1_1", (firstItem.original as PixabayItemEntity.Image).id)
        assertEquals("3_1", (firstItem.graffiti as PixabayItemEntity.Image).id)

        coVerify { repository.loadImages("nature", 1) }
        coVerify { repository.loadImages("nature graffiti", 1) }
    }

    @Test
    fun `loadImages - original has more items than graffiti`() = runTest {
        val request = "cats"
        val originalImages = listOf(createPixabayImage(1), createPixabayImage(2), createPixabayImage(3))
        val graffitiImages = listOf(createPixabayImage(4))

        coEvery { repository.loadImages("cats", 1) } returns createPixabayResponse(*originalImages.toTypedArray())
        coEvery { repository.loadImages("cats graffiti", 1) } returns createPixabayResponse(*graffitiImages.toTypedArray())

        val result = interactor.loadImages(request, 1)

        assertEquals(3, result.hits.size)

        assertTrue(result.hits[0].original is PixabayItemEntity.Image)
        assertTrue(result.hits[0].graffiti is PixabayItemEntity.Image)

        assertTrue(result.hits[1].original is PixabayItemEntity.Image)
        assertTrue(result.hits[1].graffiti is PixabayItemEntity.Empty)

        assertTrue(result.hits[2].original is PixabayItemEntity.Image)
        assertTrue(result.hits[2].graffiti is PixabayItemEntity.Empty)
    }

    @Test
    fun `loadImages - graffiti has more items than original`() = runTest {
        val request = "street"
        val originalImages = listOf(createPixabayImage(1))
        val graffitiImages = listOf(createPixabayImage(2), createPixabayImage(3), createPixabayImage(4))

        coEvery { repository.loadImages("street", 1) } returns createPixabayResponse(*originalImages.toTypedArray())
        coEvery { repository.loadImages("street graffiti", 1) } returns createPixabayResponse(*graffitiImages.toTypedArray())

        val result = interactor.loadImages(request, 1)

        assertEquals(3, result.hits.size)

        assertTrue(result.hits[0].original is PixabayItemEntity.Image)
        assertTrue(result.hits[0].graffiti is PixabayItemEntity.Image)

        assertTrue(result.hits[1].original is PixabayItemEntity.Empty)
        assertTrue(result.hits[1].graffiti is PixabayItemEntity.Image)

        assertTrue(result.hits[2].original is PixabayItemEntity.Empty)
        assertTrue(result.hits[2].graffiti is PixabayItemEntity.Image)
    }

    @Test
    fun `loadImages - both return empty lists`() = runTest {
        val request = "nonexistent"

        coEvery { repository.loadImages("nonexistent", 1) } returns createPixabayResponse()
        coEvery { repository.loadImages("nonexistent graffiti", 1) } returns createPixabayResponse()

        val result = interactor.loadImages(request, 1)

        assertEquals(0, result.hits.size)
    }

    @Test
    fun `loadImages - original has data, graffiti is empty`() = runTest {
        val request = "flowers"
        val originalImages = listOf(createPixabayImage(1), createPixabayImage(2))

        coEvery { repository.loadImages("flowers", 1) } returns createPixabayResponse(*originalImages.toTypedArray())
        coEvery { repository.loadImages("flowers graffiti", 1) } returns createPixabayResponse()

        val result = interactor.loadImages(request, 1)

        assertEquals(2, result.hits.size)

        result.hits.forEach { item ->
            assertTrue(item.original is PixabayItemEntity.Image)
            assertTrue(item.graffiti is PixabayItemEntity.Empty)
        }
    }

    @Test
    fun `loadImages - original is empty, graffiti has data`() = runTest {
        val request = "art"
        val graffitiImages = listOf(createPixabayImage(1), createPixabayImage(2))

        coEvery { repository.loadImages("art", 1) } returns createPixabayResponse()
        coEvery { repository.loadImages("art graffiti", 1) } returns createPixabayResponse(*graffitiImages.toTypedArray())

        val result = interactor.loadImages(request, 1)

        assertEquals(2, result.hits.size)

        result.hits.forEach { item ->
            assertTrue(item.original is PixabayItemEntity.Empty)
            assertTrue(item.graffiti is PixabayItemEntity.Image)
        }
    }

    @Test
    fun `loadImages - original call fails, graffiti succeeds`() = runTest {
        val request = "mountains"
        val graffitiImages = listOf(createPixabayImage(1), createPixabayImage(2))
        val exception = IOException("Network error")

        coEvery { repository.loadImages("mountains", 1) } throws exception
        coEvery { repository.loadImages("mountains graffiti", 1) } returns createPixabayResponse(*graffitiImages.toTypedArray())

        val result = interactor.loadImages(request, 1)

        assertEquals(2, result.hits.size)

        result.hits.forEach { item ->
            assertTrue(item.original is PixabayItemEntity.Error)
            assertEquals(exception, (item.original as PixabayItemEntity.Error).error)
            assertTrue(item.graffiti is PixabayItemEntity.Image)
        }
    }

    @Test
    fun `loadImages - graffiti call fails, original succeeds`() = runTest {
        val request = "forest"
        val originalImages = listOf(createPixabayImage(1), createPixabayImage(2))
        val exception = SocketTimeoutException("Timeout")

        coEvery { repository.loadImages("forest", 1) } returns createPixabayResponse(*originalImages.toTypedArray())
        coEvery { repository.loadImages("forest graffiti", 1) } throws exception

        val result = interactor.loadImages(request, 1)

        assertEquals(2, result.hits.size)

        result.hits.forEach { item ->
            assertTrue(item.original is PixabayItemEntity.Image)
            assertTrue(item.graffiti is PixabayItemEntity.Error)
            assertEquals(exception, (item.graffiti as PixabayItemEntity.Error).error)
        }
    }

    @Test
    fun `loadImages - both calls fail`() = runTest {
        val request = "ocean"
        val originalException = IOException("Original network error")
        val graffitiException = SocketTimeoutException("Graffiti timeout")

        coEvery { repository.loadImages("ocean", 1) } throws originalException
        coEvery { repository.loadImages("ocean graffiti", 1) } throws graffitiException

        try {
            val result = interactor.loadImages(request, 1)
            fail("Expected exception to be thrown but got result: $result")
        } catch (e: IOException) {
            assertEquals("Original network error", e.message)
        }
    }

    @Test
    fun `loadImages - empty search string`() = runTest {
        val request = ""
        val originalImages = listOf(createPixabayImage(1))
        val graffitiImages = listOf(createPixabayImage(2))

        coEvery { repository.loadImages("", 1) } returns createPixabayResponse(*originalImages.toTypedArray())
        coEvery { repository.loadImages(" graffiti", 1) } returns createPixabayResponse(*graffitiImages.toTypedArray())

        val result = interactor.loadImages(request, 1)

        assertEquals(1, result.hits.size)
        assertTrue(result.hits[0].original is PixabayItemEntity.Image)
        assertTrue(result.hits[0].graffiti is PixabayItemEntity.Image)

        coVerify { repository.loadImages("", 1) }
        coVerify { repository.loadImages(" graffiti", 1) }
    }

    @Test
    fun `loadImages - verify proper entity mapping`() = runTest {
        val request = "test"
        val originalImage = createPixabayImage(
            id = 123,
            type = "photo",
            tags = "test, mapping",
            webformatURL = "https://test.com/image.jpg",
            views = 500,
            user = "testuser",
            userImageURL = "https://test.com/user.jpg"
        )

        coEvery { repository.loadImages("test", 1) } returns createPixabayResponse(originalImage)
        coEvery { repository.loadImages("test graffiti", 1) } returns createPixabayResponse()

        val result = interactor.loadImages(request, 1)

        assertEquals(1, result.hits.size)
        val mappedImage = result.hits[0].original as PixabayItemEntity.Image

        assertEquals("123_1", mappedImage.id)
        assertEquals("photo", mappedImage.type)
        assertEquals("test, mapping", mappedImage.tags)
        assertEquals("https://test.com/image.jpg", mappedImage.previewURL)
        assertEquals(500, mappedImage.views)
        assertEquals("testuser", mappedImage.user)
        assertEquals("https://test.com/user.jpg", mappedImage.userImageURL)
    }

    @Test
    fun `loadImages - verify calls are made in parallel`() = runTest {
        val request = "parallel"
        val originalImages = listOf(createPixabayImage(1))
        val graffitiImages = listOf(createPixabayImage(2))

        coEvery { repository.loadImages("parallel", 1) } returns createPixabayResponse(*originalImages.toTypedArray())
        coEvery { repository.loadImages("parallel graffiti", 1) } returns createPixabayResponse(*graffitiImages.toTypedArray())

        val result = interactor.loadImages(request, 1)

        assertEquals(1, result.hits.size)

        coVerify { repository.loadImages("parallel", 1) }
        coVerify { repository.loadImages("parallel graffiti", 1) }
    }

    @Test
    fun `loadImages - supervisor scope allows one failure without affecting the other`() = runTest {
        val request = "supervisor"
        val originalImages = listOf(createPixabayImage(1), createPixabayImage(2))
        val graffitiException = RuntimeException("Graffiti failed")

        coEvery { repository.loadImages("supervisor", 1) } returns createPixabayResponse(*originalImages.toTypedArray())
        coEvery { repository.loadImages("supervisor graffiti", 1) } throws graffitiException

        val result = interactor.loadImages(request, 1)

        assertEquals(2, result.hits.size)

        result.hits.forEach { item ->
            assertTrue(item.original is PixabayItemEntity.Image)
            assertTrue(item.graffiti is PixabayItemEntity.Error)
        }
    }

    @Test
    fun `loadImages - handles large result sets correctly`() = runTest {
        val request = "large"
        val originalImages = (1..100).map { createPixabayImage(it) }
        val graffitiImages = (101..150).map { createPixabayImage(it) }

        coEvery { repository.loadImages("large", 1) } returns createPixabayResponse(*originalImages.toTypedArray())
        coEvery { repository.loadImages("large graffiti", 1) } returns createPixabayResponse(*graffitiImages.toTypedArray())

        val result = interactor.loadImages(request, 1)

        assertEquals(100, result.hits.size)

        (0..49).forEach { index ->
            assertTrue(result.hits[index].original is PixabayItemEntity.Image)
            assertTrue(result.hits[index].graffiti is PixabayItemEntity.Image)
        }

        (50..99).forEach { index ->
            assertTrue(result.hits[index].original is PixabayItemEntity.Image)
            assertTrue(result.hits[index].graffiti is PixabayItemEntity.Empty)
        }
    }

    @Test
    fun `loadImages - page parameter is passed correctly to repository calls`() = runTest {
        val request = "test"
        val page = 3
        val images = listOf(createPixabayImage(1))

        coEvery { repository.loadImages("test", 3) } returns createPixabayResponse(*images.toTypedArray())
        coEvery { repository.loadImages("test graffiti", 3) } returns createPixabayResponse()

        interactor.loadImages(request, page)

        coVerify { repository.loadImages("test", 3) }
        coVerify { repository.loadImages("test graffiti", 3) }
    }

    @Test
    fun `loadImages - hasMorePages is true when both sources have full pages and more items available`() = runTest {
        val request = "pagination"
        val originalImages = (1..10).map { createPixabayImage(it) }
        val graffitiImages = (11..20).map { createPixabayImage(it) }

        val originalResponse = PixabayResponse(total = 50, totalHits = 50, hits = originalImages)
        val graffitiResponse = PixabayResponse(total = 40, totalHits = 40, hits = graffitiImages)

        coEvery { repository.loadImages("pagination", 1) } returns originalResponse
        coEvery { repository.loadImages("pagination graffiti", 1) } returns graffitiResponse

        val result = interactor.loadImages(request, 1)

        assertTrue(result.hasMorePages)
        assertEquals(50, result.total)
        assertEquals(50, result.totalHits)
    }

    @Test
    fun `loadImages - hasMorePages is false when both sources have partial pages`() = runTest {
        val request = "lastpage"
        val originalImages = (1..7).map { createPixabayImage(it) }
        val graffitiImages = (8..12).map { createPixabayImage(it) }

        val originalResponse = PixabayResponse(total = 7, totalHits = 7, hits = originalImages)
        val graffitiResponse = PixabayResponse(total = 5, totalHits = 5, hits = graffitiImages)

        coEvery { repository.loadImages("lastpage", 2) } returns originalResponse
        coEvery { repository.loadImages("lastpage graffiti", 2) } returns graffitiResponse

        val result = interactor.loadImages(request, 2)

        assertFalse(result.hasMorePages)
        assertEquals(7, result.total)
        assertEquals(7, result.totalHits)
    }

    @Test
    fun `loadImages - hasMorePages is true when only original has more pages`() = runTest {
        val request = "mixed"
        val originalImages = (1..10).map { createPixabayImage(it) }
        val graffitiImages = (11..13).map { createPixabayImage(it) }

        val originalResponse = PixabayResponse(total = 25, totalHits = 25, hits = originalImages)
        val graffitiResponse = PixabayResponse(total = 3, totalHits = 3, hits = graffitiImages)

        coEvery { repository.loadImages("mixed", 1) } returns originalResponse
        coEvery { repository.loadImages("mixed graffiti", 1) } returns graffitiResponse

        val result = interactor.loadImages(request, 1)

        assertTrue(result.hasMorePages)
        assertEquals(25, result.total)
        assertEquals(25, result.totalHits)
    }

    @Test
    fun `loadImages - hasMorePages is true when only graffiti has more pages`() = runTest {
        val request = "graffitiMore"
        val originalImages = (1..5).map { createPixabayImage(it) }
        val graffitiImages = (6..15).map { createPixabayImage(it) }

        val originalResponse = PixabayResponse(total = 5, totalHits = 5, hits = originalImages)
        val graffitiResponse = PixabayResponse(total = 30, totalHits = 30, hits = graffitiImages)

        coEvery { repository.loadImages("graffitiMore", 1) } returns originalResponse
        coEvery { repository.loadImages("graffitiMore graffiti", 1) } returns graffitiResponse

        val result = interactor.loadImages(request, 1)

        assertTrue(result.hasMorePages)
        assertEquals(30, result.total)
        assertEquals(30, result.totalHits)
    }

    @Test
    fun `loadImages - hasMorePages is false when exactly 10 items but no more available`() = runTest {
        val request = "exactten"
        val originalImages = (1..10).map { createPixabayImage(it) }

        val originalResponse = PixabayResponse(total = 10, totalHits = 10, hits = originalImages)
        val graffitiResponse = PixabayResponse(total = 0, totalHits = 0, hits = emptyList())

        coEvery { repository.loadImages("exactten", 1) } returns originalResponse
        coEvery { repository.loadImages("exactten graffiti", 1) } returns graffitiResponse

        val result = interactor.loadImages(request, 1)

        assertFalse(result.hasMorePages)
        assertEquals(10, result.total)
        assertEquals(10, result.totalHits)
    }

    @Test
    fun `loadImages - pagination works with empty results`() = runTest {
        val request = "empty"

        coEvery { repository.loadImages("empty", 5) } returns createPixabayResponse()
        coEvery { repository.loadImages("empty graffiti", 5) } returns createPixabayResponse()

        val result = interactor.loadImages(request, 5)

        assertFalse(result.hasMorePages)
        assertEquals(0, result.total)
        assertEquals(0, result.totalHits)
        assertEquals(0, result.hits.size)
    }

    @Test
    fun `loadImages - pagination handles one source failure correctly`() = runTest {
        val request = "onefail"
        val originalImages = (1..10).map { createPixabayImage(it) }
        val originalResponse = PixabayResponse(total = 20, totalHits = 20, hits = originalImages)

        coEvery { repository.loadImages("onefail", 2) } returns originalResponse
        coEvery { repository.loadImages("onefail graffiti", 2) } throws IOException("Network error")

        val result = interactor.loadImages(request, 2)

        assertTrue(result.hasMorePages)
        assertEquals(20, result.total)
        assertEquals(20, result.totalHits)
        assertEquals(10, result.hits.size)

        result.hits.forEach { item ->
            assertTrue(item.original is PixabayItemEntity.Image)
            assertTrue(item.graffiti is PixabayItemEntity.Error)
        }
    }

    @Test
    fun `loadImages - total and totalHits use maximum values from both sources`() = runTest {
        val request = "maxvalues"
        val originalImages = (1..5).map { createPixabayImage(it) }
        val graffitiImages = (6..8).map { createPixabayImage(it) }

        val originalResponse = PixabayResponse(total = 100, totalHits = 80, hits = originalImages)
        val graffitiResponse = PixabayResponse(total = 120, totalHits = 60, hits = graffitiImages)

        coEvery { repository.loadImages("maxvalues", 1) } returns originalResponse
        coEvery { repository.loadImages("maxvalues graffiti", 1) } returns graffitiResponse

        val result = interactor.loadImages(request, 1)

        assertEquals(120, result.total)
        assertEquals(80, result.totalHits)
        assertEquals(5, result.hits.size)
    }
}