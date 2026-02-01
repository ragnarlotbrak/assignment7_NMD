package com.example.weatherapp.model

data class Forecast(
    val list: List<ForecastItem>
)

data class ForecastItem(
    val dt_txt: String,
    val main: Main,
    val weather: List<WeatherDescription>
)

data class WeatherDescription(
    val description: String
)