package com.example.recipeexplorer.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.recipeexplorer.MealLog
import com.example.recipeexplorer.data.remote.Meal
import com.example.recipeexplorer.viewmodel.RecipesUiState
import com.example.recipeexplorer.viewmodel.RecipesViewModel

@Composable
fun RecipesScreen(
    viewModel: RecipesViewModel,
    onRecipeClick: (Meal) -> Unit,            // opens recipe/{recipeId}
    onOpenById: (String) -> Unit,             // open a recipe by typing its ID
    recentLogs: List<MealLog> = emptyList(),  // the most recently logged meals
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()   // state DOWN
    val query by viewModel.query.collectAsState()

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        // --- Search bar ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.onQueryChange(it) },   // events UP
                label = { Text("Search recipes") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { viewModel.search() }) { Text("Go") }
        }
        // digits? Offer to open that recipe ID directly.
        if (query.isNotBlank() && query.trim().all { it.isDigit() }) {
            TextButton(onClick = { onOpenById(query.trim()) }) { Text("Open recipe #${query.trim()}") }
        }
        // the 3 newest saved meals, read live from the database
        if (recentLogs.isNotEmpty()) {
            Text("Recently saved", style = MaterialTheme.typography.titleSmall)
            recentLogs.forEach { log ->
                Text("• ${log.mealName} (${log.status.lowercase()})", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(12.dp))

        // --- One branch per UI state ---
        when (val s = state) {
            is RecipesUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is RecipesUiState.Error -> {
                Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(s.message)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { viewModel.search() }) { Text("Retry") }
                }
            }
            is RecipesUiState.Success -> {
                if (s.meals.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No recipes found for \"$query\". Try another word.")
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(s.meals, key = { it.idMeal }) { meal ->
                            RecipeCard(meal = meal, onClick = { onRecipeClick(meal) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecipeCard(meal: Meal, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp)) {
            Text(meal.strMeal, style = MaterialTheme.typography.titleMedium)
            val details = listOfNotNull(meal.strCategory, meal.strArea).joinToString(" · ")
            if (details.isNotEmpty()) {
                Text(details, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}