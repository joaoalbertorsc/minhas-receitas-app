package me.dio.minhasreceitasapp.domain.repository

import kotlinx.coroutines.flow.Flow
import me.dio.minhasreceitasapp.domain.model.FullRecipeDomain
import me.dio.minhasreceitasapp.domain.model.IngredientDomain
import me.dio.minhasreceitasapp.domain.model.PrepareModeDomain
import me.dio.minhasreceitasapp.domain.model.RecipeDomain

interface RecipeRepository {
    fun getAll(): Flow<List<RecipeDomain>>
    fun getFavorites(): Flow<List<RecipeDomain>>
    fun getFavoritesByCategory(category: String): Flow<List<RecipeDomain>>
    fun getByCategory(category: String): Flow<List<RecipeDomain>>
    fun getUsedCategories(): Flow<List<String>>
    fun getUsedCategoriesInFavorites(): Flow<List<String>>
    suspend fun insert(recipe: RecipeDomain)
    suspend fun update(recipe: RecipeDomain)
    suspend fun delete(recipe: RecipeDomain)
    fun getRecipeWithIngredientsAndPrepareMode(idRecipe: Int): Flow<FullRecipeDomain>
    suspend fun insertIngredient(ingredient: IngredientDomain)
    suspend fun insertPrepareMode(prepareMode: PrepareModeDomain)
    suspend fun updateIngredient(ingredient: IngredientDomain)
    suspend fun deleteIngredient(ingredient: IngredientDomain)
    suspend fun updatePrepareMode(prepareMode: PrepareModeDomain)
    suspend fun deletePrepareMode(prepareMode: PrepareModeDomain)
}
