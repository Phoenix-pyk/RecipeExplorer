package com.example.recipeexplorer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recipeexplorer.MealLog
import com.example.recipeexplorer.data.local.MealStatus
import com.example.recipeexplorer.viewmodel.MealLogViewModel

// Route: edit_meal/{logId}  — edit, mark cooked, or delete one saved meal
@Composable
fun EditMealScreen(
    logId: Long,
    viewModel: MealLogViewModel,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var loaded by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf<MealLog?>(null) }
    var ratingText by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }

    // Read the row once for this id
    LaunchedEffect(logId) {
        val found = viewModel.getLog(logId)
        log = found
        if (found != null && ratingText.isEmpty() && notes.isEmpty()) {
            ratingText = found.rating?.toString() ?: ""
            notes = found.notes
        }
        loaded = true
    }

    val current = log
    when {
        !loaded -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        current == null -> Box(modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            Text("No saved meal with ID $logId. It may have been deleted.")   // bad ID edge case
        }

        else -> Column(
            modifier = modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isCooked = current.status == MealStatus.COOKED.name
            Text(current.mealName, style = MaterialTheme.typography.headlineSmall)
            Text(
                if (isCooked) "Cooked on ${current.cookedOn}" else "Planned. Saving will mark it Cooked today.",
                style = MaterialTheme.typography.bodyMedium
            )

            MealForm(
                ratingText = ratingText,
                onRatingChange = { ratingText = it },
                notes = notes,
                onNotesChange = { notes = it },
                saveLabel = if (isCooked) "Save changes" else "Mark as cooked",
                onSave = { rating ->
                    viewModel.markCooked(current, rating, notes.trim())
                    onDone()
                }
            )

            OutlinedButton(
                onClick = { viewModel.delete(current.id); onDone() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete")
            }
        }
    }
}