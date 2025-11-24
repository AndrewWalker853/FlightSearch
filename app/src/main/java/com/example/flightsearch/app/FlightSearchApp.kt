package com.example.flightsearch.app

import kotlinx.coroutines.flow.flowOf
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearch.data.Airport
import com.example.flightsearch.data.Favorite

@Composable
fun FlightSearchApp(viewModel: FlightSearchViewModel = viewModel(factory = FlightSearchViewModel.factory)) {
    val searchText by viewModel.searchText.collectAsState()
    var inputText by remember { mutableStateOf(searchText) }
    var selectedAirport by remember { mutableStateOf<Airport?>(null) }

    val suggestions by viewModel.searchAirports(inputText).collectAsState(initial = emptyList())
    val favorites by viewModel.getFavoriteFlights().collectAsState(initial = emptyList())

    // Only query flights if an airport is selected
    val flightsFromSelected by remember(selectedAirport) {
        derivedStateOf {
            if (selectedAirport != null) {
                viewModel.getFlightsFrom(selectedAirport!!.iata_code)
            } else {
                // Return empty list as Flow
                flowOf(emptyList<Airport>())
            }
        }
    }.value.collectAsState(initial = emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Search field
        OutlinedTextField(
            value = inputText,
            onValueChange = {
                inputText = it
                viewModel.saveSearchText(it)
                selectedAirport = null // Reset selected airport when typing
            },
            label = { Text("Enter airport name or IATA code") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            inputText.isNotBlank() && selectedAirport == null -> {
                // Show autocomplete suggestions
                Text("Suggestions:", style = MaterialTheme.typography.titleMedium)
                LazyColumn {
                    items(suggestions) { airport ->
                        Text(
                            "${airport.iata_code} - ${airport.name}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedAirport = airport }
                                .padding(8.dp)
                        )
                    }
                }
            }
            selectedAirport != null -> {
                // Show flights from selected airport
                Text("Flights from ${selectedAirport!!.iata_code}:", style = MaterialTheme.typography.titleMedium)
                LazyColumn {
                    items(flightsFromSelected) { airport ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${airport.iata_code} - ${airport.name}")
                            Button(
                                onClick = {
                                    viewModel.addFavorite(selectedAirport!!.iata_code, airport.iata_code)
                                },
                                enabled = favorites.none {
                                    it.departure_code == selectedAirport!!.iata_code && it.destination_code == airport.iata_code
                                } // disable button if already favorite
                            ) {
                                Text("Save Favorite")
                            }
                        }
                    }
                }
            }
            else -> {
                // Show favorite flights when search is empty
                Text("Favorite Flights:", style = MaterialTheme.typography.titleMedium)
                LazyColumn {
                    items(favorites) { favorite ->
                        Text(
                            "${favorite.departure_code} -> ${favorite.destination_code}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}