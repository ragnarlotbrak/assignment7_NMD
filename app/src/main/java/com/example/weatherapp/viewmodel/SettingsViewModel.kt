package com.example.weatherapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SettingsViewModel : ViewModel() {

    private val _isCelsius = MutableLiveData<Boolean>()
    val isCelsius: LiveData<Boolean> get() = _isCelsius

    fun setCelsius(isCelsius: Boolean) {
        _isCelsius.value = isCelsius
    }
}