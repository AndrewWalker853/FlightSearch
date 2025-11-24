package com.example.flightsearch.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FlightRepository(
    private val flightDao: FlightDao,
    private val dataStore: DataStore<Preferences>
) {
    private val SEARCH_TEXT_KEY = stringPreferencesKey("search_text")

    // Save search text to DataStore
    suspend fun saveSearchText(text: String) {
        dataStore.edit { preferences ->
            preferences[SEARCH_TEXT_KEY] = text
        }
    }

    // Retrieve search text from DataStore
    val searchTextFlow: Flow<String> = dataStore.data
        .map { preferences ->
            preferences[SEARCH_TEXT_KEY] ?: ""
        }

    // Query airports for autocomplete suggestions
    fun searchAirports(query: String): Flow<List<Airport>> {
        val searchQuery = "%${query}%"
        return flightDao.searchAirports(searchQuery)
    }

    // Get all favorite flights
    fun getFavoriteFlights(): Flow<List<Favorite>> = flightDao.getAllFavorites()

    // Get available flights from a departure airport
    fun getFlightsFrom(departureCode: String): Flow<List<Airport>> =
        flightDao.getFlightsFrom(departureCode)

    // Add a favorite flight
    suspend fun addFavorite(departureCode: String, destinationCode: String) {
        flightDao.insertFavorite(Favorite(0, departureCode, destinationCode))
    }

    // Remove a favorite flight
    suspend fun removeFavorite(favorite: Favorite) {
        flightDao.deleteFavorite(favorite)
    }
}