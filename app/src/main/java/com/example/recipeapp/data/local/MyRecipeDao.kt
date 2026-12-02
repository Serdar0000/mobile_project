package com.example.recipeapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MyRecipeDao {
    @Insert
    suspend fun insert(recipe: MyRecipeEntity): Long

    @Query("SELECT * FROM my_recipes ORDER BY createdAt DESC")
    fun getAll(): Flow<List<MyRecipeEntity>>

    @Query("SELECT * FROM my_recipes WHERE id = :id")
    fun getById(id: Long): Flow<MyRecipeEntity?>

    @Query("DELETE FROM my_recipes WHERE id = :id")
    suspend fun delete(id: Long)
}
