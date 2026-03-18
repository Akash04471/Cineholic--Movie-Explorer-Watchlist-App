package com.example.cineholic.data.repository

import com.example.cineholic.data.api.MovieApiService
import com.example.cineholic.data.api.MovieResponse
import com.example.cineholic.data.db.Rental
import com.example.cineholic.data.db.RentalDao
import kotlinx.coroutines.flow.Flow

class MovieRepository(
    private val apiService: MovieApiService,
    private val rentalDao: RentalDao
) {
    suspend fun getMovies(): List<MovieResponse> {
        return try {
            apiService.getMovies().data
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getAllRentals(): Flow<List<Rental>> = rentalDao.getAllRentals()

    suspend fun rentMovie(movie: MovieResponse) {
        val existing = rentalDao.getRentalByMovieId(movie.id.toIntOrNull() ?: 0)
        if (existing == null) {
            rentalDao.insertRental(
                Rental(
                    movieId = movie.id.toIntOrNull() ?: 0,
                    title = movie.title,
                    posterUrl = movie.posterUrl,
                    rating = movie.rating.toDoubleOrNull() ?: 0.0,
                    days = 1
                )
            )
        }
    }

    suspend fun updateRentalDays(id: Int, days: Int) {
        if (days > 0) {
            rentalDao.updateRentalDays(id, days)
        }
    }

    suspend fun removeRental(rental: Rental) {
        rentalDao.deleteRental(rental)
    }
}
