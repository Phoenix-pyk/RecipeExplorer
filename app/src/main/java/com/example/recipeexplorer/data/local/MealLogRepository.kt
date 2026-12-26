package com.example.recipeexplorer.data.local

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.example.recipeexplorer.MealLog
import com.example.recipeexplorer.RecipeDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate

//Only class that talks to the phone's database
class MealLogRepository(database: RecipeDatabase) {

    private val queries = database.mealLogQueries   // generated from MealLog.sq

    //Flows for the screens
    val allLogs: Flow<List<MealLog>> =
        queries.selectAll().asFlow().mapToList(Dispatchers.IO)

    val count: Flow<Long> =
        queries.countAll().asFlow().mapToOne(Dispatchers.IO)

    //Reads and Writes to Database
    suspend fun getById(id: Long): MealLog? = withContext(Dispatchers.IO) {
        queries.selectById(id).executeAsOneOrNull()     // null = bad id
    }

    suspend fun saveForLater(mealId: String, mealName: String) = withContext(Dispatchers.IO) {
        queries.insertLog(
            mealId = mealId,
            mealName = mealName,
            status = MealStatus.PLANNED.name,
            cookedOn = null,
            rating = null,
            notes = ""
        )
    }

    //log a meal I just cooked (from the "I cooked this" form)
    suspend fun logCooked(mealId: String, mealName: String, rating: Long, notes: String) =
        withContext(Dispatchers.IO) {
            queries.insertLog(
                mealId = mealId,
                mealName = mealName,
                status = MealStatus.COOKED.name,
                cookedOn = LocalDate.now().toString(),   // e.g. "2026-12-16"
                rating = rating,
                notes = notes
            )
        }

    suspend fun updateLog(id: Long, status: MealStatus, cookedOn: String?, rating: Long?, notes: String) =
        withContext(Dispatchers.IO) {
            queries.updateLog(status.name, cookedOn, rating, notes, id)
        }

    suspend fun delete(id: Long) = withContext(Dispatchers.IO) {
        queries.deleteById(id)
    }
}