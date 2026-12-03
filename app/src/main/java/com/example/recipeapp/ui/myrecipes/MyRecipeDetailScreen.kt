package com.example.recipeapp.ui.myrecipes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.recipeapp.R
import com.example.recipeapp.data.local.MyRecipeEntity
import com.example.recipeapp.ui.UiState
import com.example.recipeapp.ui.components.HeaderBackButton
import com.example.recipeapp.ui.components.HeaderThemeButton
import java.io.File

@Composable
fun MyRecipeDetailScreen(
    onBack: () -> Unit,
    viewModel: MyRecipeDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        val title = (uiState as? UiState.Success)?.data?.title.orEmpty()
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_recipe)) },
            text = { Text(stringResource(R.string.delete_recipe_question, title)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.delete(onDeleted = onBack)
                }) {
                    Text(stringResource(R.string.delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.delete_cancel))
                }
            }
        )
    }

    Scaffold(contentWindowInsets = WindowInsets(0)) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (val state = uiState) {
                is UiState.Success -> MyRecipeDetailContent(
                    recipe = state.data,
                    onDeleteClick = { showDeleteDialog = true }
                )
                is UiState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                else -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = stringResource(R.string.my_recipe_not_found))
                }
            }
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                HeaderBackButton(onBack = onBack, modifier = Modifier.shadow(6.dp, CircleShape))
                HeaderThemeButton(modifier = Modifier.shadow(6.dp, CircleShape))
            }
        }
    }
}

@Composable
private fun MyRecipeDetailContent(recipe: MyRecipeEntity, onDeleteClick: () -> Unit) {
    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        RecipePhoto(recipe)
        Column(
            modifier = Modifier
                .offset(y = (-28).dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding()
                .padding(start = 24.dp, top = 28.dp, end = 24.dp, bottom = 16.dp)
        ) {
            Text(text = recipe.title, style = MaterialTheme.typography.headlineSmall)
            if (recipe.category.isNotBlank()) {
                Text(
                    text = recipe.category,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            RecipeSection(
                title = stringResource(R.string.my_recipe_ingredients),
                lines = recipe.ingredients.lines()
            )
            RecipeSection(
                title = stringResource(R.string.my_recipe_steps),
                lines = recipe.instructions.lines()
            )
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedButton(
                onClick = onDeleteClick,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.delete_recipe))
            }
        }
    }
}

@Composable
private fun RecipePhoto(recipe: MyRecipeEntity) {
    val photoModifier = Modifier
        .fillMaxWidth()
        .height(320.dp)
    if (recipe.photoPath == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = photoModifier.background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_image_placeholder),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(64.dp)
            )
        }
    } else {
        AsyncImage(
            model = File(recipe.photoPath),
            contentDescription = recipe.title,
            contentScale = ContentScale.Crop,
            modifier = photoModifier
        )
    }
}

@Composable
private fun RecipeSection(title: String, lines: List<String>) {
    val items = lines.map { it.trim() }.filter { it.isNotEmpty() }
    if (items.isEmpty()) return
    Spacer(modifier = Modifier.height(16.dp))
    Text(text = title, style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(4.dp))
    items.forEach { line ->
        Text(
            text = stringResource(R.string.my_recipe_list_item, line),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
