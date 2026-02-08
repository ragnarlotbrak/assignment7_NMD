package com.example.weatherapp.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.weatherapp.model.FavoriteCity
import com.example.weatherapp.viewmodel.FavoritesViewModel

class FavoritesActivity : ComponentActivity() {
    private val viewModel: FavoritesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.signIn()

        setContent {
            FavoritesScreen(viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(viewModel: FavoritesViewModel) {
    val favorites by viewModel.favorites.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var cityName by remember { mutableStateOf("") }
    var cityNote by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Favorites") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Favorite")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (favorites.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No favorites yet")
                }
            } else {
                LazyColumn {
                    items(favorites) { city ->
                        FavoriteItem(
                            city = city,
                            onDelete = { viewModel.removeFavorite(city.id) }
                        )
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Add Favorite City") },
                text = {
                    Column {
                        TextField(
                            value = cityName,
                            onValueChange = { cityName = it },
                            label = { Text("City Name") }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = cityNote,
                            onValueChange = { cityNote = it },
                            label = { Text("Note") }
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (cityName.isNotBlank()) {
                            viewModel.addFavorite(cityName, cityNote)
                            cityName = ""
                            cityNote = ""
                            showDialog = false
                        }
                    }) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun FavoriteItem(city: FavoriteCity, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = city.title, style = MaterialTheme.typography.titleLarge)
                if (city.note.isNotEmpty()) {
                    Text(text = city.note, style = MaterialTheme.typography.bodyMedium)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}
