package com.example.recipeexplorer.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType

// The rating + notes form, shared by LogMealScreen and EditMealScreen.
// State Hoisting, the screens own the state.
@Composable
fun MealForm(
    ratingText: String,
    onRatingChange: (String) -> Unit,
    notes: String,
    onNotesChange: (String) -> Unit,
    saveLabel: String,
    onSave: (rating: Long) -> Unit
) {
    //Validation: the "bad form input" edge case
    val rating = ratingText.trim().toLongOrNull()
    val ratingError: String? = when {
        ratingText.isBlank() -> "Enter a rating from 1 to 5"
        rating == null || rating !in 1L..5L -> "Rating must be a whole number from 1 to 5"
        else -> null
    }
    val notesError: String? =
        if (notes.length > 200) "Notes can be at most 200 characters" else null

    OutlinedTextField(
        value = ratingText,
        onValueChange = onRatingChange,
        label = { Text("Rating (1-5)") },
        singleLine = true,
        isError = ratingText.isNotEmpty() && ratingError != null,   // don't shout before they type
        supportingText = { ratingError?.let { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = notes,
        onValueChange = onNotesChange,
        label = { Text("Notes (optional)") },
        isError = notesError != null,
        supportingText = { Text(notesError ?: "${notes.length}/200") },
        minLines = 3,
        modifier = Modifier.fillMaxWidth()
    )

    Button(
        onClick = { if (rating != null) onSave(rating) },
        enabled = ratingError == null && notesError == null,      // can't save bad input
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(saveLabel)
    }
}