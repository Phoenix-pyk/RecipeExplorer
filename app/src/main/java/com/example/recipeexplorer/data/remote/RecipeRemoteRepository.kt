package com.example.recipeexplorer.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

// The ONLY class that talks to TheMealDB.
// ViewModels ask it for recipes; they never see URLs or JSON.
class RecipeRemoteRepository(private val client: HttpClient) {

    private val baseUrl = "https://www.themealdb.com/api/json/v1/1"

    // GET .../search.php?s=chicken
    suspend fun searchRecipes(query: String): Result<List<Meal>> {
        // TheMealDB answers an empty search with {"meals":"no data found"},
        // which isn't a list and would crash the JSON parser. So never send one.
        if (query.isBlank()) return Result.success(emptyList())

        return try {
            val response = client.get("$baseUrl/search.php") {
                parameter("s", query.trim())
            }.body<MealsResponse>()
            Result.success(response.meals ?: emptyList())   // null = no matches
        } catch (e: Exception) {
            Result.failure(e)                               // no internet, timeout, bad JSON...
        }
    }

    // GET .../lookup.php?i=52795  (used by the detail screen)
    suspend fun getRecipeById(id: String): Result<Meal?> {
        return try {
            val response = client.get("$baseUrl/lookup.php") {
                parameter("i", id)
            }.body<MealsResponse>()
            Result.success(response.meals?.firstOrNull())   // null = unknown id
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}