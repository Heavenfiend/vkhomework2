// ui.screen/GifListScreen.kt
package com.example.vk_homework2.ui.screen

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.vk_homework2.model.GifItem
import com.example.vk_homework2.repository.GifRepository
import com.example.vk_homework2.ui.viewmodel.GifListViewModel
import com.example.vk_homework2.ui.viewmodel.GifUiState

@Composable
fun GifListScreen(
    modifier: Modifier = Modifier,
    viewModel: GifListViewModel = viewModel { GifListViewModel(GifRepository()) }
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            is GifUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is GifUiState.Error -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Ошибка загрузки")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.retry() }) {
                        Text("Повторить")
                    }
                }
            }
            else -> {
                val gifs = when (val state = uiState) {
                    is GifUiState.Success -> state.gifs
                    is GifUiState.LoadingMore -> {
                        (viewModel.uiState.value as? GifUiState.Success)?.gifs ?: emptyList()
                    }
                    else -> emptyList()
                }
                val showLoadingMore = uiState is GifUiState.LoadingMore
                val hasMore = (uiState as? GifUiState.Success)?.hasMore ?: false

                GifListContent(
                    gifs = gifs,
                    showLoadingMore = showLoadingMore,
                    onLoadMore = {
                        if (hasMore) viewModel.loadMore()
                    },
                    onItemClick = { index ->
                        Toast.makeText(context, "GIF #${index + 1}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun GifListContent(
    gifs: List<GifItem>,
    showLoadingMore: Boolean,
    onLoadMore: () -> Unit,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(gifs.size) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
            .collect { lastVisibleIndex ->
                if (gifs.isNotEmpty() && lastVisibleIndex >= gifs.size - 3) {
                    onLoadMore()
                }
            }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(
            items = gifs,
            key = { it.id }
        ) { gif ->
            val index = gifs.indexOf(gif)
            GifItemCard(
                imageUrl = gif.imageUrl,
                onClick = { onItemClick(index) }
            )
        }

        if (showLoadingMore) {
            item {
                Box(
                    modifier = Modifier
                        .fillParentMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
fun GifItemCard(
    imageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = imageUrl,
        contentDescription = null,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        contentScale = ContentScale.Crop
    )
}