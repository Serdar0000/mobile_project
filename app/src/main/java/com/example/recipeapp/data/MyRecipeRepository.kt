package com.example.recipeapp.data

import com.example.recipeapp.data.local.MyRecipeDao
import com.example.recipeapp.data.local.MyRecipeEntity
import kotlinx.coroutines.flow.Flow

class MyRecipeRepository(private val dao: MyRecipeDao) {

    fun getAll(): Flow<List<MyRecipeEntity>> = dao.getAll()

    fun getById(id: Long): Flow<MyRecipeEntity?> = dao.getById(id)

    suspend fun add(
        title: String,
        category: String,
        ingredients: String,
        instructions: String,
        photoPath: String?
    ): Long = dao.insert(
        MyRecipeEntity(
            title = title,
            category = category,
            ingredients = ingredients,
            instructions = instructions,
            photoPath = photoPath
        )
    )

    suspend fun delete(id: Long) {
        dao.delete(id)
    }
}
