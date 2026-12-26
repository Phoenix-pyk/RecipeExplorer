package com.example.recipeexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.recipeexplorer.ui.navigation.RecipeExplorerApp
import com.example.recipeexplorer.ui.theme.RecipeExplorerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecipeExplorerTheme {
                RecipeExplorerApp()      // the Scaffold, top bar and NavHost live here now
            }
        }
    }
}