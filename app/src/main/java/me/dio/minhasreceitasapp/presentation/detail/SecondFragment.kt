package me.dio.minhasreceitasapp.presentation.detail

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.ConcatAdapter
import coil.load
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import me.dio.minhasreceitasapp.R
import me.dio.minhasreceitasapp.databinding.FragmentSecondBinding
import me.dio.minhasreceitasapp.domain.model.RecipeDomain
import me.dio.minhasreceitasapp.presentation.detail.adapter.HeaderAdapter
import me.dio.minhasreceitasapp.presentation.detail.adapter.ItemListAdapter
import me.dio.minhasreceitasapp.presentation.dialog.DialogEditTextFragment
import me.dio.minhasreceitasapp.presentation.model.ItemListModel

class SecondFragment : Fragment() {

    private lateinit var binding: FragmentSecondBinding
    private val args by navArgs<SecondFragmentArgs>()

    private val viewModel by viewModels<ItemListViewModel> {
        ItemListViewModel.Factory()
    }

    private val ingredientsAdapter by lazy { ItemListAdapter() }
    private val prepareModeAdapter by lazy { ItemListAdapter() }
    private lateinit var pickMedia: ActivityResultLauncher<PickVisualMediaRequest>

    private var typeInsert = ""
    private var itemToEdit: ItemListModel? = null
    private var recipe: RecipeDomain? = null

    companion object {
        const val EDIT_NAME_KEY = "EDIT_NAME_KEY"
        const val INSERT_ITEM_KEY = "INSERT_ITEM_KEY"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
                requireContext().contentResolver.takePersistableUriPermission(uri, flag)
                recipe?.let { viewModel.updateRecipeImage(it, uri) }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSecondBinding.inflate(inflater, container, false)
        setHasOptionsMenu(true)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapter()
        observe()
        setupListeners()
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.menu_second, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_edit -> {
                showEditOptionsDialog()
                true
            }
            R.id.action_delete -> {
                showDeleteConfirmationDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDeleteConfirmationDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.title_delete_confirmation))
            .setMessage(getString(R.string.message_delete_confirmation))
            .setNeutralButton(getString(R.string.label_cancel)) { dialog, _ -> dialog.dismiss() }
            .setPositiveButton(getString(R.string.label_confirm)) { dialog, _ ->
                recipe?.let {
                    viewModel.deleteRecipe(it)
                    findNavController().popBackStack()
                }
                dialog.dismiss()
            }
            .show()
    }

    private fun showEditOptionsDialog() {
        val options = arrayOf(getString(R.string.label_recipe_name), "Alterar imagem")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("O que você deseja editar?")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditRecipeNameDialog()
                    1 -> pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            }
            .show()
    }

    private fun showEditRecipeNameDialog() {
        recipe?.let {
            DialogEditTextFragment.show(
                title = getString(R.string.label_recipe_name),
                placeHolderText = getString(R.string.label_recipe_name),
                value = it.name,
                requestKey = EDIT_NAME_KEY,
                fragmentManager = parentFragmentManager
            )
        }
    }

    private fun setupListeners() {
        binding.btnEditCategory.setOnClickListener {
            DialogCategorySelectorFragment.show(childFragmentManager)
        }

        childFragmentManager.setFragmentResultListener(DialogCategorySelectorFragment.SELECT_CATEGORY_RESULT, this) { _, bundle ->
            val category = bundle.getString(DialogCategorySelectorFragment.SELECTED_CATEGORY) ?: ""
            if (category.isNotEmpty()) {
                recipe?.let { viewModel.updateRecipeCategory(it, category) }
            }
        }

        setFragmentResultListener(EDIT_NAME_KEY) { _, bundle ->
            val value = bundle.getString(DialogEditTextFragment.EDIT_TEXT_VALUE) ?: ""
            recipe?.let { viewModel.updateRecipeName(it, value) }
        }

        setFragmentResultListener(INSERT_ITEM_KEY) { _, bundle ->
            val value = bundle.getString(DialogEditTextFragment.EDIT_TEXT_VALUE) ?: ""
            if (itemToEdit != null) {
                if (typeInsert == "INGREDIENT") {
                    viewModel.updateIngredient(itemToEdit!!.copy(name = value))
                } else {
                    viewModel.updatePrepareMode(itemToEdit!!.copy(name = value))
                }
                itemToEdit = null
            } else {
                viewModel.insertIngredientsOrPrepareMode(typeInsert, value, args.idRecipe)
            }
        }

        ingredientsAdapter.edit = { item ->
            itemToEdit = item
            typeInsert = "INGREDIENT"
            DialogEditTextFragment.show(
                title = getString(R.string.label_edit_ingredient),
                placeHolderText = getString(R.string.label_item_description),
                value = item.name,
                requestKey = INSERT_ITEM_KEY,
                fragmentManager = parentFragmentManager
            )
        }

        ingredientsAdapter.remove = { item -> viewModel.removeIngredient(item) }

        prepareModeAdapter.edit = { item ->
            itemToEdit = item
            typeInsert = "PREPARE_MODE"
            DialogEditTextFragment.show(
                title = getString(R.string.label_edit_prepare_mode),
                placeHolderText = getString(R.string.label_item_description),
                value = item.name,
                requestKey = INSERT_ITEM_KEY,
                fragmentManager = parentFragmentManager
            )
        }

        prepareModeAdapter.remove = { item -> viewModel.removePrepareMode(item) }
    }

    private fun observe() {
        viewModel.getRecipeWithIngredientsAndPrepareMode(args.idRecipe)
            .observe(viewLifecycleOwner) {
                when (it) {
                    ItemListState.Loading -> {
                        binding.pbLoading.isVisible = true
                        binding.rvConcat.isVisible = false
                    }
                    is ItemListState.Error -> {
                        binding.pbLoading.isVisible = false
                        binding.rvConcat.isVisible = true
                        Snackbar.make(binding.root, "Erro ao carregar detalhes.", Snackbar.LENGTH_LONG).show()
                    }
                    is ItemListState.Success -> {
                        binding.pbLoading.isVisible = false
                        binding.rvConcat.isVisible = true
                        recipe = it.recipe
                        (activity as? AppCompatActivity)?.supportActionBar?.title = recipe?.name
                        binding.ivRecipeImageDetail.load(recipe?.image)
                        binding.tvRecipeCategory.text = recipe?.category
                        ingredientsAdapter.submitList(it.ingredients)
                        prepareModeAdapter.submitList(it.prepareMode)
                    }
                }
            }
        viewModel.allCategories.observe(viewLifecycleOwner) {}
    }

    private fun setupAdapter() {
        val ingredientsHeader = HeaderAdapter(getString(R.string.label_ingredients)) { showDialogNewIngredient() }
        val prepareHeader = HeaderAdapter(getString(R.string.label_prepare_mode)) { showDialogNewPrepareMode() }
        binding.rvConcat.adapter = ConcatAdapter(ingredientsHeader, ingredientsAdapter, prepareHeader, prepareModeAdapter)
    }

    private fun showDialogNewIngredient() {
        typeInsert = "INGREDIENT"
        itemToEdit = null
        DialogEditTextFragment.show(
            title = getString(R.string.label_new_ingredient),
            placeHolderText = getString(R.string.label_item_description),
            requestKey = INSERT_ITEM_KEY,
            fragmentManager = parentFragmentManager
        )
    }

    private fun showDialogNewPrepareMode() {
        typeInsert = "PREPARE_MODE"
        itemToEdit = null
        DialogEditTextFragment.show(
            title = getString(R.string.label_new_prepare_mode),
            placeHolderText = getString(R.string.label_item_description),
            requestKey = INSERT_ITEM_KEY,
            fragmentManager = parentFragmentManager
        )
    }
}
