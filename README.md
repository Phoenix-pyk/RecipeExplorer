# Recipe Explorer

An Android app for finding recipes and keeping track of the meals you plan to cook and have cooked. Recipes come live from [TheMealDB](https://www.themealdb.com/api.php), and your own meal log is stored on the phone.

Built with Kotlin and Jetpack Compose.

## Features

- **Search recipes** by name, or type a recipe number to open it directly.
- **Recipe details** with category, cuisine and full cooking instructions.
- **Save for later**: add a recipe to your list as *planned*.
- **"I cooked this"**: log a meal with a 1–5 rating and notes.
- **My saved meals**: see every planned and cooked meal, with live planned/cooked totals. Tap one to edit it, mark it cooked, or delete it.
- **Recently saved** strip on the home screen.
- A shared top bar on every screen with a back arrow and a live count of saved meals.
- Friendly handling of no internet (with Retry), recipes that don't exist, and invalid form input.

## Screens

| Route | Screen |
|---|---|
| `recipes` | Recipe search (home) |
| `recipe/{recipeId}` | Recipe details |
| `log_meal/{recipeId}/{recipeName}` | Log a cooked meal |
| `meal_logs` | My saved meals |
| `edit_meal/{logId}` | Edit a saved meal |

## Tech stack

| Area | Library |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose (`NavHost`, one `Scaffold` + `TopAppBar`) |
| Architecture | MVVM with `ViewModel` + `StateFlow`, repository pattern |
| Networking | Ktor client (CIO) + kotlinx.serialization |
| Local database | SQLDelight (with coroutines Flow extensions) |
| Dependency injection | Koin |

The local database is the single source of truth for saved meals: screens observe it through a `Flow`, so every change shows up everywhere at once. Recipe data from the API is not cached.

## Project structure

```
app/src/main/java/com/example/recipeexplorer/
├── RecipeApp.kt            Application class, starts Koin
├── MainActivity.kt
├── data/
│   ├── remote/             TheMealDB models + RecipeRemoteRepository (Ktor)
│   └── local/              MealLogRepository (SQLDelight) + MealStatus
├── di/AppModule.kt         Koin modules (network, database, view models)
├── ui/
│   ├── navigation/         Routes, NavGraph, shared Scaffold and top bar
│   ├── screens/            Recipes, detail, log, saved meals, edit, shared form
│   └── theme/
└── viewmodel/              RecipesViewModel, RecipeDetailViewModel, MealLogViewModel

app/src/main/sqldelight/com/example/recipeexplorer/MealLog.sq   Database table and queries
```

## Running it

1. Clone the repo and open the folder in Android Studio.
2. Let Gradle sync (Android Studio creates `local.properties` with your SDK path).
3. Run the `app` configuration on an emulator or device with internet access.

Requires Android 8.0 (API 26) or newer.

## Credits

Recipe data from [TheMealDB](https://www.themealdb.com/).
