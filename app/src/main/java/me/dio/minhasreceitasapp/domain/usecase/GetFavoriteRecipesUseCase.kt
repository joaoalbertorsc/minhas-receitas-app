package me.dio.minhasreceitasapp.domain.usecase

import kotlinx.coroutines.flow.Flow
import me.dio.minhasreceitasapp.domain.model.RecipeDomain
import me.dio.minhasreceitasapp.domain.repository.RecipeRepository

class GetFavoriteRecipesUseCase(private val repository: RecipeRepository) {
    operator fun invoke(): Flow<List<RecipeDomain>> = repository.getFavorites()
}
