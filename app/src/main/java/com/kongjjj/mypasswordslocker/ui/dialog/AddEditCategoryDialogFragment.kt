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

        setupEmojiPicker()
        setupColorPicker()

        existingCategory?.let { item ->
            binding.tvCategoryDialogTitle.text = "編輯分類"
            binding.etCategoryName.setText(item.name)
            binding.etCustomEmoji.setText(item.emojiText)
            binding.btnDeleteCategory.visibility = View.VISIBLE
        }

        binding.btnSaveCategory.setOnClickListener {
            val name = binding.etCategoryName.text.toString().trim()
            if (name.isBlank()) {
                binding.tilCategoryName.error = "請輸入分類名稱"
                return@setOnClickListener
            }

            val customEmoji = binding.etCustomEmoji.text?.toString()?.trim() ?: ""
            val iconName = if (customEmoji.isNotBlank()) {
                "emoji:$customEmoji"
            } else {
                existingCategory?.iconName ?: "emoji:📁"
            }

            val selectedColorIndex = binding.chipGroupColors.checkedChipId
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
                onDeleteListener?.invoke(item.id)
                Toast.makeText(requireContext(), "已刪除分類", Toast.LENGTH_SHORT).show()
                dismiss()
            }
        }
    }

    private fun setupEmojiPicker() {
        binding.chipGroupEmojis.removeAllViews()
        CategoryItem.DEFAULT_EMOJIS.forEach { emoji ->
            val chip = Chip(requireContext()).apply {
                text = emoji
                isCheckable = true
                isChecked = (existingCategory?.emojiText == emoji)
                setOnClickListener {
                    binding.etCustomEmoji.setText(emoji)
                }
            }
            binding.chipGroupEmojis.addView(chip)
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
                    if (colorHex.equals("#FFFFFF", ignoreCase = true)) {
                        setStroke(2, 0xFFCCCCCC.toInt())
                    }
                }
                chipIcon = drawable
                isChipIconVisible = true
                isChecked = (existingCategory?.colorHex.equals(colorHex, ignoreCase = true)) || (existingCategory == null && index == 0)
            }
            binding.chipGroupColors.addView(chip)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
