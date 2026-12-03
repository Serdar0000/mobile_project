# Recipe App

An Android recipe book built with Jetpack Compose. Recipes come from the free [TheMealDB](https://www.themealdb.com/) API. You can search them, open a recipe with ingredients and steps, save favorites with your own note and rating, and add your own recipes with a photo from the camera. Users sign in with an email account through Firebase Authentication.

The project was made by a team of three students for the Mobile Development course (Weeks 12–14, Assignments 6–11).

## Features

- **Sign in:** email and password login and registration with Firebase Authentication. The session stays after restart, and you can sign out from the header.
- **Home:** recipes loaded from TheMealDB with photos, category and cuisine. A heart badge marks recipes that are already in favorites.
- **Search:** search by name through the API with a 400 ms debounce. A clear button resets the search.
- **Screen states:** loading spinner, error with a Retry button (for example, without internet), and an empty state when nothing is found.
- **Recipe detail:** large photo, category, ingredients and steps, loaded by id from the API.
- **Favorites:** add a recipe from the detail screen, then edit a note and a 1–5 star rating or remove it. Stored in a Room database.
- **Sorting:** sort favorites by name or by date added.
- **My recipes:** create your own recipe, take a photo of the dish with CameraX, and delete it later. Recipes are stored in Room and photos in the app folder.
- **Dark theme:** switch between light and dark theme from the header. The choice and the sort order are saved in DataStore.
- **Navigation:** floating bottom bar with Home, Favorites and My recipes. The bar hides on the detail, form and camera screens.

## Screenshots

| Sign in | Home | Recipe detail | Favorites |
|---|---|---|---|
| <img src="docs/screenshots/login.png" width="200" alt="Sign in screen"> | <img src="docs/screenshots/home.png" width="200" alt="Home screen with recipes from the API"> | <img src="docs/screenshots/detail.png" width="200" alt="Recipe detail with ingredients and steps"> | <img src="docs/screenshots/favorites.png" width="200" alt="Favorites with notes and star ratings"> |

| My recipes | New recipe | Camera | Dark theme |
|---|---|---|---|
| <img src="docs/screenshots/my_recipes.png" width="200" alt="My recipes grid with photos"> | <img src="docs/screenshots/new_recipe.png" width="200" alt="New recipe form with photo area"> | <img src="docs/screenshots/camera.png" width="200" alt="CameraX preview with capture button"> | <img src="docs/screenshots/home_dark.png" width="200" alt="Home screen in dark theme"> |

## How to run

1. Open the project in Android Studio.
2. Wait for the Gradle sync to finish.
3. Run the `app` configuration on an emulator or a phone with Android 7.0 (API 24) or newer.
4. Create an account on the sign-in screen, or sign in with an existing one.

The app needs internet for recipes and sign in. Favorites, your own recipes and settings work offline.

Or build the APK from the command line:

```
./gradlew assembleDebug
```

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM: ViewModel + StateFlow, Repository pattern |
| Async | Kotlin Coroutines, Flow |
| Navigation | Navigation Compose |
| Network | Retrofit, Gson converter, OkHttp logging |
| Images | Coil 3 |
| Local database | Room (favorites and own recipes, migration to version 2) |
| Settings | DataStore Preferences (theme and sort order) |
| Camera | CameraX (Preview, ImageCapture) |
| Authentication | Firebase Authentication (email and password) |

## Architecture

Every screen follows the same MVVM flow:

```
Data source  →  Repository  →  ViewModel  →  StateFlow  →  Compose screen
(API, Room, DataStore, Firebase)                ↑                 │
                                                └──── user actions ┘
```

- **Repository** hides where the data comes from: `RecipeRemoteRepository` (TheMealDB), `FavoriteRepository` and `MyRecipeRepository` (Room), `SettingsRepository` (DataStore).
- **ViewModel** keeps the screen state in a private `MutableStateFlow` and exposes a read-only `StateFlow`. Network screens use `UiState`: `Loading`, `Success`, `Error`, `Empty`.
- **Compose screens** collect the state with `collectAsStateWithLifecycle()` and send user actions back to the ViewModel.

## Project structure

```
app/src/main/java/com/example/recipeapp/
├── MainActivity.kt          theme from DataStore
├── RecipeApp.kt             NavHost, sign-in check, floating bottom bar
├── data/
│   ├── remote/              Retrofit API, DTOs, mapper, RecipeRemoteRepository
│   ├── local/               Room: AppDatabase, entities, DAOs
│   ├── FavoriteRepository.kt
│   ├── MyRecipeRepository.kt
│   ├── SettingsRepository.kt
│   └── Recipe.kt
└── ui/
    ├── UiState.kt           Loading / Success / Error / Empty
    ├── auth/                LoginScreen, AuthViewModel, sign out
    ├── home/                HomeScreen, HomeViewModel (search with debounce)
    ├── detail/              RecipeDetailScreen, DetailViewModel
    ├── favorites/           FavoritesScreen, FavoriteCard, NoteDialog
    ├── myrecipes/           list, form, CameraX screen, ViewModels
    ├── settings/            theme toggle, sort menu
    ├── components/          RecipeCard, ScreenHeader, RecipeTopAppBar
    └── theme/               colors, typography, shapes
```

## Team

| Member | Week 12: Compose and MVVM | Week 13: API, Room, DataStore | Week 14: advanced features and final |
|---|---|---|---|
| **abdyken** | Project setup, navigation with NavHost, sample data repository, Favorites screen, top app bar | Retrofit API and data classes, `RecipeRemoteRepository`, DataStore settings, dark theme, sort menu | CameraX dependencies and camera permission, Firebase Authentication: login, registration, sign out |
| **Serdar0000** | Home screen, search, `RecipeCard`, `HomeViewModel` | `UiState`, Home with API search, debounce and Retry, Coil images | Bottom navigation, My recipes with CameraX photos, app redesign, README |
| **Yerassyl-Alimkulov** | Detail screen, favorite button, `DetailViewModel` | Room database, favorites CRUD with note and rating, Detail from the API | My recipes table and migration to version 2, `MyRecipeRepository`, Favorites as a tab |

Every member worked in their own branch and merged through pull requests with a review from a teammate.
