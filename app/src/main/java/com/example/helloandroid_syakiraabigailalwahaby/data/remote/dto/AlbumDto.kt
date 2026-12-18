package com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Cermin JSON dari GET /albums dan GET /albums/{id}. */
data class AlbumDto(
    @SerializedName("userId") val userId: Int,
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String
)
