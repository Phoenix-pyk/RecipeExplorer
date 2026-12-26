package com.example.recipeexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipeexplorer.MealLog
import com.example.recipeexplorer.data.local.MealLogRepository
import com.example.recipeexplorer.data.local.MealStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class MealLogViewModel(
    private val repository: MealLogRepository
) : ViewModel() {

    // stateIn turns the repository's live Flow into a StateFlow the screen can collect.
    // The DATABASE is the single source of truth; this just mirrors it.
    val logs: StateFlow<List<MealLog>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val count: StateFlow<Long> = repository.count
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    fun saveForLater(mealId: String, mealName: String) {
        viewModelScope.launch { repository.saveForLater(mealId, mealName) }
    }

    // One time read for the edit screen. null = bad ID (no such row).
    suspend fun getLog(id: Long): MealLog? = repository.getById(id)

    fun logCooked(mealId: String, mealName: String, rating: Long, notes: String) {
        viewModelScope.launch { repository.logCooked(mealId, mealName, rating, notes) }
    }

    // Planned to Cooked (keeps the first cooked date if it was already cooked)
    fun markCooked(log: MealLog, rating: Long, notes: String) {
        viewModelScope.launch {
            repository.updateLog(
                id = log.id,
                status = MealStatus.COOKED,
                cookedOn = log.cookedOn ?: LocalDate.now().toString(),
                rating = rating,
                notes = notes
            )
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch { repository.delete(id) }
    }
}