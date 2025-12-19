package me.dio.minhasreceitasapp.domain.usecase

import kotlinx.coroutines.flow.Flow
import me.dio.minhasreceitasapp.domain.repository.RecipeRepository

class GetUsedCategoriesUseCase(private val repository: RecipeRepository) {
    operator fun invoke(): Flow<List<String>> = repository.getUsedCategories()
}
