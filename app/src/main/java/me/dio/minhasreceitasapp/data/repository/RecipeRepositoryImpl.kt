package me.dio.minhasreceitasapp.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import me.dio.minhasreceitasapp.data.dao.RecipeDao
import me.dio.minhasreceitasapp.data.entity.Ingredient
import me.dio.minhasreceitasapp.data.mapper.toDomain
import me.dio.minhasreceitasapp.data.mapper.toEntity
import me.dio.minhasreceitasapp.domain.model.FullRecipeDomain
import me.dio.minhasreceitasapp.domain.model.IngredientDomain
import me.dio.minhasreceitasapp.domain.model.PrepareModeDomain
import me.dio.minhasreceitasapp.domain.model.RecipeDomain
import me.dio.minhasreceitasapp.domain.repository.RecipeRepository

class RecipeRepositoryImpl(private val dao: RecipeDao) : RecipeRepository {
    override fun getAll(): Flow<List<RecipeDomain>> = dao.getAll().map { list ->
        list.map { it.toDomain() }
    }

    override fun getFavorites(): Flow<List<RecipeDomain>> = dao.getFavorites().map { list ->
        list.map { it.toDomain() }
    }

    override fun getFavoritesByCategory(category: String): Flow<List<RecipeDomain>> = 
        dao.getFavoritesByCategory(category).map { list ->
            list.map { it.toDomain() }
        }

    override fun getByCategory(category: String): Flow<List<RecipeDomain>> = dao.getByCategory(category).map { list ->
        list.map { it.toDomain() }
    }

    override fun getUsedCategories(): Flow<List<String>> = dao.getUsedCategories()

    override fun getUsedCategoriesInFavorites(): Flow<List<String>> = dao.getUsedCategoriesInFavorites()

    override suspend fun insert(recipe: RecipeDomain) = withContext(Dispatchers.IO) {
        dao.insert(recipe.toEntity())
    }

    override suspend fun update(recipe: RecipeDomain) = withContext(Dispatchers.IO) {
        dao.update(recipe.toEntity())
    }

    override suspend fun delete(recipe: RecipeDomain) = withContext(Dispatchers.IO) {
        dao.delete(recipe.toEntity())
    }

    override fun getRecipeWithIngredientsAndPrepareMode(idRecipe: Int): Flow<FullRecipeDomain> =
        dao.getRecipeWithIngredientsAndPrepareMode(idRecipe).map { it.toDomain() }

    override suspend fun insertIngredient(ingredient: IngredientDomain) = withContext(Dispatchers.IO) {
        dao.insert(
            Ingredient(
                id = ingredient.id,
                name = ingredient.name,
                idRecipe = ingredient.idRecipe
            )
        )
    }

    override suspend fun deleteIngredient(ingredient: IngredientDomain) = withContext(Dispatchers.IO) {
        dao.delete(ingredient.toEntity())
    }

    override suspend fun insertPrepareMode(prepareMode: PrepareModeDomain) = withContext(Dispatchers.IO) {
        dao.insert(prepareMode.toEntity())
    }

    override suspend fun updateIngredient(ingredient: IngredientDomain) = withContext(Dispatchers.IO) {
        dao.updateIngredient(ingredient.toEntity())
    }

    override suspend fun updatePrepareMode(prepareMode: PrepareModeDomain) = withContext(Dispatchers.IO) {
        dao.updatePrepareMode(prepareMode.toEntity())
    }

    override suspend fun deletePrepareMode(prepareMode: PrepareModeDomain) = withContext(Dispatchers.IO) {
        dao.delete(prepareMode.toEntity())
    }
}
