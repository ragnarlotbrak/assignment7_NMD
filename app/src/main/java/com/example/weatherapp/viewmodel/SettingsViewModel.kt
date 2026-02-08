package com.example.weatherapp.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SettingsViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()

    private val _isCelsius = MutableLiveData<Boolean>(true)
    val isCelsius: LiveData<Boolean> get() = _isCelsius

    init {
        signInAnonymously()
    }

    private fun signInAnonymously() {
        auth.signInAnonymously()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    Log.d("Firebase", "Signed in as $userId")
                } else {
                    Log.e("Firebase", "Authentication failed", task.exception)
                }
            }
    }

    fun setCelsius(isCelsius: Boolean) {
        _isCelsius.value = isCelsius
        savePreferenceToFirebase(isCelsius)
    }

    private fun savePreferenceToFirebase(isCelsius: Boolean) {
        val userId = auth.currentUser?.uid ?: return
        database.reference.child("users").child(userId).child("settings")
            .child("isCelsius").setValue(isCelsius)
            .addOnFailureListener {
                Log.e("Firebase", "Failed to save settings", it)
            }
    }
}