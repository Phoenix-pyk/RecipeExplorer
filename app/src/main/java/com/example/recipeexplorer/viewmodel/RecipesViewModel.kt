package com.example.recipeexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipeexplorer.data.remote.Meal
import com.example.recipeexplorer.data.remote.RecipeRemoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// The three shapes the recipes screen can be in.
sealed interface RecipesUiState {
    data object Loading : RecipesUiState
    data class Success(val meals: List<Meal>) : RecipesUiState   // may be an empty list
    data class Error(val message: String) : RecipesUiState
}

class RecipesViewModel(
    private val repository: RecipeRemoteRepository
) : ViewModel() {

    // private Mutable inside, read-only outside (like "private set")
    private val _uiState = MutableStateFlow<RecipesUiState>(RecipesUiState.Loading)
    val uiState: StateFlow<RecipesUiState> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("chicken")
    val query: StateFlow<String> = _query.asStateFlow()

    init {
        search()   // load something as soon as the screen opens
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun search() {
        val q = _query.value.trim()
        if (q.isEmpty()) {
            _uiState.value = RecipesUiState.Error("Type a dish name to search, like \"pasta\".")
            return
        }
        _uiState.value = RecipesUiState.Loading
        viewModelScope.launch {
            repository.searchRecipes(q)
                .onSuccess { meals -> _uiState.value = RecipesUiState.Success(meals) }
                .onFailure {
                    _uiState.value = RecipesUiState.Error(
                        "Couldn't load recipes. Check your internet connection and try again."
                    )
                }
        }
    }
}