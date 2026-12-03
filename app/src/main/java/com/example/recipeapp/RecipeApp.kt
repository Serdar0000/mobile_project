package com.example.recipeapp

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.recipeapp.ui.auth.AuthViewModel
import com.example.recipeapp.ui.auth.LoginScreen
import com.example.recipeapp.ui.detail.RecipeDetailScreen
import com.example.recipeapp.ui.favorites.FavoritesScreen
import com.example.recipeapp.ui.home.HomeScreen
import com.example.recipeapp.ui.myrecipes.AddRecipeScreen
import com.example.recipeapp.ui.myrecipes.CameraScreen
import com.example.recipeapp.ui.myrecipes.MyRecipeDetailScreen
import com.example.recipeapp.ui.myrecipes.MyRecipesScreen

private const val PHOTO_PATH_KEY = "photo_path"

private enum class Tab(
    val route: String,
    @StringRes val label: Int,
    val selectedIcon: @Composable () -> ImageVector,
    val icon: @Composable () -> ImageVector
) {
    Home("home", R.string.tab_home, { Icons.Filled.Home }, { Icons.Outlined.Home }),
    Favorites(
        "favorites",
        R.string.tab_favorites,
        { Icons.Filled.Favorite },
        { Icons.Filled.FavoriteBorder }
    ),
    MyRecipes(
        "my_recipes",
        R.string.tab_my_recipes,
        { ImageVector.vectorResource(R.drawable.ic_menu_book) },
        { ImageVector.vectorResource(R.drawable.ic_book_outline) }
    )
}

@Composable
fun RecipeApp(navController: NavHostController = rememberNavController()) {
    val authViewModel: AuthViewModel = viewModel()
    val user by authViewModel.user.collectAsStateWithLifecycle()
    if (user == null) {
        LoginScreen(viewModel = authViewModel)
        return
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val showBottomBar = Tab.entries.any { it.route == backStackEntry?.destination?.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                RecipeBottomBar(navController)
            }
        },
        contentWindowInsets = WindowInsets(0)
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Tab.Home.route,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(route = Tab.Home.route) {
                HomeScreen(
                    onRecipeClick = { id -> navController.navigate("detail/$id") }
                )
            }
            composable(
                route = "detail/{recipeId}",
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) {
                RecipeDetailScreen(
                    onBack = { navController.navigateUp() }
                )
            }
            composable(route = Tab.Favorites.route) {
                FavoritesScreen(
                    onRecipeClick = { id -> navController.navigate("detail/$id") }
                )
            }
            composable(route = Tab.MyRecipes.route) {
                MyRecipesScreen(
                    onAddClick = { navController.navigate("add_recipe") },
                    onRecipeClick = { id -> navController.navigate("my_recipe/$id") }
                )
            }
            composable(
                route = "my_recipe/{recipeId}",
                arguments = listOf(navArgument("recipeId") { type = NavType.LongType })
            ) {
                MyRecipeDetailScreen(onBack = { navController.navigateUp() })
            }
            composable(route = "add_recipe") { entry ->
                val photoPath by entry.savedStateHandle
                    .getStateFlow<String?>(PHOTO_PATH_KEY, null)
                    .collectAsStateWithLifecycle()
                AddRecipeScreen(
                    photoPath = photoPath,
                    onBack = { navController.navigateUp() },
                    onTakePhoto = { navController.navigate("camera") },
                    onSaved = { navController.navigateUp() }
                )
            }
            composable(route = "camera") {
                CameraScreen(
                    onBack = { navController.navigateUp() },
                    onPhotoTaken = { path ->
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set(PHOTO_PATH_KEY, path)
                        navController.navigateUp()
                    }
                )
            }
        }
    }
}

@Composable
private fun RecipeBottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Surface(
        shape = RoundedCornerShape(36.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets(0),
            modifier = Modifier.height(72.dp)
        ) {
            FloatingBarItems(navController, currentDestination)
        }
    }
}

@Composable
private fun RowScope.FloatingBarItems(
    navController: NavHostController,
    currentDestination: NavDestination?
) {
    Tab.entries.forEach { tab ->
        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
        NavigationBarItem(
            selected = selected,
            onClick = {
                navController.navigate(tab.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = {
                Icon(
                    imageVector = if (selected) tab.selectedIcon() else tab.icon(),
                    contentDescription = null
                )
            },
            label = { Text(stringResource(tab.label)) }
        )
    }
}
