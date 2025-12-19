package me.dio.minhasreceitasapp.data.dao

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
    @Query("SELECT * FROM recipe ORDER BY name ASC")
    fun getAll(): Flow<List<Recipe>>

    @Query("SELECT * FROM recipe WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavorites(): Flow<List<Recipe>>

    @Query("SELECT * FROM recipe WHERE category = :category ORDER BY name ASC")
    fun getByCategory(category: String): Flow<List<Recipe>>

    @Query("SELECT * FROM recipe WHERE isFavorite = 1 AND category = :category ORDER BY name ASC")
    fun getFavoritesByCategory(category: String): Flow<List<Recipe>>

    @Query("SELECT DISTINCT category FROM recipe WHERE category != '' ORDER BY category ASC")
    fun getUsedCategories(): Flow<List<String>>

    @Query("SELECT DISTINCT category FROM recipe WHERE category != '' AND isFavorite = 1 ORDER BY category ASC")
    fun getUsedCategoriesInFavorites(): Flow<List<String>>

    @Insert
    fun insert(recipe: Recipe)

    @Update
    fun update(recipe: Recipe)

    @Delete
    fun delete(recipe: Recipe)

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
