package com.example.helloandroid_syakiraabigailalwahaby.data.remote

import com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto.AlbumDto
import com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto.PhotoDto
import retrofit2.http.GET
import retrofit2.http.Path

interface AlbumApiService {

    @GET("albums")
    suspend fun getAlbums(): List<AlbumDto>

    @GET("albums/{id}")
    suspend fun getAlbum(@Path("id") id: Int): AlbumDto

    @GET("albums/{id}/photos")
    suspend fun getPhotosByAlbum(@Path("id") albumId: Int): List<PhotoDto>
}
