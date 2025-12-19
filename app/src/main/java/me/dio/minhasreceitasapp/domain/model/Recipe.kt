package me.dio.minhasreceitasapp.domain.model

typealias RecipeDomain = Recipe

data class Recipe(
    val id: Int = 0,
    val name: String,
    val prepareTime: String,
    val image: String? = null,
    val isFavorite: Boolean = false,
    val category: String = "Geral"
)
