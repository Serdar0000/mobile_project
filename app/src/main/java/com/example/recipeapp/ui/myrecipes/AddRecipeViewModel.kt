package com.example.recipeapp.ui.myrecipes

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AddRecipeUiState(
    val title: String = "",
    val category: String = "",
    val ingredients: String = "",
    val instructions: String = "",
    val photoPath: String? = null,
    val showTitleError: Boolean = false
)

class AddRecipeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AddRecipeUiState())
    val uiState: StateFlow<AddRecipeUiState> = _uiState.asStateFlow()

    fun onTitleChange(text: String) {
        _uiState.update { it.copy(title = text, showTitleError = false) }
    }

    fun onCategoryChange(text: String) {
        _uiState.update { it.copy(category = text) }
    }

    fun onIngredientsChange(text: String) {
        _uiState.update { it.copy(ingredients = text) }
    }

    fun onInstructionsChange(text: String) {
        _uiState.update { it.copy(instructions = text) }
    }

    fun onPhotoTaken(path: String) {
        _uiState.update { it.copy(photoPath = path) }
    }

    fun onSaveClick() {
        if (_uiState.value.title.isBlank()) {
            _uiState.update { it.copy(showTitleError = true) }
        }
    }
}
