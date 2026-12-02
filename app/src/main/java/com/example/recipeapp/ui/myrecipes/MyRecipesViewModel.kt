package com.example.recipeapp.ui.myrecipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipeapp.data.MyRecipeRepository
import com.example.recipeapp.data.local.AppDatabase
import com.example.recipeapp.data.local.MyRecipeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MyRecipesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MyRecipeRepository(
        AppDatabase.getInstance(application).myRecipeDao()
    )

    val recipes: StateFlow<List<MyRecipeEntity>> = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun delete(recipe: MyRecipeEntity) {
        viewModelScope.launch {
            repository.delete(recipe.id)
            recipe.photoPath?.let { path ->
                withContext(Dispatchers.IO) { File(path).delete() }
            }
        }
    }
}
