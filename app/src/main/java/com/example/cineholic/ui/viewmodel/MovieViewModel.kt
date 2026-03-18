package com.example.cineholic.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cineholic.data.api.MovieResponse
import com.example.cineholic.data.db.Rental
import com.example.cineholic.data.repository.MovieRepository
import com.example.cineholic.utils.Constants
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MovieViewModel(private val repository: MovieRepository) : ViewModel() {

    private val _movies = MutableStateFlow<List<MovieResponse>>(emptyList())
    val movies: StateFlow<List<MovieResponse>> = _movies.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val rentals: StateFlow<List<Rental>> = repository.getAllRentals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalPrice: StateFlow<Double> = rentals.map { rentalList ->
        rentalList.sumOf { it.days * Constants.RENTAL_PRICE_PER_DAY }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    init {
        fetchMovies()
    }

    private fun fetchMovies() {
        viewModelScope.launch {
            _isLoading.value = true
            _movies.value = repository.getMovies()
            _isLoading.value = false
        }
    }

    fun rentMovie(movie: MovieResponse) {
        viewModelScope.launch {
            repository.rentMovie(movie)
        }
    }

    fun increaseDays(rental: Rental) {
        viewModelScope.launch {
            repository.updateRentalDays(rental.id, rental.days + 1)
        }
    }

    fun decreaseDays(rental: Rental) {
        if (rental.days > 1) {
            viewModelScope.launch {
                repository.updateRentalDays(rental.id, rental.days - 1)
            }
        }
    }

    fun removeMovie(rental: Rental) {
        viewModelScope.launch {
            repository.removeRental(rental)
        }
    }
}

class MovieViewModelFactory(private val repository: MovieRepository) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MovieViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MovieViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
