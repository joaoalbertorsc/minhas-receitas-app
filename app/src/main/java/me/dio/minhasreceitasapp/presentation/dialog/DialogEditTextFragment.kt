package me.dio.minhasreceitasapp.presentation.dialog

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.view.WindowManager
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.setFragmentResult
import me.dio.minhasreceitasapp.databinding.FragmentDialogEditTextBinding

class DialogEditTextFragment : DialogFragment() {

    private lateinit var binding: FragmentDialogEditTextBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val titleText = arguments?.getString(TITLE_TEXT) ?: ""
        val placeholderText = arguments?.getString(PLACEHOLDER_TEXT) ?: ""
        val value = arguments?.getString(EDIT_TEXT_VALUE)
        val requestKey = arguments?.getString(REQUEST_KEY) ?: FRAGMENT_RESULT

        binding = FragmentDialogEditTextBinding.inflate(requireActivity().layoutInflater).apply {
            etEditText.hint = placeholderText
            tvTitle.text = titleText
            etEditText.setText(value)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setPositiveButton("Confirmar") { _, _ ->
                setFragmentResult(
                    requestKey, bundleOf(
                        EDIT_TEXT_VALUE to binding.etEditText.text.toString()
                    )
                )
            }
            .setNegativeButton("Cancelar") { _, _ ->
                dismiss()
            }.create()

        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
        return dialog
    }

    companion object {
        const val TITLE_TEXT = "TITLE_TEXT"
        const val PLACEHOLDER_TEXT = "PLACEHOLDER_TEXT"
        const val FRAGMENT_RESULT = "FRAGMENT_RESULT"
        const val EDIT_TEXT_VALUE = "EDIT_TEXT_VALUE"
        const val REQUEST_KEY = "REQUEST_KEY"

        fun show(
            title: String,
            placeHolderText: String,
            value: String? = null,
            requestKey: String = FRAGMENT_RESULT,
            fragmentManager: FragmentManager,
            tag: String = DialogEditTextFragment::class.simpleName.toString()
        ) {
            DialogEditTextFragment().apply {
                arguments = bundleOf(
                    TITLE_TEXT to title,
                    PLACEHOLDER_TEXT to placeHolderText,
                    EDIT_TEXT_VALUE to value,
                    REQUEST_KEY to requestKey
                )
            }.show(fragmentManager, tag)
        }
    }
}
