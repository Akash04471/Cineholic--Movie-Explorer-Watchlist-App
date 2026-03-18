package com.example.cineholic.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RentalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRental(rental: Rental)

    @Query("SELECT * FROM rentals")
    fun getAllRentals(): Flow<List<Rental>>

    @Query("UPDATE rentals SET days = :days WHERE id = :id")
    suspend fun updateRentalDays(id: Int, days: Int)

    @Delete
    suspend fun deleteRental(rental: Rental)

    @Query("SELECT * FROM rentals WHERE movieId = :movieId LIMIT 1")
    suspend fun getRentalByMovieId(movieId: Int): Rental?
}
