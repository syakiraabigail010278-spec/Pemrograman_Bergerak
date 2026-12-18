package com.example.helloandroid_syakiraabigailalwahaby.data.repository

import com.example.helloandroid_syakiraabigailalwahaby.data.remote.AlbumApiService
import com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto.AlbumDto
import com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto.PhotoDto

/**
 * Entry point data layer untuk data album remote.
 * ViewModel hanya mengenal class ini, tidak mengenal Retrofit/anotasi HTTP/base URL.
 */
class AlbumRepository(
    private val api: AlbumApiService
) {
    suspend fun getAlbums(): List<AlbumDto> = api.getAlbums()

    suspend fun getAlbum(id: Int): AlbumDto = api.getAlbum(id)

    suspend fun getPhotosByAlbum(albumId: Int): List<PhotoDto> = api.getPhotosByAlbum(albumId)
}
