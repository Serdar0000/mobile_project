# Recipe App

An Android recipe book built with Jetpack Compose. Recipes come from the free [TheMealDB](https://www.themealdb.com/) API. You can search them, open a recipe with ingredients and steps, save favorites with your own note and rating, and add your own recipes with a photo from the camera. Users sign in with an email account through Firebase Authentication.

The project was made by a team of three students for the Mobile Development course (Weeks 12–14, Assignments 6–11).

## Features

- **Sign in:** email and password login and registration with Firebase Authentication. The session stays after restart, and you can sign out from the header.
- **Home:** recipes loaded from TheMealDB with photos, category and cuisine. A heart badge marks recipes that are already in favorites.
- **Search:** search by name through the API with a 400 ms debounce. A clear button resets the search.
- **Screen states:** loading spinner, error with a Retry button (for example, without internet), and an empty state when nothing is found.
- **Recipe detail:** large photo, category, ingredients and numbered steps, loaded by id from the API.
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
