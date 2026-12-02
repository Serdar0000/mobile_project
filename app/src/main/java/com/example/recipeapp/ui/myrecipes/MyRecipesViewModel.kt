package com.example.recipeapp.ui.myrecipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipeapp.data.MyRecipeRepository
import com.example.recipeapp.data.local.AppDatabase
import com.example.recipeapp.data.local.MyRecipeEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MyRecipesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MyRecipeRepository(
        AppDatabase.getInstance(application).myRecipeDao()
    )

    val recipes: StateFlow<List<MyRecipeEntity>> = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
