package com.example.helloandroid_syakiraabigailalwahaby.ui.album

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto.AlbumDto
import com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto.PhotoDto

/**
 * Route: satu-satunya tempat yang "mengenal" ViewModel.
 * Navigasi list -> detail memakai state sederhana (selectedAlbumId) yang
 * bertahan saat rotasi karena memakai rememberSaveable.
 */
@Composable
fun AlbumRoute(
    viewModel: AlbumViewModel,
    modifier: Modifier = Modifier
) {
    val listState by viewModel.listState.collectAsStateWithLifecycle()
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    var selectedAlbumId by rememberSaveable { mutableStateOf<Int?>(null) }

    val albumId = selectedAlbumId
    if (albumId == null) {
        AlbumListScreen(
            state = listState,
            query = query,
            onQueryChange = viewModel::onQueryChange,
            onAlbumClick = { selectedAlbumId = it },
            onRetry = viewModel::loadAlbums,
            modifier = modifier
        )
    } else {
        // Tombol back sistem kembali ke list, bukan keluar aplikasi
        BackHandler {
            selectedAlbumId = null
            viewModel.clearDetail()
        }
        LaunchedEffect(albumId) { viewModel.loadDetail(albumId) }
        AlbumDetailScreen(
            state = detailState,
            onBack = {
                selectedAlbumId = null
                viewModel.clearDetail()
            },
            onRetry = { viewModel.loadDetail(albumId, force = true) },
            modifier = modifier
        )
    }
}

@Composable
fun AlbumListScreen(
    state: AlbumListUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onAlbumClick: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Cari judul album...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (state) {
            AlbumListUiState.Loading -> LoadingView()
            is AlbumListUiState.Empty -> EmptyView(
                if (state.query.isBlank()) "Belum ada album."
                else "Tidak ada album yang cocok dengan \"${state.query}\"."
            )
            is AlbumListUiState.Error -> ErrorView(message = state.message, onRetry = onRetry)
            is AlbumListUiState.Success -> {
                Text(
                    text = "Total: ${state.albums.size} album",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                AlbumList(albums = state.albums, onAlbumClick = onAlbumClick)
            }
        }
    }
}

@Composable
private fun AlbumList(
    albums: List<AlbumDto>,
    onAlbumClick: (Int) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(albums, key = { it.id }) { album ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAlbumClick(album.id) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = album.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Album #${album.id} • User ${album.userId}",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
fun AlbumDetailScreen(
    state: AlbumDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Kembali ke daftar") }

        when (state) {
            AlbumDetailUiState.Loading -> LoadingView()
            is AlbumDetailUiState.Error -> ErrorView(message = state.message, onRetry = onRetry)
            is AlbumDetailUiState.Empty -> {
                AlbumHeader(album = state.album, photoCount = 0)
                EmptyView("Album ini belum memiliki foto.")
            }
            is AlbumDetailUiState.Success -> {
                AlbumHeader(album = state.album, photoCount = state.photos.size)
                PhotoList(photos = state.photos)
            }
        }
    }
}

@Composable
private fun AlbumHeader(album: AlbumDto, photoCount: Int) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = album.title, style = MaterialTheme.typography.titleLarge)
        Text(
            text = "Album #${album.id} • User ${album.userId} • $photoCount foto",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun PhotoList(photos: List<PhotoDto>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(photos, key = { it.id }) { photo ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = photo.title, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Foto #${photo.id}",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingView() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(12.dp))
            Text("Memuat data...")
        }
    }
}

@Composable
private fun EmptyView(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = message, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
            Button(onClick = onRetry) { Text("Coba Lagi") }
        }
    }
}
