package me.dio.minhasreceitasapp.presentation.recipe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import me.dio.minhasreceitasapp.R
import me.dio.minhasreceitasapp.databinding.FragmentFirstBinding
import me.dio.minhasreceitasapp.presentation.dialog.DialogEditTextFragment
import me.dio.minhasreceitasapp.presentation.recipe.adapter.RecipeAdapter

class FirstFragment : Fragment() {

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
                viewModel.state.collectLatest {
                    when (it) {
                        RecipesState.Loading -> {
                            binding.pbLoading.isVisible = true
                            binding.emptyState.isVisible = false
                        }
                        RecipesState.Empty -> {
                            binding.pbLoading.isVisible = false
                            binding.emptyState.isVisible = true
                        }
                        is RecipesState.Success -> {
                            binding.pbLoading.isVisible = false
                            binding.emptyState.isVisible = false
                            adapter.submitList(it.recipes)
                        }
                        is RecipesState.Error -> {
                            binding.pbLoading.isVisible = false
                            binding.emptyState.isVisible = false
                        }
                    }
                }
            }
        }
    }

    private fun setupListeners() {
        binding.fabInsertRecipe.setOnClickListener {
            showDialog()
        }

        setFragmentResultListener(DialogEditTextFragment.FRAGMENT_RESULT) { _, bundle ->
            val name = bundle.getString(DialogEditTextFragment.EDIT_TEXT_VALUE) ?: ""
            viewModel.insert(name)
        }

        adapter.click = { recipeItem ->
            val action = FirstFragmentDirections.actionFirstFragmentToSecondFragment(
                recipeItem.id
            )
            findNavController().navigate(action)
        }
    }

    private fun setupAdapter() {
        binding.rvRecipes.adapter = adapter
    }

    private fun showDialog() {
        DialogEditTextFragment.show(
            title = getString(R.string.label_new_recipe),
            placeHolderText = getString(R.string.label_recipe_name),
            fragmentManager = parentFragmentManager
        )
    }
}