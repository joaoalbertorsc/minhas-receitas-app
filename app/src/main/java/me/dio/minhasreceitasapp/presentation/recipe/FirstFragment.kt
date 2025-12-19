package me.dio.minhasreceitasapp.presentation.recipe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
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
import me.dio.minhasreceitasapp.presentation.dialog.DialogEditTextFragment
import me.dio.minhasreceitasapp.presentation.recipe.adapter.RecipeAdapter

class FirstFragment : Fragment() {

    private val viewModel: RecipesViewModel by viewModels {
        RecipesViewModel.Factory()
    }

    private lateinit var binding: FragmentFirstBinding
    private val adapter by lazy { RecipeAdapter() }

    companion object {
        const val ADD_RECIPE_KEY = "ADD_RECIPE_KEY"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        setupAdapter()
        observeStates()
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
        binding.fabInsertRecipe.setOnClickListener {
            showDialog()
        }

        binding.cgCategories.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            if (checkedId != null) {
                val chip = group.findViewById<Chip>(checkedId)
                val category = chip.text.toString()
                if (category == "Todas") {
                    viewModel.setFilter(RecipesViewModel.Filter.All)
                } else {
                    viewModel.setFilter(RecipesViewModel.Filter.Category(category))
                }
            }
        }

        setFragmentResultListener(ADD_RECIPE_KEY) { _, bundle ->
            val name = bundle.getString(DialogEditTextFragment.EDIT_TEXT_VALUE) ?: ""
            val checkedId = binding.cgCategories.checkedChipId
            val category = if (checkedId != View.NO_ID) {
                val text = binding.cgCategories.findViewById<Chip>(checkedId).text.toString()
                if (text == "Todas") "Geral" else text
            } else "Geral"
            
            viewModel.insert(name, category)
        }

        adapter.click = { recipeItem ->
            val action = FirstFragmentDirections.actionFirstFragmentToSecondFragment(
                recipeItem.id
            )
            findNavController().navigate(action)
        }
        
        adapter.favoriteClick = { recipeItem ->
            if (recipeItem.isFavorite) {
                showRemoveFavoriteConfirmation(recipeItem)
            } else {
                viewModel.toggleFavorite(recipeItem)
            }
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

    private fun showDialog() {
        DialogEditTextFragment.show(
            title = getString(R.string.label_new_recipe),
            placeHolderText = getString(R.string.label_recipe_name),
            requestKey = ADD_RECIPE_KEY,
            fragmentManager = parentFragmentManager
        )
    }
}
