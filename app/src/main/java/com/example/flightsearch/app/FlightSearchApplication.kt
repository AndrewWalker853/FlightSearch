package com.example.flightsearch.app

import android.app.Application
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.core.DataStore
import com.example.flightsearch.data.AppDatabase
import com.example.flightsearch.data.FlightRepository

class FlightSearchApplication : Application() {

    // DataStore for storing the search text
    val dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

    // Lazy init database
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

    // Lazy init repository
    val repository: FlightRepository by lazy {
        FlightRepository(database.flightDao(), dataStore)
    }
}