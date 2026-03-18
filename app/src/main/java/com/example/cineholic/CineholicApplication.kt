package com.example.cineholic

import android.app.Application
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.cineholic.data.api.MovieApiService
import com.example.cineholic.data.db.MovieDatabase
import com.example.cineholic.data.repository.MovieRepository
import com.example.cineholic.worker.MovieWorker
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class CineholicApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        scheduleRentalWorker()
    }

    private fun scheduleRentalWorker() {
        val workRequest = PeriodicWorkRequestBuilder<MovieWorker>(12, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(this).enqueue(workRequest)
    }
}

class AppContainer(context: android.content.Context) {
    private val json = Json { ignoreUnknownKeys = true }
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(MovieApiService.BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val apiService: MovieApiService by lazy {
        retrofit.create(MovieApiService::class.java)
    }

    private val database: MovieDatabase by lazy {
        MovieDatabase.getDatabase(context)
    }

    val repository: MovieRepository by lazy {
        MovieRepository(apiService, database.rentalDao())
    }
}
