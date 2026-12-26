package com.example.recipeexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipeexplorer.data.remote.Meal
import com.example.recipeexplorer.data.remote.RecipeRemoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Four shapes the detail screen can be in.
sealed interface RecipeDetailUiState {
    data object Loading : RecipeDetailUiState
    data class Success(val meal: Meal) : RecipeDetailUiState
    data class NotFound(val id: String) : RecipeDetailUiState      // bad ID edge case
    data class Error(val message: String) : RecipeDetailUiState    // network edge case
}

class RecipeDetailViewModel(
    private val repository: RecipeRemoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<RecipeDetailUiState>(RecipeDetailUiState.Loading)
    val uiState: StateFlow<RecipeDetailUiState> = _uiState.asStateFlow()

    fun load(id: String) {
        _uiState.value = RecipeDetailUiState.Loading
        viewModelScope.launch {
            repository.getRecipeById(id)
                .onSuccess { meal ->
                    _uiState.value =
                        if (meal == null) RecipeDetailUiState.NotFound(id)   // TheMealDB said {"meals": null}
                        else RecipeDetailUiState.Success(meal)
                }
                .onFailure {
                    _uiState.value = RecipeDetailUiState.Error(
                        "Couldn't load this recipe. Check your internet connection."
                    )
                }
        }
    }
}