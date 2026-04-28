package com.sudarshan.foodwasteapp.data.remote

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Body
import retrofit2.http.Headers

// ─── Spoonacular API ─────────────────────────────────────────

interface SpoonacularApi {

    @GET("recipes/findByIngredients")
    suspend fun findByIngredients(
        @Query("apiKey") apiKey: String,
        @Query("ingredients") ingredients: String,
        @Query("number") number: Int = 15,
        @Query("ranking") ranking: Int = 2
    ): JsonArray

    @GET("recipes/{id}/information")
    suspend fun getRecipeInfo(
        @Query("apiKey") apiKey: String,
        @Path("id") id: String
    ): JsonObject
}

// ─── Overpass API ────────────────────────────────────────────

interface OverpassApi {

    @POST("interpreter")
    @Headers("Content-Type: text/plain")
    suspend fun query(@Body query: String): JsonObject
}
