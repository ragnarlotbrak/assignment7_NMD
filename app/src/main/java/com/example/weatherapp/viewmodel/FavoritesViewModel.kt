package com.example.weatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.model.FavoriteCity
import com.example.weatherapp.storage.FirebaseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class FavoritesViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    val favorites: StateFlow<List<FavoriteCity>> = repository.observeFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addFavorite(title: String, note: String) {
        val id = System.currentTimeMillis().toString()
        repository.saveFavorite(FavoriteCity(id, title, note))
    }

    fun updateNote(id: String, title: String, newNote: String) {
        repository.saveFavorite(FavoriteCity(id, title, newNote))
    }

    fun removeFavorite(id: String) {
        repository.deleteFavorite(id)
    }

    fun signIn() {
        repository.signInAnonymously { success ->
        }
    }
}
