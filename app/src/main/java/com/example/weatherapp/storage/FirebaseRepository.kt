package com.example.weatherapp.storage

import com.example.weatherapp.model.FavoriteCity
import com.example.weatherapp.model.FavoriteCityData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class FirebaseRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val databaseUrl = "https://weatherapp-c4a9e-default-rtdb.europe-west1.firebasedatabase.app/"
    
    private val database: FirebaseDatabase by lazy {
        val db = FirebaseDatabase.getInstance(databaseUrl)
        try {
            db.setPersistenceEnabled(true)
        } catch (e: Exception) {}
        db
    }

    val userId: String?
        get() = auth.currentUser?.uid

    private fun authStateFlow(): Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.uid)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    fun signInAnonymously(onComplete: (Boolean) -> Unit) {
        if (auth.currentUser != null) {
            onComplete(true)
            return
        }
        auth.signInAnonymously()
            .addOnCompleteListener { task ->
                onComplete(task.isSuccessful)
            }
    }

    fun saveFavorite(city: FavoriteCity) {
        val uid = userId ?: return
        val cityData = FavoriteCityData(city.title, city.note)
        database.getReference("users").child(uid).child("favorites").child(city.id).setValue(cityData)
    }

    fun deleteFavorite(cityId: String) {
        val uid = userId ?: return
        database.getReference("users").child(uid).child("favorites").child(cityId).removeValue()
    }

    fun observeFavorites(): Flow<List<FavoriteCity>> {
        return authStateFlow().flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else createFavoritesFlow(uid)
        }
    }

    private fun createFavoritesFlow(uid: String): Flow<List<FavoriteCity>> = callbackFlow {
        val favoritesRef = database.getReference("users").child(uid).child("favorites")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val favorites = mutableListOf<FavoriteCity>()
                snapshot.children.forEach { child ->
                    val data = child.getValue(FavoriteCityData::class.java)
                    if (data != null) {
                        favorites.add(FavoriteCity(child.key!!, data.title, data.note))
                    }
                }
                trySend(favorites)
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        favoritesRef.addValueEventListener(listener)
        awaitClose { favoritesRef.removeEventListener(listener) }
    }
}
