package com.example.weatherapp.storage

import android.content.SharedPreferences
import com.example.weatherapp.model.Weather
import com.google.gson.Gson

class CacheManager(private val sharedPreferences: SharedPreferences) {

    fun saveWeatherData(weather: Weather) {
        val editor = sharedPreferences.edit()
        editor.putString("weather_data", Gson().toJson(weather))
        editor.apply()
    }

    fun getWeatherData(): Weather? {
        val weatherJson = sharedPreferences.getString("weather_data", null)
        return if (weatherJson != null) {
            Gson().fromJson(weatherJson, Weather::class.java)
        } else {
            null
        }
    }
}