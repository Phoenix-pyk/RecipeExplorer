package com.example.recipeexplorer

import android.app.Application
import com.example.recipeexplorer.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

// Runs once when the app process starts, before any screen.
class RecipeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@RecipeApp)
            modules(appModule)
        }
    }
}