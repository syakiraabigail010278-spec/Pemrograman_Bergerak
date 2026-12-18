package com.example.helloandroid_syakiraabigailalwahaby.data

import com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto.AlbumDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ReactiveAlbumRepository(
    private val fetchAlbums: suspend () -> List<AlbumDto>
) {
    private val albums =
        MutableStateFlow<List<AlbumDto>>(emptyList())

    fun observeAlbums(): Flow<List<AlbumDto>> =
        albums.asStateFlow()

    suspend fun refresh() {
        albums.value = fetchAlbums()
    }
}