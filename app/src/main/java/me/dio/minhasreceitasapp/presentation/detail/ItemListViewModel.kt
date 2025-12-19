package me.dio.minhasreceitasapp.presentation.detail

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import me.dio.minhasreceitasapp.data.db
import me.dio.minhasreceitasapp.data.repository.RecipeRepositoryImpl
import me.dio.minhasreceitasapp.domain.model.IngredientDomain
import me.dio.minhasreceitasapp.domain.model.PrepareModeDomain
import me.dio.minhasreceitasapp.domain.model.RecipeDomain
import me.dio.minhasreceitasapp.domain.usecase.DeleteIngredientUseCase
import me.dio.minhasreceitasapp.domain.usecase.DeletePrepareModeUseCase
import me.dio.minhasreceitasapp.domain.usecase.DeleteRecipeUseCase
import me.dio.minhasreceitasapp.domain.usecase.GetRecipeWithIngredientsAndPrepareModeUseCase
import me.dio.minhasreceitasapp.domain.usecase.GetUsedCategoriesUseCase
import me.dio.minhasreceitasapp.domain.usecase.InsertIngredientsUseCase
import me.dio.minhasreceitasapp.domain.usecase.InsertPrepareModeUseCase
import me.dio.minhasreceitasapp.domain.usecase.UpdateIngredientUseCase
import me.dio.minhasreceitasapp.domain.usecase.UpdatePrepareModeUseCase
import me.dio.minhasreceitasapp.domain.usecase.UpdateRecipeUseCase
import me.dio.minhasreceitasapp.presentation.mapper.toIngredientDomain
import me.dio.minhasreceitasapp.presentation.mapper.toModelIngredient
import me.dio.minhasreceitasapp.presentation.mapper.toModelPrepareMode
import me.dio.minhasreceitasapp.presentation.mapper.toPrepareModeDomain
import me.dio.minhasreceitasapp.presentation.model.ItemListModel

class ItemListViewModel(
    private val getRecipeWithIngredientsAndPrepareModeUseCase: GetRecipeWithIngredientsAndPrepareModeUseCase,
    private val getUsedCategoriesUseCase: GetUsedCategoriesUseCase,
    private val insertIngredientsUseCase: InsertIngredientsUseCase,
    private val insertPrepareModeUseCase: InsertPrepareModeUseCase,
    private val deleteIngredientUseCase: DeleteIngredientUseCase,
    private val updateIngredientUseCase: UpdateIngredientUseCase,
    private val updatePrepareModeUseCase: UpdatePrepareModeUseCase,
    private val deletePrepareModeUseCase: DeletePrepareModeUseCase,
    private val updateRecipeUseCase: UpdateRecipeUseCase,
    private val deleteRecipeUseCase: DeleteRecipeUseCase
) : ViewModel() {

    val allCategories: LiveData<List<String>> = getUsedCategoriesUseCase().asLiveData()

    fun getRecipeWithIngredientsAndPrepareMode(idRecipe: Int): LiveData<ItemListState> {
        return getRecipeWithIngredientsAndPrepareModeUseCase(idRecipe)
            .map {
                ItemListState.Success(
                    recipe = it.recipe,
                    ingredients = it.ingredients.toModelIngredient(),
                    prepareMode = it.prepareMode.toModelPrepareMode()
                ) as ItemListState
            }
            .onStart { emit(ItemListState.Loading) }
            .catch { exception ->
                Log.e("Error", exception.message.toString())
                emit(ItemListState.Error(exception.message.toString()))
            }
            .asLiveData()
    }

    fun updateRecipeName(recipe: RecipeDomain, newName: String) = viewModelScope.launch {
        updateRecipeUseCase(recipe.copy(name = newName.replaceFirstChar { it.uppercase() }))
    }

    fun updateRecipeCategory(recipe: RecipeDomain, newCategory: String) = viewModelScope.launch {
        updateRecipeUseCase(recipe.copy(category = newCategory.replaceFirstChar { it.uppercase() }))
    }

    fun updateRecipeImage(recipe: RecipeDomain, imageUri: Uri) = viewModelScope.launch {
        updateRecipeUseCase(recipe.copy(image = imageUri.toString()))
    }

    fun deleteRecipe(recipe: RecipeDomain) = viewModelScope.launch {
        deleteRecipeUseCase(recipe)
    }

    fun insertIngredientsOrPrepareMode(
        typeInsert: String,
        name: String,
        idRecipe: Int
    ) = viewModelScope.launch {
        if (typeInsert == "INGREDIENT") {
            insertIngredientsUseCase(
                IngredientDomain(
                    name = name,
                    idRecipe = idRecipe
                )
            )
        } else {
            insertPrepareModeUseCase(
                PrepareModeDomain(
                    name = name,
                    idRecipe = idRecipe
                )
            )
        }
    }

    fun updateIngredient(item: ItemListModel) = viewModelScope.launch {
        updateIngredientUseCase(item.toIngredientDomain())
    }

    fun removeIngredient(item: ItemListModel) = viewModelScope.launch {
        deleteIngredientUseCase(item.toIngredientDomain())
    }

    fun updatePrepareMode(item: ItemListModel) = viewModelScope.launch {
        updatePrepareModeUseCase(item.toPrepareModeDomain())
    }

    fun removePrepareMode(item: ItemListModel) = viewModelScope.launch {
        deletePrepareModeUseCase(item.toPrepareModeDomain())
    }

    class Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>,
            extras: CreationExtras
        ): T {
            val application = checkNotNull(extras[APPLICATION_KEY]) as Application
            val repository = RecipeRepositoryImpl(application.db.recipeDao())
            return ItemListViewModel(
                getRecipeWithIngredientsAndPrepareModeUseCase = GetRecipeWithIngredientsAndPrepareModeUseCase(
                    repository
                ),
                getUsedCategoriesUseCase = GetUsedCategoriesUseCase(repository),
                insertIngredientsUseCase = InsertIngredientsUseCase(repository),
                insertPrepareModeUseCase = InsertPrepareModeUseCase(repository),
                deleteIngredientUseCase = DeleteIngredientUseCase(repository),
                updateIngredientUseCase = UpdateIngredientUseCase(repository),
                updatePrepareModeUseCase = UpdatePrepareModeUseCase(repository),
                deletePrepareModeUseCase = DeletePrepareModeUseCase(repository),
                updateRecipeUseCase = UpdateRecipeUseCase(repository),
                deleteRecipeUseCase = DeleteRecipeUseCase(repository)
            ) as T
        }
    }

}
