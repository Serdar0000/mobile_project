package com.example.recipeapp.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.recipeapp.R
import com.example.recipeapp.ui.auth.AuthViewModel
import com.example.recipeapp.ui.settings.SettingsViewModel

@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.weight(1f)
        )
        actions()
        HeaderThemeButton()
        SignOutIconButton()
    }
}

@Composable
fun HeaderBackButton(onBack: () -> Unit, modifier: Modifier = Modifier) {
    HeaderIconButton(
        iconRes = R.drawable.ic_arrow_back,
        contentDescription = stringResource(R.string.back_button),
        onClick = onBack,
        modifier = modifier
    )
}

@Composable
fun HeaderThemeButton(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel()
) {
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    HeaderIconButton(
        iconRes = if (isDarkTheme) R.drawable.ic_sun else R.drawable.ic_moon,
        contentDescription = stringResource(
            if (isDarkTheme) R.string.switch_to_light_theme else R.string.switch_to_dark_theme
        ),
        onClick = viewModel::toggleTheme,
        modifier = modifier
    )
}

@Composable
private fun SignOutIconButton(viewModel: AuthViewModel = viewModel()) {
    HeaderIconButton(
        iconRes = R.drawable.ic_logout,
        contentDescription = stringResource(R.string.auth_sign_out),
        onClick = viewModel::signOut
    )
}

@Composable
private fun HeaderIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.headerCircle()
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun Modifier.headerCircle(): Modifier = this
    .size(44.dp)
    .background(MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape)
    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
