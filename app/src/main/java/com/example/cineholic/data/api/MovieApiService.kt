package com.example.cineholic.data.api

import retrofit2.http.GET

interface MovieApiService {
    @GET("api/movies")
    suspend fun getMovies(): MovieApiResponse

    companion object {
        const val BASE_URL = "https://fooapi.com/"
    }
}
