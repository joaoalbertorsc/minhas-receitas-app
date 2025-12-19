package me.dio.minhasreceitasapp.presentation.recipe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import me.dio.minhasreceitasapp.R
import me.dio.minhasreceitasapp.databinding.FragmentFirstBinding
import me.dio.minhasreceitasapp.domain.model.RecipeDomain
import me.dio.minhasreceitasapp.presentation.recipe.adapter.RecipeAdapter

class FavoritesFragment : Fragment() {

    private val viewModel: RecipesViewModel by viewModels {
        RecipesViewModel.Factory()
    }

    private lateinit var binding: FragmentFirstBinding
    private val adapter by lazy { RecipeAdapter() }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentFirstBinding.inflate(inflater, container, false)
        binding.fabInsertRecipe.isVisible = false
        binding.svCategories.isVisible = true
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapter()
        setupListeners()
        observeStates()
        viewModel.setFilter(RecipesViewModel.Filter.Favorites)
    }

    private fun observeStates() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collectLatest { state ->
                        handleState(state)
                    }
                }
                launch {
                    viewModel.categories.collectLatest { categories ->
                        setupDynamicChips(categories)
                    }
                }
            }
        }
    }

    private fun handleState(state: RecipesState) {
        when (state) {
            RecipesState.Loading -> {
                binding.pbLoading.isVisible = true
                binding.emptyState.isVisible = false
                binding.rvRecipes.isVisible = false
            }
            RecipesState.Empty -> {
                binding.pbLoading.isVisible = false
                binding.emptyState.isVisible = true
                binding.rvRecipes.isVisible = false
                adapter.submitList(emptyList())
            }
            is RecipesState.Success -> {
                binding.pbLoading.isVisible = false
                binding.emptyState.isVisible = false
                binding.rvRecipes.isVisible = true
                adapter.submitList(state.recipes)
            }
            is RecipesState.Error -> {
                binding.pbLoading.isVisible = false
                binding.emptyState.isVisible = false
                binding.rvRecipes.isVisible = false
            }
        }
    }

    private fun setupDynamicChips(categories: List<String>) {
        val currentCheckedId = binding.cgCategories.checkedChipId
        var currentCheckedText = ""
        if (currentCheckedId != View.NO_ID) {
            currentCheckedText = binding.cgCategories.findViewById<Chip>(currentCheckedId)?.text?.toString() ?: ""
        }

        binding.cgCategories.removeAllViews()

        val allChip = createChip("Todas")
        allChip.id = View.generateViewId()
        binding.cgCategories.addView(allChip)

        categories.forEach { category ->
            val chip = createChip(category)
            chip.id = View.generateViewId()
            binding.cgCategories.addView(chip)
        }

        val chipToSelect = binding.cgCategories.children
            .filterIsInstance<Chip>()
            .find { it.text == currentCheckedText } ?: allChip
        
        binding.cgCategories.check(chipToSelect.id)
    }

    private fun createChip(label: String): Chip {
        return Chip(requireContext()).apply {
            text = label
            isCheckable = true
            setChipBackgroundColorResource(R.color.white)
        }
    }

    private fun setupListeners() {
        binding.cgCategories.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            if (checkedId != null) {
                val chip = group.findViewById<Chip>(checkedId)
                val category = chip.text.toString()
                if (category == "Todas") {
                    viewModel.setFilter(RecipesViewModel.Filter.Favorites)
                } else {
                    viewModel.setFilter(RecipesViewModel.Filter.FavoritesByCategory(category))
                }
            }
        }

        adapter.click = { recipeItem ->
            val action = FavoritesFragmentDirections.actionFavoritesFragmentToSecondFragment(
                recipeItem.id
            )
            findNavController().navigate(action)
        }
        
        adapter.favoriteClick = { recipeItem ->
            showRemoveFavoriteConfirmation(recipeItem)
        }
    }

    private fun showRemoveFavoriteConfirmation(recipe: RecipeDomain) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Remover dos Favoritos")
            .setMessage("Deseja remover \"${recipe.name}\" dos seus favoritos?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Remover") { _, _ ->
                viewModel.toggleFavorite(recipe)
            }
            .show()
    }

    private fun setupAdapter() {
        binding.rvRecipes.adapter = adapter
    }
}
