package com.example.taztdinova_zd2_v1

import com.google.gson.JsonElement
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

data class WaterBody(
    val amount: Int,
    val date: String
)

data class StepsBody(
    val count: Int,
    val date: String
)

data class WeightBody(
    val weight_kg: Double,
    val date: String
)

interface HabitApiService {

    @GET("nutrition/daily")
    fun getDailyNutrition(
        @Header("Authorization") authHeader: String,
        @Query("date") date: String
    ): Call<JsonElement>

    @POST("water")
    fun logWater(
        @Header("Authorization") authHeader: String,
        @Body body: WaterBody
    ): Call<JsonElement>

    @POST("steps")
    fun logSteps(
        @Header("Authorization") authHeader: String,
        @Body body: StepsBody
    ): Call<JsonElement>

    @POST("weight")
    fun logWeight(
        @Header("Authorization") authHeader: String,
        @Body body: WeightBody
    ): Call<JsonElement>

    companion object {
        const val API_TOKEN = "Bearer hab_72dcda8a2c0d4cf1b8d8104d067bbc3e"
        private const val BASE_URL = "https://habitapp.ai/api/v1/"

        fun create(): HabitApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(HabitApiService::class.java)
        }
    }
}
