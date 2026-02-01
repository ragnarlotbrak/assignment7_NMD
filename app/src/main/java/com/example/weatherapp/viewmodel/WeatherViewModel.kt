package com.example.weatherapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.weatherapp.model.Weather

class WeatherViewModel : ViewModel() {

    private val _weather = MutableLiveData<Weather>()
    val weather: LiveData<Weather> get() = _weather

    fun setWeatherData(weather: Weather) {
        _weather.value = weather
    }
}