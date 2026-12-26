package com.example.recipeexplorer.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recipeexplorer.MealLog
import com.example.recipeexplorer.data.local.MealStatus
import com.example.recipeexplorer.viewmodel.MealLogViewModel

@Composable
fun MealLogsScreen(
    viewModel: MealLogViewModel,
    onLogClick: (Long) -> Unit,              // open edit_meal/{logId}
    modifier: Modifier = Modifier
) {
    val logs by viewModel.logs.collectAsState()

    // derivedStateOf: recompute ONLY when logs changes, not on every recomposition.
    val plannedCount by remember { derivedStateOf { logs.count { it.status == MealStatus.PLANNED.name } } }
    val cookedCount by remember { derivedStateOf { logs.size - plannedCount } }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("$plannedCount planned · $cookedCount cooked", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))

        if (logs.isEmpty()) {
            Text("Nothing saved yet. Open a recipe and tap Save for later.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(logs, key = { it.id }) { log ->
                    MealLogCard(log = log, onClick = { onLogClick(log.id) }, onDelete = { viewModel.delete(log.id) })
                }
            }
        }
    }
}

@Composable
fun MealLogCard(log: MealLog, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(log.mealName, style = MaterialTheme.typography.titleMedium)
                val statusText = if (log.status == MealStatus.COOKED.name) {
                    "Cooked" + (log.rating?.let { " · " + "★".repeat(it.toInt()) } ?: "")
                } else {
                    "Planned"
                }
                Text(statusText, style = MaterialTheme.typography.bodyMedium)
            }
            TextButton(onClick = onDelete) { Text("Delete") }
        }
    }
}