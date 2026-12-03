package com.example.recipeapp.ui.myrecipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.recipeapp.R
import com.example.recipeapp.data.local.MyRecipeEntity
import com.example.recipeapp.ui.components.ScreenHeader

@Composable
fun MyRecipesScreen(
    onAddClick: () -> Unit,
    onRecipeClick: (Long) -> Unit,
    viewModel: MyRecipesViewModel = viewModel()
) {
    val recipes by viewModel.recipes.collectAsStateWithLifecycle()
    var recipeToDelete by remember { mutableStateOf<MyRecipeEntity?>(null) }

    recipeToDelete?.let { recipe ->
        DeleteDialog(
            title = recipe.title,
            onConfirm = {
                viewModel.delete(recipe)
                recipeToDelete = null
            },
            onDismiss = { recipeToDelete = null }
        )
    }

    Scaffold(
        topBar = {
            ScreenHeader(title = stringResource(R.string.my_recipes_title))
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.add_recipe_title)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        if (recipes.isEmpty()) {
            EmptyMessage(modifier = Modifier.padding(innerPadding))
        } else {
            MyRecipeList(
                recipes = recipes,
                onRecipeClick = onRecipeClick,
                onDelete = { recipeToDelete = it },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun MyRecipeList(
    recipes: List<MyRecipeEntity>,
    onRecipeClick: (Long) -> Unit,
    onDelete: (MyRecipeEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 96.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        items(recipes, key = { it.id }) { recipe ->
            MyRecipeCard(
                recipe = recipe,
                onClick = { onRecipeClick(recipe.id) },
                onDelete = { onDelete(recipe) }
            )
        }
    }
}

@Composable
private fun DeleteDialog(title: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_recipe)) },
        text = { Text(stringResource(R.string.delete_recipe_question, title)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.delete_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.delete_cancel))
            }
        }
    )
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
