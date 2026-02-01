package com.example.weatherapp.network

import com.example.weatherapp.model.Weather
import com.example.weatherapp.model.Forecast
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface NetworkService {

    @GET("weather")
    fun getWeather(
        @Query("q") city: String,
        @Query("APPID") appId: String
    ): Call<Weather>

    @GET("forecast")
    fun getForecast(
        @Query("q") city: String,
        @Query("APPID") appId: String
    ): Call<Forecast>
}