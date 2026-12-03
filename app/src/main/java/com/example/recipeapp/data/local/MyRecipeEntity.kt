package com.example.recipeapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "my_recipes")
data class MyRecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val ingredients: String,
    val instructions: String,
    val photoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
