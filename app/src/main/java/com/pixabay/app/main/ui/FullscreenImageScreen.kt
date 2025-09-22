package com.pixabay.app.main.ui

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.pixabay.app.main.domain.entity.PixabayItemEntity
import com.pixabay.app.main.domain.entity.PixabayResponseItemEntity
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

@Composable
fun FullscreenImageScreen(
    item: PixabayResponseItemEntity,
    onClose: () -> Unit,
) {
    val pages = listOf(item.original, item.graffiti).filter { it !is PixabayItemEntity.Empty }
    val pagerState = rememberPagerState(pageCount = { pages.size })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (val imageItem = pages[page]) {
                is PixabayItemEntity.Image -> {
                    ZoomableImage(
                        image = imageItem,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                is PixabayItemEntity.Empty -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No image available",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                is PixabayItemEntity.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Can't load image: ${imageItem.error.message}",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        if (pages.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(pages.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = if (isSelected)
                                    Color.White
                                else
                                    Color.White.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                    )
                    if (index < pages.size - 1) {
                        Spacer(modifier = Modifier.size(12.dp))
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            val currentImage = pages[pagerState.currentPage]
            if (currentImage is PixabayItemEntity.Image) {
                val title = if (currentImage == item.original) "Original" else "Graffiti"
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun ZoomableImage(
    image: PixabayItemEntity.Image,
    modifier: Modifier = Modifier,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<Throwable>(EmptyException()) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    fun clampOffset(scale: Float, raw: Offset, size: IntSize): Offset {
        if (size.width == 0 || size.height == 0) return Offset.Zero
        val w = size.width.toFloat()
        val h = size.height.toFloat()
        val maxX = max(0f, (w * scale - w) / 2f)
        val maxY = max(0f, (h * scale - h) / 2f)
        return Offset(
            x = raw.x.coerceIn(-maxX, maxX),
            y = raw.y.coerceIn(-maxY, maxY)
        )
    }

    val scrollDispatcher = remember { NestedScrollDispatcher() }

    val nested = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                Log.d("QUOKKA", "NestedScrollConnection onPreScroll available=$available source=$source")
                return super.onPreScroll(available, source)
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                Log.d(
                    "QUOKKA",
                    "NestedScrollConnection onPostScroll consumed=$consumed available=$available source=$source"
                )
                return super.onPostScroll(consumed, available, source)
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                Log.d("QUOKKA", "NestedScrollConnection onPostFling available=$available consumed=$consumed")
                return super.onPostFling(consumed, available)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                Log.d("QUOKKA", "NestedScrollConnection onPreFling available=$available")
                return super.onPreFling(available)
            }
        }
    }


    Box(
        modifier = modifier
            .onSizeChanged { containerSize = it }
            .nestedScroll(dispatcher = scrollDispatcher, connection = nested)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    Log.d("QUOKKA", "awaitEachGesture down at ${down.position}")

                    var zoom = 1f
                    var pan = Offset.Zero
                    var pastTouchSlop = false
                    val touchSlop = viewConfiguration.touchSlop

                    do {
                        val event = awaitPointerEvent()
                        val canceled = event.changes.any { it.isConsumed }
                        if (canceled) break

                        val zoomChange = event.calculateZoom()
                        val panChange = event.calculatePan()

                        Log.d("QUOKKA", "awaitEachGesture zoomChange=$zoomChange panChange=$panChange scale=$scale")

                        if (!pastTouchSlop) {
                            zoom *= zoomChange
                            pan += panChange

                            val centroidSize = event.calculateCentroidSize(useCurrent = false)
                            val zoomMotion = abs(1 - zoom) * centroidSize
                            val panMotion = sqrt(pan.getDistanceSquared())

                            if (zoomMotion > touchSlop || panMotion > touchSlop) {
                                pastTouchSlop = true
                            }
                        }

                        if (pastTouchSlop) {
                            val centroidSize = event.calculateCentroidSize(useCurrent = false)
                            val zoomMotion = abs(1 - zoomChange) * centroidSize

                            if (zoomChange != 1f && zoomMotion > 0.01f) {
                                Log.d("QUOKKA", "awaitEachGesture handling zoom: zoomChange=$zoomChange")
                                val newScale = (scale * zoomChange).coerceIn(1f, 5f)
                                scale = newScale
                                if (newScale == 1f) {
                                    offset = Offset.Zero
                                    Log.d("QUOKKA", "awaitEachGesture zoom reset to 1f")
                                }
                                event.changes.forEach { it.consume() }
                            }
                            else if (panChange != Offset.Zero) {
                                if (scale > 1f) {
                                    Log.d("QUOKKA", "awaitEachGesture pan when zoomed: panChange=$panChange")
                                    val nextOffset = offset + panChange
                                    offset = clampOffset(scale, nextOffset, containerSize)
                                    event.changes.forEach { it.consume() }
                                } else {
                                    Log.d("QUOKKA", "awaitEachGesture pan when not zoomed - letting pager handle")
                                }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
        ,
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = image.previewURL,
            contentDescription = image.tags,
            modifier = Modifier
                .fillMaxSize()
                .clip(MaterialTheme.shapes.medium)
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                ),
            contentScale = ContentScale.Fit,
            onState = { state ->
                isLoading = state is AsyncImagePainter.State.Loading
                if (state is AsyncImagePainter.State.Error) {
                    error = state.result.throwable ?: EmptyException()
                }
            }
        )

        if (isLoading) CircularProgressIndicator(color = Color.White)
        if (error !is EmptyException) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Can't load image: ${error.message}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

private class EmptyException: Exception()
