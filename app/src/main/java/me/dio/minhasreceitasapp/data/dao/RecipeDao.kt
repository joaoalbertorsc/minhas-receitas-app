package me.dio.recipelist.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import me.dio.minhasreceitasapp.data.entity.FullRecipeEntity
import me.dio.minhasreceitasapp.data.entity.Ingredient
import me.dio.minhasreceitasapp.data.entity.PrepareMode
import me.dio.minhasreceitasapp.data.entity.Recipe

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipe")
    fun getAll(): Flow<List<Recipe>>

    @Insert
    fun insert(recipe: Recipe)

    @Update
    fun update(recipe: Recipe)

    @Insert
    fun insert(ingredient: Ingredient)

    @Insert
    fun insert(prepareMode: PrepareMode)

    @Delete
    fun delete(ingredient: Ingredient)

    @Delete
    fun delete(prepareMode: PrepareMode)

    @Transaction
    @Query("SELECT * From recipe where id = :recipeId")
    fun getRecipeWithIngredientsAndPrepareMode(recipeId: Int): Flow<FullRecipeEntity>

    @Update
    fun updateIngredient(ingredient: Ingredient)

    @Update
    fun updatePrepareMode(prepareMode: PrepareMode)
}
