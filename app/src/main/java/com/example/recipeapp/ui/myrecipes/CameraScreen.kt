package com.example.recipeapp.ui.myrecipes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.recipeapp.R
import com.example.recipeapp.ui.components.RecipeTopAppBar

@Composable
fun CameraScreen(
    onBack: () -> Unit,
    onPhotoTaken: (String) -> Unit
) {
    Scaffold(
        topBar = {
            RecipeTopAppBar(
                title = stringResource(R.string.take_photo),
                canNavigateBack = true,
                onBack = onBack,
                showThemeToggle = false
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.take_photo))
        }
    }
}
