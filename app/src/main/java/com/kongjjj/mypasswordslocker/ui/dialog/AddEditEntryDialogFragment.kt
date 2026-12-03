package com.kongjjj.mypasswordslocker.ui.dialog

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.graphics.toColorInt
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kongjjj.mypasswordslocker.R
import com.kongjjj.mypasswordslocker.databinding.DialogAddEditEntryBinding
import com.kongjjj.mypasswordslocker.model.VaultItem
import com.kongjjj.mypasswordslocker.ui.viewmodel.VaultViewModel
import com.kongjjj.mypasswordslocker.utils.PasswordGenerator

class AddEditEntryDialogFragment : DialogFragment() {

    private var _binding: DialogAddEditEntryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VaultViewModel by activityViewModels()

    private var existingItem: VaultItem? = null
    var onSaveListener: ((VaultItem) -> Unit)? = null
    var onDeleteListener: ((Long) -> Unit)? = null

    companion object {
        private const val ARG_VAULT_ITEM = "arg_vault_item"

        val CARD_COLORS = listOf(
            "#FFFFFF", // 白色預設
            "#FFF9C4", // 淺黃
            "#E1F5FE", // 淺藍
            "#E8F5E9", // 淺綠
            "#F3E5F5", // 淺紫
            "#FFE0B2", // 淺橘
            "#FFEBEE"  // 淺粉紅
        )

        fun newInstance(vaultItem: VaultItem? = null): AddEditEntryDialogFragment {
            val fragment = AddEditEntryDialogFragment()
            if (vaultItem != null) {
                val args = Bundle()
                args.putSerializable(ARG_VAULT_ITEM, vaultItem)
                fragment.arguments = args
            }
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        existingItem = arguments?.getSerializable(ARG_VAULT_ITEM) as? VaultItem
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddEditEntryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCardColorPicker()

        // Setup Category Spinner with dynamic category names from ViewModel
        val availableCategories = viewModel.categories.value.filter { it.id != -1L }
        val categoryDisplayNames = availableCategories.map { it.getLocalizedName(requireContext()) }

        val adapter = ArrayAdapter(
            requireContext(),
            R.layout.item_spinner_category,
            categoryDisplayNames
        )
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
        binding.spinnerCategory.adapter = adapter

        // Populate fields if editing
        existingItem?.let { item ->
            binding.tvDialogTitle.text = getString(R.string.edit_password)
            binding.etTitle.setText(item.title)
            binding.etUsername.setText(item.username)
            binding.etPassword.setText(item.password)
            binding.etWebsite.setText(item.website)
            binding.etNotes.setText(item.notes)

            val categoryIndex = availableCategories.indexOfFirst { it.name.equals(item.categoryName, ignoreCase = true) }
            if (categoryIndex >= 0) {
                binding.spinnerCategory.setSelection(categoryIndex)
            }

            binding.btnDelete.visibility = View.VISIBLE
        }

        binding.btnGeneratePassword.setOnClickListener {
            val generated = PasswordGenerator.generate(16)
            binding.etPassword.setText(generated)
            Toast.makeText(requireContext(), getString(R.string.generated_16_pass), Toast.LENGTH_SHORT).show()
        }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val website = binding.etWebsite.text.toString().trim()
            val notes = binding.etNotes.text.toString().trim()

            val selectedCategoryName = if (availableCategories.isNotEmpty() && binding.spinnerCategory.selectedItemPosition in availableCategories.indices) {
                availableCategories[binding.spinnerCategory.selectedItemPosition].name
            } else {
                "其他"
            }

            val checkedColorIndex = binding.chipGroupCardColors.checkedChipId
            val selectedColorHex = if (checkedColorIndex in CARD_COLORS.indices) {
                CARD_COLORS[checkedColorIndex]
            } else {
                existingItem?.colorHex ?: "#FFFFFF"
            }

            if (title.isBlank()) {
                binding.tilTitle.error = getString(R.string.title_or_service)
                return@setOnClickListener
            }

            val newItem = (existingItem ?: VaultItem(title = title)).copy(
                title = title,
                categoryName = selectedCategoryName,
                username = username,
                password = password,
                website = website,
                notes = notes,
                colorHex = selectedColorHex,
                updatedAt = System.currentTimeMillis()
            )

            onSaveListener?.invoke(newItem)
            dismiss()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        binding.btnDelete.setOnClickListener {
            existingItem?.let { item ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.delete_confirm_title)
                    .setMessage(getString(R.string.delete_confirm_msg, item.title))
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.delete) { _, _ ->
                        onDeleteListener?.invoke(item.id)
                        dismiss()
                    }
                    .show()
            }
        }
    }

    private fun setupCardColorPicker() {
        binding.chipGroupCardColors.removeAllViews()
        CARD_COLORS.forEachIndexed { index, colorHex ->
            val chip = Chip(requireContext()).apply {
                id = index
                isCheckable = true
                text = "  "
                chipIcon = null
                val drawable = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(colorHex.toColorInt())
                    setStroke(1, 0xFFCCCCCC.toInt())
                }
                chipIcon = drawable
                isChipIconVisible = true
                isChecked = (existingItem?.colorHex == colorHex) || (existingItem == null && index == 0)
            }
            binding.chipGroupCardColors.addView(chip)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
