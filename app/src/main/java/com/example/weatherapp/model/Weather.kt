package com.example.weatherapp.model

data class Weather(
    val name: String,
    val main: Main
)

data class Main(
    val temp: Double
)