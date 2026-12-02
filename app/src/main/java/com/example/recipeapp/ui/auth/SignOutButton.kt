package com.example.recipeapp.ui.auth

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.recipeapp.R

@Composable
fun SignOutButton(
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel()
) {
    IconButton(onClick = viewModel::signOut, modifier = modifier) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
            contentDescription = stringResource(R.string.auth_sign_out)
        )
    }
}
