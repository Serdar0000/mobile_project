package com.example.recipeapp.ui.myrecipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.recipeapp.data.MyRecipeRepository
import com.example.recipeapp.data.local.AppDatabase
import com.example.recipeapp.data.local.MyRecipeEntity
import com.example.recipeapp.ui.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MyRecipeDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = MyRecipeRepository(
        AppDatabase.getInstance(application).myRecipeDao()
    )

    private val recipeId: Long = savedStateHandle["recipeId"] ?: 0L

    val uiState: StateFlow<UiState<MyRecipeEntity>> = repository.getById(recipeId)
        .map { recipe -> if (recipe == null) UiState.Empty else UiState.Success(recipe) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun delete(onDeleted: () -> Unit) {
        val photoPath = (uiState.value as? UiState.Success)?.data?.photoPath
        viewModelScope.launch {
            repository.delete(recipeId)
            photoPath?.let { path ->
                withContext(Dispatchers.IO) { File(path).delete() }
            }
            onDeleted()
        }
    }
}
