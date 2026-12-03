package com.example.recipeapp.ui.detail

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.recipeapp.R
import com.example.recipeapp.data.Recipe
import com.example.recipeapp.ui.UiState
import com.example.recipeapp.ui.components.HeaderBackButton
import com.example.recipeapp.ui.components.HeaderThemeButton
import com.example.recipeapp.ui.theme.RecipeAppTheme

@Composable
fun RecipeDetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()

    Scaffold(contentWindowInsets = WindowInsets(0)) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            DetailState(
                uiState = uiState,
                isFavorite = isFavorite,
                onRetry = viewModel::retry,
                onFavoriteClick = viewModel::toggleFavorite
            )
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
private fun DetailState(
    uiState: UiState<Recipe>,
    isFavorite: Boolean,
    onRetry: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val contentModifier = Modifier
    when (val state = uiState) {
        is UiState.Loading -> Box(
            modifier = contentModifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        is UiState.Error -> DetailError(
            message = state.message,
            onRetry = onRetry,
            modifier = contentModifier
        )
        is UiState.Empty -> Box(
            modifier = contentModifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = stringResource(R.string.detail_recipe_not_found))
        }
        is UiState.Success -> RecipeDetailContent(
            recipe = state.data,
            isFavorite = isFavorite,
            onFavoriteClick = onFavoriteClick,
            modifier = contentModifier
        )
    }
}

@Composable
private fun DetailError(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.detail_retry))
        }
    }
}

private val stepNumber = Regex("""(?i)(step\s*)?\d+[.):]?""")

private fun String.toSteps(): List<String> =
    lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.matches(stepNumber) }

@Composable
private fun RecipeDetailContent(
    recipe: Recipe,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        AsyncImage(
            model = recipe.imageUrl,
            contentDescription = recipe.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
        )
        Column(
            modifier = Modifier
                .offset(y = (-28).dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding()
                .padding(start = 24.dp, top = 28.dp, end = 24.dp, bottom = 16.dp)
        ) {
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = stringResource(
                    R.string.detail_category_area,
                    recipe.category,
                    recipe.area
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.detail_ingredients),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            recipe.ingredients.forEach { ingredient ->
                Text(
                    text = stringResource(R.string.detail_list_item, ingredient),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.detail_steps),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            recipe.instructions.toSteps().forEach { step ->
                Text(
                    text = stringResource(R.string.detail_list_item, step),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onFavoriteClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (isFavorite) {
                        Icons.Filled.Favorite
                    } else {
                        Icons.Filled.FavoriteBorder
                    },
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                Text(
                    text = if (isFavorite) {
                        stringResource(R.string.detail_remove_from_favorites)
                    } else {
                        stringResource(R.string.detail_add_to_favorites)
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RecipeDetailContentPreview() {
    RecipeAppTheme {
        RecipeDetailContent(
            recipe = Recipe(
                id = "5",
                title = "Plov",
                category = "Dinner",
                area = "Uzbek",
                imageUrl = "",
                ingredients = listOf("500 g rice", "500 g beef or lamb", "3 carrots", "2 onions"),
                instructions = "Fry the meat until brown.\nAdd the onions and carrots.\nAdd the rice and cook for 30 minutes."
            ),
            isFavorite = false,
            onFavoriteClick = {}
        )
    }
}
