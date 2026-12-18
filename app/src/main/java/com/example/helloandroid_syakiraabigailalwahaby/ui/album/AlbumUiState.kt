package com.example.helloandroid_syakiraabigailalwahaby.ui.album

import com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto.AlbumDto
import com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto.PhotoDto

sealed interface AlbumListUiState {
    data object Loading : AlbumListUiState
    data class Success(val albums: List<AlbumDto>) : AlbumListUiState
    /** query kosong = server tidak mengirim data; query terisi = hasil pencarian kosong. */
    data class Empty(val query: String) : AlbumListUiState
    data class Error(val message: String) : AlbumListUiState
}

sealed interface AlbumDetailUiState {
    data object Loading : AlbumDetailUiState
    data class Success(val album: AlbumDto, val photos: List<PhotoDto>) : AlbumDetailUiState
    data class Empty(val album: AlbumDto) : AlbumDetailUiState
    data class Error(val message: String) : AlbumDetailUiState
}
