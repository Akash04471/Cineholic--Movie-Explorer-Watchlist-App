package com.example.cineholic.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieApiResponse(
    val data: List<MovieResponse>
)

@Serializable
data class MovieResponse(
    val id: String,
    val title: String,
    @SerialName("poster")
    val posterUrl: String,
    @SerialName("imdbRating")
    val rating: String,
    @SerialName("plot")
    val description: String? = null
)
