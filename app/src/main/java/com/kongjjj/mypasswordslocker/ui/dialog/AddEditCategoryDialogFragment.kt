package com.kongjjj.mypasswordslocker.ui.dialog

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.graphics.toColorInt
import androidx.fragment.app.DialogFragment
import com.google.android.material.chip.Chip
import com.kongjjj.mypasswordslocker.R
import com.kongjjj.mypasswordslocker.databinding.DialogAddEditCategoryBinding
import com.kongjjj.mypasswordslocker.model.CategoryItem

class AddEditCategoryDialogFragment : DialogFragment() {

    private var _binding: DialogAddEditCategoryBinding? = null
    private val binding get() = _binding!!

    private var existingCategory: CategoryItem? = null
    var onSaveListener: ((CategoryItem) -> Unit)? = null
    var onDeleteListener: ((Long) -> Unit)? = null

    companion object {
        private const val ARG_CAT = "arg_category_item"

        fun newInstance(categoryItem: CategoryItem? = null): AddEditCategoryDialogFragment {
            val fragment = AddEditCategoryDialogFragment()
            if (categoryItem != null) {
                val args = Bundle()
                args.putSerializable(ARG_CAT, categoryItem)
                fragment.arguments = args
            }
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        existingCategory = arguments?.getSerializable(ARG_CAT) as? CategoryItem
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddEditCategoryBinding.inflate(inflater, container, false)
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

        setupIconPicker()
        setupColorPicker()

        existingCategory?.let { item ->
            binding.tvCategoryDialogTitle.text = "編輯自訂分類"
            binding.etCategoryName.setText(item.name)

            if (!item.isSystem) {
                binding.btnDeleteCategory.visibility = View.VISIBLE
            }
        }

        binding.btnSaveCategory.setOnClickListener {
            val name = binding.etCategoryName.text.toString().trim()
            if (name.isBlank()) {
                binding.tilCategoryName.error = "請輸入分類名稱"
                return@setOnClickListener
            }

            val selectedIconIndex = binding.chipGroupIcons.checkedChipId
            val selectedColorIndex = binding.chipGroupColors.checkedChipId

            val iconName = if (selectedIconIndex in CategoryItem.AVAILABLE_ICONS.indices) {
                CategoryItem.AVAILABLE_ICONS[selectedIconIndex]
            } else {
                existingCategory?.iconName ?: "ic_category_other"
            }

            val colorHex = if (selectedColorIndex in CategoryItem.AVAILABLE_COLORS.indices) {
                CategoryItem.AVAILABLE_COLORS[selectedColorIndex]
            } else {
                existingCategory?.colorHex ?: "#78909C"
            }

            val newItem = (existingCategory ?: CategoryItem(name = name)).copy(
                name = name,
                iconName = iconName,
                colorHex = colorHex
            )

            onSaveListener?.invoke(newItem)
            dismiss()
        }

        binding.btnCancelCategory.setOnClickListener {
            dismiss()
        }

        binding.btnDeleteCategory.setOnClickListener {
            existingCategory?.let { item ->
                if (!item.isSystem) {
                    onDeleteListener?.invoke(item.id)
                    Toast.makeText(requireContext(), "已刪除自訂分類", Toast.LENGTH_SHORT).show()
                    dismiss()
                }
            }
        }
    }

    private fun setupIconPicker() {
        binding.chipGroupIcons.removeAllViews()
        CategoryItem.AVAILABLE_ICONS.forEachIndexed { index, iconName ->
            val chip = Chip(requireContext()).apply {
                id = index
                isCheckable = true
                setChipIconResource(CategoryItem.getIconDrawableByName(iconName))
                isChecked = (existingCategory?.iconName == iconName) || (existingCategory == null && index == 0)
            }
            binding.chipGroupIcons.addView(chip)
        }
    }

    private fun setupColorPicker() {
        binding.chipGroupColors.removeAllViews()
        CategoryItem.AVAILABLE_COLORS.forEachIndexed { index, colorHex ->
            val chip = Chip(requireContext()).apply {
                id = index
                isCheckable = true
                text = "  "
                chipIcon = null
                val drawable = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(colorHex.toColorInt())
                }
                chipIcon = drawable
                isChipIconVisible = true
                isChecked = (existingCategory?.colorHex == colorHex) || (existingCategory == null && index == 0)
            }
            binding.chipGroupColors.addView(chip)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
