package me.dio.minhasreceitasapp.domain.usecase

import kotlinx.coroutines.flow.Flow
import me.dio.minhasreceitasapp.domain.model.RecipeDomain
import me.dio.minhasreceitasapp.domain.repository.RecipeRepository

class GetRecipesByCategoryUseCase(private val repository: RecipeRepository) {
    operator fun invoke(category: String): Flow<List<RecipeDomain>> = repository.getByCategory(category)
}
