package com.example.recipeapp.ui.myrecipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.recipeapp.R
import com.example.recipeapp.data.local.MyRecipeEntity
import com.example.recipeapp.ui.components.RecipeTopAppBar

@Composable
fun MyRecipesScreen(
    onAddClick: () -> Unit,
    viewModel: MyRecipesViewModel = viewModel()
) {
    val recipes by viewModel.recipes.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            RecipeTopAppBar(
                title = stringResource(R.string.my_recipes_title),
                canNavigateBack = false
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.add_recipe_title)
                )
            }
        }
    ) { innerPadding ->
        if (recipes.isEmpty()) {
            EmptyMessage(modifier = Modifier.padding(innerPadding))
        } else {
            MyRecipeList(
                recipes = recipes,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun MyRecipeList(recipes: List<MyRecipeEntity>, modifier: Modifier = Modifier) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        items(recipes, key = { it.id }) { recipe ->
            MyRecipeCard(recipe = recipe)
        }
    }
}

@Composable
private fun EmptyMessage(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.my_recipes_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
