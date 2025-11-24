package com.example.flightsearch.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.flightsearch.app.FlightSearchApplication
import com.example.flightsearch.data.FlightRepository
import com.example.flightsearch.data.Favorite
import com.example.flightsearch.data.Airport
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FlightSearchViewModel(private val repository: FlightRepository) : ViewModel() {

    val searchText: StateFlow<String> = repository.searchTextFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, "")

    fun saveSearchText(text: String) = viewModelScope.launch {
        repository.saveSearchText(text)
    }

    fun searchAirports(query: String) = repository.searchAirports(query)
    fun getFavoriteFlights() = repository.getFavoriteFlights()
    fun getFlightsFrom(departureCode: String) = repository.getFlightsFrom(departureCode)

    fun addFavorite(departure: String, destination: String) = viewModelScope.launch {
        repository.addFavorite(departure, destination)
    }

    fun removeFavorite(favorite: Favorite) = viewModelScope.launch {
        repository.removeFavorite(favorite)
    }

    companion object {
        val factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as FlightSearchApplication)
                FlightSearchViewModel(app.repository)
            }
        }
    }
}