package com.example.recipeexplorer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recipeexplorer.data.remote.Meal
import com.example.recipeexplorer.viewmodel.RecipeDetailUiState
import com.example.recipeexplorer.viewmodel.RecipeDetailViewModel

@Composable
fun RecipeDetailScreen(
    recipeId: String,                       // comes from the route recipe/{recipeId}
    viewModel: RecipeDetailViewModel,
    onSaveForLater: (Meal) -> Unit,
    onCookedIt: (Meal) -> Unit,             // Open the log meal form
    modifier: Modifier = Modifier
) {
    // Load once for this id (runs again only if the id changes, not on every redraw)
    LaunchedEffect(recipeId) { viewModel.load(recipeId) }

    val state by viewModel.uiState.collectAsState()

    when (val s = state) {
        is RecipeDetailUiState.Loading -> CenteredBox(modifier) { CircularProgressIndicator() }

        is RecipeDetailUiState.NotFound -> CenteredBox(modifier) {
            Text("No recipe found with ID \"${s.id}\".")
        }

        is RecipeDetailUiState.Error -> CenteredBox(modifier) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(s.message)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { viewModel.load(recipeId) }) { Text("Retry") }
            }
        }

        is RecipeDetailUiState.Success -> {
            val meal = s.meal
            var saved by rememberSaveable { mutableStateOf(false) }

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())   // instructions can be long
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(meal.strMeal, style = MaterialTheme.typography.headlineSmall)
                val details = listOfNotNull(meal.strCategory, meal.strArea).joinToString(" · ")
                if (details.isNotEmpty()) Text(details, style = MaterialTheme.typography.bodyMedium)

                Button(
                    onClick = { onSaveForLater(meal); saved = true },
                    enabled = !saved,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (saved) "Saved ✓" else "Save for later")
                }
                OutlinedButton(
                    onClick = { onCookedIt(meal) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("I cooked this")
                }
                Text("Instructions", style = MaterialTheme.typography.titleMedium)
                Text(meal.strInstructions ?: "No instructions available.")
            }
        }
    }
}

@Composable
private fun CenteredBox(modifier: Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) { content() }
}