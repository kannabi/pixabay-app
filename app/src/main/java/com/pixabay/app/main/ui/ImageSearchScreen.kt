package com.pixabay.app.main.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.pixabay.app.main.domain.entity.PixabayItemEntity
import com.pixabay.app.main.domain.entity.PixabayResponseItemEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageSearchScreen(
    viewModel: ImageSearchViewModel = hiltViewModel(),
    onImageClick: (PixabayResponseItemEntity) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pixabay Search") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            OutlinedTextField(
                value = uiState.requestOrNull.orEmpty(),
                onValueChange = viewModel::updateSearchQuery,
                label = { Text("Search images") },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            keyboardController?.hide()
                            uiState.requestOrNull?.let(viewModel::searchImages)
                        }
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is ImageSearchState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is ImageSearchState.Data -> {
                val dataState = uiState as ImageSearchState.Data
                LazyColumn(
                    modifier = Modifier.padding(paddingValues),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(
                        items = dataState.allHits,
                        key = { item -> item.run { "${original.id}_${graffiti.id}" } }
                    ) { item ->
                        ImageResultItem(
                            item = item,
                            onImageClick = onImageClick
                        )
                    }

                    if (dataState.data.hasMorePages) {
                        item {
                            if (dataState.isLoadingMore) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            } else {
                                LaunchedEffect(Unit) {
                                    viewModel.loadMoreImages()
                                }
                            }
                        }
                    }
                }
            }

            is ImageSearchState.Empty,
            is ImageSearchState.Input -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Search for images to see results",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            is ImageSearchState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Oops, something went wrong: ${(uiState as ImageSearchState.Error).error}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private val ImageSearchState.requestOrNull: String?
    get() = if (this is HasRequest) {
        request
    } else {
        null
    }

@Composable
private fun ImageResultItem(
    item: PixabayResponseItemEntity,
    onImageClick: (PixabayResponseItemEntity) -> Unit,
) {
    val pages = listOf(item.original, item.graffiti).filter { it !is PixabayItemEntity.Empty }
    val pagerState = rememberPagerState(pageCount = { pages.size })

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                when (val imageItem = pages[page]) {
                    is PixabayItemEntity.Image -> {
                        val title = if (imageItem == item.original) "Original" else "Graffiti"
                        ImageSection(
                            title = title,
                            image = imageItem,
                            modifier = Modifier.fillMaxWidth(),
                            onImageClick = { onImageClick(item) }
                        )
                    }

                    is PixabayItemEntity.Empty -> {
                        Text(
                            text = "No image",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                    }

                    is PixabayItemEntity.Error -> {
                        Text(
                            text = "There was an error loading the image: ${imageItem.error}",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                    }
                }
            }

            if (pages.size > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(pages.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    color = if (isSelected)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                        )
                        if (index < pages.size - 1) {
                            Spacer(modifier = Modifier.size(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImageSection(
    title: String,
    image: PixabayItemEntity.Image,
    modifier: Modifier = Modifier,
    onImageClick: () -> Unit = {},
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        AsyncImage(
            model = image.previewURL,
            contentDescription = image.tags,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
                .clickable { onImageClick() },
            contentScale = ContentScale.Crop,
            onError = { error ->
                println("Failed to load image: ${image.previewURL} - ${error.result.throwable}")
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = image.tags,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

