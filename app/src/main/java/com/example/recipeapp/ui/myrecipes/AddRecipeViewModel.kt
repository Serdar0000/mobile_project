package com.example.recipeapp.ui.myrecipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipeapp.data.MyRecipeRepository
import com.example.recipeapp.data.local.AppDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddRecipeUiState(
    val title: String = "",
    val category: String = "",
    val ingredients: String = "",
    val instructions: String = "",
    val photoPath: String? = null,
    val showTitleError: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)

class AddRecipeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MyRecipeRepository(
        AppDatabase.getInstance(application).myRecipeDao()
    )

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
        val state = _uiState.value
        if (state.isSaving) return
        if (state.title.isBlank()) {
            _uiState.update { it.copy(showTitleError = true) }
            return
        }
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.add(
                title = state.title.trim(),
                category = state.category.trim(),
                ingredients = state.ingredients.trim(),
                instructions = state.instructions.trim(),
                photoPath = state.photoPath
            )
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }
}
