package com.example.recipeexplorer.data.remote

import kotlinx.serialization.Serializable

// What TheMealDB sends back
// "meals" is null when nothing matches, so it must be nullable.
@Serializable
data class MealsResponse(
    val meals: List<Meal>? = null
)

// One recipe from TheMealDB (the REMOTE entity).
// Property names must match the JSON keys exactly.
@Serializable
data class Meal(
    val idMeal: String,
    val strMeal: String,
    val strCategory: String? = null,
    val strArea: String? = null,
    val strInstructions: String? = null,
    val strMealThumb: String? = null
)