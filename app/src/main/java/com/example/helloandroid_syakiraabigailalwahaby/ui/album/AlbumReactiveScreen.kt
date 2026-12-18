package com.example.helloandroid_syakiraabigailalwahaby.ui.album

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AlbumReactiveScreen(
    vm: AlbumReactiveViewModel
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.padding(16.dp)
    ) {

        Text(
            text = "Reactive Album Search",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = vm::onQueryChange,
            label = { Text("Cari album...") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Button(onClick = vm::refresh) {
            Text("Refresh")
        }

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        state.error?.let { error ->
            Text("Error: $error")

            Button(onClick = vm::refresh) {
                Text("Coba Lagi")
            }
        }

        if (!state.isLoading &&
            state.error == null &&
            state.albums.isEmpty()
        ) {
            Text("Album tidak ditemukan")
        }

        if (state.selectedAlbumId != null) {
            Text(
                "Album dipilih: ${state.selectedAlbumId}"
            )
        }

        LazyColumn {
            items(
                state.albums,
                key = { it.id }
            ) { album ->

                Text(
                    text = album.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            vm.selectAlbum(album.id)
                        }
                        .padding(12.dp)
                )
            }
        }
    }
}