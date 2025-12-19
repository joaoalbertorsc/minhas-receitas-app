package me.dio.minhasreceitasapp.presentation.recipe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import me.dio.minhasreceitasapp.data.db
import me.dio.minhasreceitasapp.data.repository.RecipeRepositoryImpl
import me.dio.minhasreceitasapp.domain.model.RecipeDomain
import me.dio.minhasreceitasapp.domain.usecase.DeleteRecipeUseCase
import me.dio.minhasreceitasapp.domain.usecase.GetAllRecipesUseCase
import me.dio.minhasreceitasapp.domain.usecase.GetFavoriteRecipesUseCase
import me.dio.minhasreceitasapp.domain.usecase.GetRecipesByCategoryUseCase
import me.dio.minhasreceitasapp.domain.usecase.GetUsedCategoriesInFavoritesUseCase
import me.dio.minhasreceitasapp.domain.usecase.GetUsedCategoriesUseCase
import me.dio.minhasreceitasapp.domain.usecase.UpdateRecipeUseCase
import me.dio.minhasreceitasapp.domain.usecase.InsertRecipeUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class RecipesViewModel(
    private val getAllRecipesUseCase: GetAllRecipesUseCase,
    private val getFavoriteRecipesUseCase: GetFavoriteRecipesUseCase,
    private val getRecipesByCategoryUseCase: GetRecipesByCategoryUseCase,
    private val getUsedCategoriesUseCase: GetUsedCategoriesUseCase,
    private val getUsedCategoriesInFavoritesUseCase: GetUsedCategoriesInFavoritesUseCase,
    private val insertRecipeUseCase: InsertRecipeUseCase,
    private val updateRecipeUseCase: UpdateRecipeUseCase,
    private val deleteRecipeUseCase: DeleteRecipeUseCase
) : ViewModel() {

    private val _currentFilter = MutableStateFlow<Filter>(Filter.All)

    val state: StateFlow<RecipesState> = _currentFilter
        .flatMapLatest { filter ->
            when (filter) {
                is Filter.All -> getAllRecipesUseCase()
                is Filter.Favorites -> getFavoriteRecipesUseCase()
                is Filter.Category -> getRecipesByCategoryUseCase(filter.name)
                is Filter.FavoritesByCategory -> {
                    getFavoriteRecipesUseCase().map { list -> 
                        list.filter { it.category == filter.name } 
                    }
                }
            }
        }
        .map { recipes ->
            if (recipes.isEmpty()) RecipesState.Empty else RecipesState.Success(recipes.toList())
        }
        .catch { emit(RecipesState.Error("Erro ao carregar dados")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RecipesState.Loading)

    val categories: StateFlow<List<String>> = _currentFilter
        .flatMapLatest { filter ->
            if (filter is Filter.Favorites || filter is Filter.FavoritesByCategory) {
                getUsedCategoriesInFavoritesUseCase()
            } else {
                getUsedCategoriesUseCase()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(filter: Filter) {
        _currentFilter.value = filter
    }

    fun insert(name: String, category: String = "Geral") = viewModelScope.launch {
        insertRecipeUseCase(
            RecipeDomain(
                name = name.replaceFirstChar { it.uppercase() },
                prepareTime = "45 min",
                category = category
            )
        )
    }

    fun toggleFavorite(recipe: RecipeDomain) = viewModelScope.launch {
        updateRecipeUseCase(recipe.copy(isFavorite = !recipe.isFavorite))
    }

    fun delete(recipe: RecipeDomain) = viewModelScope.launch {
        deleteRecipeUseCase(recipe)
    }

    sealed class Filter {
        object All : Filter()
        object Favorites : Filter()
        data class Category(val name: String) : Filter()
        data class FavoritesByCategory(val name: String) : Filter()
    }

    class Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
            val repository = RecipeRepositoryImpl(application.db.recipeDao())
            return RecipesViewModel(
                getAllRecipesUseCase = GetAllRecipesUseCase(repository),
                getFavoriteRecipesUseCase = GetFavoriteRecipesUseCase(repository),
                getRecipesByCategoryUseCase = GetRecipesByCategoryUseCase(repository),
                getUsedCategoriesUseCase = GetUsedCategoriesUseCase(repository),
                getUsedCategoriesInFavoritesUseCase = GetUsedCategoriesInFavoritesUseCase(repository),
                insertRecipeUseCase = InsertRecipeUseCase(repository),
                updateRecipeUseCase = UpdateRecipeUseCase(repository),
                deleteRecipeUseCase = DeleteRecipeUseCase(repository)
            ) as T
        }
    }
}
