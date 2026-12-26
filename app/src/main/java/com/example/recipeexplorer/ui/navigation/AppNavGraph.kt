package com.example.recipeexplorer.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.recipeexplorer.ui.screens.EditMealScreen
import com.example.recipeexplorer.ui.screens.LogMealScreen
import com.example.recipeexplorer.ui.screens.MealLogsScreen
import com.example.recipeexplorer.ui.screens.RecipeDetailScreen
import com.example.recipeexplorer.ui.screens.RecipesScreen
import com.example.recipeexplorer.viewmodel.MealLogViewModel
import org.koin.androidx.compose.koinViewModel

// Every screen's address in one place
object Routes {
    const val RECIPES = "recipes" //feed
    const val RECIPE_DETAIL = "recipe/{recipeId}" //details
    const val MEAL_LOGS = "meal_logs" //logs
    const val LOG_MEAL = "log_meal/{recipeId}/{recipeName}" //log meal
    const val EDIT_MEAL = "edit_meal/{logId}" //record management

    fun recipeDetail(id: String) = "recipe/$id"
    fun logMeal(id: String, name: String) = "log_meal/$id/${Uri.encode(name)}"   // encode spaces etc.
    fun editMeal(logId: Long) = "edit_meal/$logId"
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    mealLogViewModel: MealLogViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.RECIPES,
        modifier = modifier
    ) {
        composable(Routes.RECIPES) {
            val logs by mealLogViewModel.logs.collectAsState()      // same live list as the saved-meals screen
            RecipesScreen(
                recentLogs = logs.take(3),
                viewModel = koinViewModel(),
                onRecipeClick = { meal -> navController.navigate(Routes.recipeDetail(meal.idMeal)) },
                onOpenById = { id -> navController.navigate(Routes.recipeDetail(id)) }
            )
        }

        composable(Routes.RECIPE_DETAIL) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId") ?: ""
            RecipeDetailScreen(
                recipeId = recipeId,
                viewModel = koinViewModel(),
                onSaveForLater = { meal -> mealLogViewModel.saveForLater(meal.idMeal, meal.strMeal) },
                onCookedIt = { meal -> navController.navigate(Routes.logMeal(meal.idMeal, meal.strMeal)) }
            )
        }

        composable(Routes.MEAL_LOGS) {
            MealLogsScreen(
                viewModel = mealLogViewModel,
                onLogClick = { logId -> navController.navigate(Routes.editMeal(logId)) }
            )
        }

        composable(Routes.LOG_MEAL) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId") ?: ""
            val recipeName = backStackEntry.arguments?.getString("recipeName") ?: "this meal"
            LogMealScreen(
                mealName = recipeName,
                onSave = { rating, notes ->
                    mealLogViewModel.logCooked(recipeId, recipeName, rating, notes)
                    // popUpTo: clear the detail + form screens off the back stack,
                    // so Back from "My saved meals" goes to the recipe list, not the used form.
                    navController.navigate(Routes.MEAL_LOGS) {
                        popUpTo(Routes.RECIPES)
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.EDIT_MEAL) { backStackEntry ->
            val logId = backStackEntry.arguments?.getString("logId")?.toLongOrNull() ?: -1L
            EditMealScreen(
                logId = logId,
                viewModel = mealLogViewModel,
                onDone = { navController.popBackStack() }   // back to the list
            )
        }
    }
}