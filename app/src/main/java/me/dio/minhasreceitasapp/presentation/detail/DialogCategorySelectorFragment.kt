package me.dio.minhasreceitasapp.presentation.detail

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import me.dio.minhasreceitasapp.databinding.DialogCategorySelectorBinding
import me.dio.minhasreceitasapp.presentation.detail.adapter.CategorySelectionAdapter

class DialogCategorySelectorFragment : DialogFragment() {

    private var _binding: DialogCategorySelectorBinding? = null
    private val binding get() = _binding!!
    
    private val adapter by lazy { CategorySelectionAdapter() }

    private val viewModel: ItemListViewModel by viewModels(
        ownerProducer = { requireParentFragment() },
        factoryProducer = { ItemListViewModel.Factory() }
    )

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogCategorySelectorBinding.inflate(requireActivity().layoutInflater)
        
        setupRecyclerView()
        setupObservers()
        setupListeners()

        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .create()
    }

    private fun setupObservers() {
        viewModel.allCategories.observe(this) { categories ->
            adapter.submitList(categories)
        }
    }

    private fun setupRecyclerView() {
        binding.rvCategories.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCategories.adapter = adapter
        
        adapter.click = { category ->
            setFragmentResult(SELECT_CATEGORY_RESULT, bundleOf(SELECTED_CATEGORY to category))
            dismiss()
        }
    }

    private fun setupListeners() {
        binding.btnAddCategory.setOnClickListener {
            val newCat = binding.etNewCategory.text.toString().trim()
            if (newCat.isNotEmpty()) {
                setFragmentResult(SELECT_CATEGORY_RESULT, bundleOf(SELECTED_CATEGORY to newCat))
                
                binding.etNewCategory.setText("")
                
                Snackbar.make(binding.root, "Categoria \"$newCat\" criada com sucesso!", Snackbar.LENGTH_SHORT).show()
            }
        }

        binding.btnClose.setOnClickListener {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val SELECT_CATEGORY_RESULT = "SELECT_CATEGORY_RESULT"
        const val SELECTED_CATEGORY = "SELECTED_CATEGORY"

        fun show(fragmentManager: FragmentManager) {
            DialogCategorySelectorFragment().show(fragmentManager, "DialogCategorySelectorFragment")
        }
    }
}
