package com.example.recipeexplorer.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.recipeexplorer.viewmodel.MealLogViewModel
import org.koin.androidx.compose.koinViewModel


@Composable
fun RecipeExplorerApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val mealLogViewModel: MealLogViewModel = koinViewModel()
    val count by mealLogViewModel.count.collectAsState()      // live from the database

    Scaffold(
        topBar = {
            AppTopBar(
                title = titleFor(currentRoute),
                canGoBack = currentRoute != Routes.RECIPES, // The back arrow excepts the first screen
                savedCount = count,
                onBack = { navController.navigateUp() },
                onCounterClick = {
                    navController.navigate(Routes.MEAL_LOGS) {
                        launchSingleTop = true       // tapping it twice doesn't stack two copies
                    }
                }
            )
        }
    ) { innerPadding ->
        AppNavGraph(
            navController = navController,
            mealLogViewModel = mealLogViewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

private fun titleFor(route: String?): String = when (route) {
    Routes.RECIPE_DETAIL -> "Recipe"
    Routes.MEAL_LOGS -> "My saved meals"
    Routes.LOG_MEAL -> "Log a cooked meal"
    Routes.EDIT_MEAL -> "Edit saved meal"
    else -> "Recipe Explorer"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppTopBar(
    title: String,
    canGoBack: Boolean,
    savedCount: Long,
    onBack: () -> Unit,
    onCounterClick: () -> Unit
) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            if (canGoBack) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        },
        actions = {
            TextButton(onClick = onCounterClick) { Text("🍳 $savedCount saved") }
        }
    )
}