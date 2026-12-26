package com.example.recipeexplorer.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.recipeexplorer.RecipeDatabase
import com.example.recipeexplorer.data.local.MealLogRepository
import com.example.recipeexplorer.data.remote.RecipeRemoteRepository
import com.example.recipeexplorer.viewmodel.MealLogViewModel
import com.example.recipeexplorer.viewmodel.RecipeDetailViewModel
import com.example.recipeexplorer.viewmodel.RecipesViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

// Everything that talks to the internet
val networkModule = module {
    single {
        HttpClient(CIO) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true; isLenient = true })
            }
        }
    }
    single { RecipeRemoteRepository(client = get()) }
}

// Everything that talks to the phone's database
val databaseModule = module {
    //the SQLDelight driver, RecipeDatabase and MealLogRepository
    single<SqlDriver>{
        AndroidSqliteDriver(
        schema  = RecipeDatabase.Schema,
        context = androidContext(),
        name    = "recipes.db"
        )
    }
    single { RecipeDatabase(driver = get()) }
    single { MealLogRepository(database = get()) }
}

// The ViewModels
val viewModelModule = module {
    viewModel { RecipesViewModel(repository = get()) }
    viewModel { MealLogViewModel(repository = get()) }
    viewModel { RecipeDetailViewModel(repository = get()) }
}

val appModule = module {
    includes(networkModule, databaseModule, viewModelModule)
}