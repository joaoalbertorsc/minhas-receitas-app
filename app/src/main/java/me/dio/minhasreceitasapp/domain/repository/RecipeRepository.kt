package me.dio.minhasreceitasapp.domain.repository

import kotlinx.coroutines.flow.Flow
import me.dio.minhasreceitasapp.domain.model.FullRecipeDomain
import me.dio.minhasreceitasapp.domain.model.IngredientDomain
import me.dio.minhasreceitasapp.domain.model.PrepareModeDomain
import me.dio.minhasreceitasapp.domain.model.RecipeDomain

interface RecipeRepository {
    fun getAll(): Flow<List<RecipeDomain>>
    suspend fun insert(recipe: RecipeDomain)
    suspend fun update(recipe: RecipeDomain)
    fun getRecipeWithIngredientsAndPrepareMode(idRecipe: Int): Flow<FullRecipeDomain>
    suspend fun insertIngredient(ingredient: IngredientDomain)
    suspend fun insertPrepareMode(prepareMode: PrepareModeDomain)
    suspend fun updateIngredient(ingredient: IngredientDomain)
    suspend fun deleteIngredient(ingredient: IngredientDomain)
    suspend fun updatePrepareMode(prepareMode: PrepareModeDomain)
    suspend fun deletePrepareMode(prepareMode: PrepareModeDomain)
}
