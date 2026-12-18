package com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Cermin JSON dari GET /albums/{id}/photos. */
data class PhotoDto(
    @SerializedName("albumId") val albumId: Int,
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("url") val url: String,
    @SerializedName("thumbnailUrl") val thumbnailUrl: String
)
