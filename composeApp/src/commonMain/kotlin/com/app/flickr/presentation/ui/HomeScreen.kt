package com.app.flickr.presentation.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.app.flickr.presentation.permissions.rememberPermissionHandler
import com.app.flickr.presentation.ui.components.SkeletonGridItem
import com.app.flickr.presentation.viewmodel.HomeEvent
import com.app.flickr.presentation.viewmodel.HomeViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController, viewModel: HomeViewModel = koinInject()
) {
    val state by viewModel.state.collectAsState()
    var isSearchActive by remember { mutableStateOf(false) }
    val lazyGridState = rememberLazyGridState()
    var searchText by remember { mutableStateOf("") }
    val permissionHandler = rememberPermissionHandler()

    LaunchedEffect(Unit) {
        if (!permissionHandler.isGranted) {
            permissionHandler.launchRequest()
        }
    }

    LaunchedEffect(state.query) {
        if (searchText != state.query) {
            searchText = state.query
        }
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = lazyGridState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisibleItemIndex >= totalItems - 5
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            viewModel.onEvent(HomeEvent.LoadMore)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (!isSearchActive) {
                        Text("Flickr Browser")
                    }
                },
                actions = {
                    if (isSearchActive) {
                        OutlinedTextField(
                            // --- FIX: Use the local searchText state for the value ---
                            value = searchText,
                            // --- FIX: Update both local state and ViewModel on change ---
                            onValueChange = {
                                searchText = it // Update UI instantly
                                viewModel.onEvent(HomeEvent.Search(it)) // Notify ViewModel for debounce
                            },
                            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp),
                            placeholder = { Text("Search photos...") },
                            trailingIcon = {
                                IconButton(onClick = {
                                    if (searchText.isNotEmpty()) {
                                        searchText = "" // Clear UI instantly
                                        viewModel.onEvent(HomeEvent.ClearSearch)
                                    } else {
                                        isSearchActive = false
                                    }
                                }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Clear or close search"
                                    )
                                }
                            }
                        )
                    } else {
                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyVerticalGrid(
                state = lazyGridState,
                columns = GridCells.Adaptive(minSize = 128.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(8.dp)
            ) {
                items(state.photos, key = { it.id }) { photo ->
                    AsyncImage(
                        model = photo.url,
                        contentDescription = photo.title,
                        modifier = Modifier
                            .padding(4.dp)
                            .aspectRatio(1f)
                            .clickable {
                                navController.navigate("photoDetail/${photo.id}")
                            },
                        contentScale = ContentScale.Crop
                    )
                }
            }

            if (state.isLoading && state.photos.isEmpty()) {
                SkeletonGridItem()
            } else if (state.error != null && state.photos.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.error!!, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.onEvent(HomeEvent.Retry) }) {
                        Text("Retry")
                    }
                }
            }
        }
    }
}
