package com.example.weatherapp.model

data class FavoriteCity(
    val id: String,
    val title: String,
    val note: String
)
data class FavoriteCityData(
    val title: String = "",
    val note: String = ""
)
