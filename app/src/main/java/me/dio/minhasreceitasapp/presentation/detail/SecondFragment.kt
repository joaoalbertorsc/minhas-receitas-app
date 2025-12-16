package me.dio.minhasreceitasapp.presentation.detail

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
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
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.ConcatAdapter
import coil.load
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
    private var isEditingRecipeName = false
    private var itemToEdit: ItemListModel? = null
    private var recipe: RecipeDomain? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
                requireContext().contentResolver.takePersistableUriPermission(uri, flag)
                recipe?.let {
                    viewModel.updateRecipeImage(it, uri)
                }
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
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showEditOptionsDialog() {
        val options = arrayOf("Alterar nome", "Alterar imagem")
        AlertDialog.Builder(requireContext())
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
            isEditingRecipeName = true
            DialogEditTextFragment.show(
                title = getString(R.string.label_recipe_name),
                placeHolderText = getString(R.string.label_recipe_name),
                value = it.name,
                fragmentManager = parentFragmentManager
            )
        }
    }

    private fun setupListeners() {
        setFragmentResultListener(DialogEditTextFragment.FRAGMENT_RESULT) { _, bundle ->
            val name = bundle.getString(DialogEditTextFragment.EDIT_TEXT_VALUE) ?: ""

            if (isEditingRecipeName) {
                recipe?.let { viewModel.updateRecipeName(it, name) }
                isEditingRecipeName = false
            } else if (itemToEdit != null) {
                if (typeInsert == "INGREDIENT") {
                    viewModel.updateIngredient(itemToEdit!!.copy(name = name))
                } else {
                    viewModel.updatePrepareMode(itemToEdit!!.copy(name = name))
                }
                itemToEdit = null
            } else {
                viewModel.insertIngredientsOrPrepareMode(
                    typeInsert = typeInsert,
                    name = name,
                    idRecipe = args.idRecipe
                )
            }
        }

        ingredientsAdapter.edit = { item ->
            showDialogEditIngredient(item)
        }

        ingredientsAdapter.remove = { item ->
            viewModel.removeIngredient(item)
        }

        prepareModeAdapter.edit = { item ->
            showDialogEditPrepareMode(item)
        }

        prepareModeAdapter.remove = { item ->
            viewModel.removePrepareMode(item)
        }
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
                        Snackbar.make(binding.root, "Ocorreu um erro ao carregar os detalhes.", Snackbar.LENGTH_LONG).show()
                    }

                    is ItemListState.Success -> {
                        binding.pbLoading.isVisible = false
                        binding.rvConcat.isVisible = true

                        recipe = it.recipe
                        (activity as? AppCompatActivity)?.supportActionBar?.title = recipe?.name
                        binding.ivRecipeImageDetail.load(recipe?.image)

                        ingredientsAdapter.submitList(it.ingredients)
                        prepareModeAdapter.submitList(it.prepareMode)
                    }
                }
            }
    }

    private fun setupAdapter() {
        val ingredientsHeaderAdapter = HeaderAdapter(getString(R.string.label_ingredients)) { showDialogNewIngredient() }
        val prepareModeHeaderAdapter = HeaderAdapter(getString(R.string.label_prepare_mode)) { showDialogNewPrepareMode() }
        binding.rvConcat.adapter = ConcatAdapter(ingredientsHeaderAdapter, ingredientsAdapter, prepareModeHeaderAdapter, prepareModeAdapter)
    }

    private fun showDialogNewIngredient() {
        typeInsert = "INGREDIENT"
        DialogEditTextFragment.show(
            title = getString(R.string.label_new_ingredient),
            placeHolderText = getString(R.string.label_item_description),
            fragmentManager = parentFragmentManager
        )
    }

    private fun showDialogEditIngredient(item: ItemListModel) {
        itemToEdit = item
        typeInsert = "INGREDIENT"
        DialogEditTextFragment.show(
            title = getString(R.string.label_edit_ingredient),
            placeHolderText = getString(R.string.label_item_description),
            value = item.name,
            fragmentManager = parentFragmentManager
        )
    }


    private fun showDialogNewPrepareMode() {
        typeInsert = "PREPARE_MODE"
        DialogEditTextFragment.show(
            title = getString(R.string.label_new_prepare_mode),
            placeHolderText = getString(R.string.label_item_description),
            fragmentManager = parentFragmentManager
        )
    }

    private fun showDialogEditPrepareMode(item: ItemListModel) {
        itemToEdit = item
        typeInsert = "PREPARE_MODE"
        DialogEditTextFragment.show(
            title = getString(R.string.label_edit_prepare_mode),
            placeHolderText = getString(R.string.label_item_description),
            value = item.name,
            fragmentManager = parentFragmentManager
        )
    }
}
