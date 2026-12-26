package com.example.recipeexplorer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate

// Route: log_meal/{recipeId}/{recipeName}: the "create a record" screen
@Composable
fun LogMealScreen(
    mealName: String,
    onSave: (rating: Long, notes: String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Text the user is typing. UI-only state:  kept across rotation
    var ratingText by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("I cooked $mealName", style = MaterialTheme.typography.headlineSmall)
        Text("Date: ${LocalDate.now()}", style = MaterialTheme.typography.bodyMedium)

        MealForm(
            ratingText = ratingText,
            onRatingChange = { ratingText = it },
            notes = notes,
            onNotesChange = { notes = it },
            saveLabel = "Save to my meals",
            onSave = { rating -> onSave(rating, notes.trim()) }
        )
    }
}