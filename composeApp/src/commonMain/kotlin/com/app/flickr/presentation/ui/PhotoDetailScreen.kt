package com.app.flickr.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.app.flickr.presentation.viewmodel.PhotoDetailEvent
import com.app.flickr.presentation.viewmodel.PhotoDetailViewModel
import org.koin.compose.koinInject
import coil3.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoDetailScreen(navController: NavController, photoId: String, viewModel: PhotoDetailViewModel = koinInject()) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(photoId) {
        viewModel.onEvent(PhotoDetailEvent.LoadPhoto(photoId))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Photo Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.error != null) {
                Text("Error: ${state.error}", modifier = Modifier.align(Alignment.Center))
            } else if (state.photo != null) {
                val photo = state.photo!!
                Column(modifier = Modifier.padding(16.dp)) {
                    AsyncImage(
                        model = photo.largeUrl,
                        contentDescription = photo.title,
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = photo.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "by ${photo.owner}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Taken on: ${photo.dateTaken}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
