package me.dio.minhasreceitasapp.domain.usecase

import me.dio.minhasreceitasapp.domain.model.IngredientDomain
import me.dio.minhasreceitasapp.domain.repository.RecipeRepository

class UpdateIngredientUseCase(private val repository: RecipeRepository) {
    suspend operator fun invoke(ingredient: IngredientDomain) = repository.updateIngredient(ingredient)
}