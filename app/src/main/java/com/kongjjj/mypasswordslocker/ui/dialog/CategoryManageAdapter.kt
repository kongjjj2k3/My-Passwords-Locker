package com.kongjjj.mypasswordslocker.ui.dialog

import android.annotation.SuppressLint
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kongjjj.mypasswordslocker.R
import com.kongjjj.mypasswordslocker.databinding.ItemCategoryManageBinding
import com.kongjjj.mypasswordslocker.model.CategoryItem
import java.util.Collections

class CategoryManageAdapter(
    private val onEditClick: (CategoryItem) -> Unit,
    private val onDeleteClick: (CategoryItem) -> Unit,
    private val onStartDrag: (RecyclerView.ViewHolder) -> Unit
) : ListAdapter<CategoryItem, CategoryManageAdapter.CategoryManageViewHolder>(DiffCallback) {

    private val displayList = mutableListOf<CategoryItem>()

    override fun submitList(list: List<CategoryItem>?) {
        displayList.clear()
        if (list != null) {
            displayList.addAll(list)
        }
        super.submitList(list)
    }

    override fun getItemCount(): Int = displayList.size

    fun moveItem(fromPosition: Int, toPosition: Int) {
        if (fromPosition in displayList.indices && toPosition in displayList.indices) {
            Collections.swap(displayList, fromPosition, toPosition)
            notifyItemMoved(fromPosition, toPosition)
        }
    }

    fun getFinalOrderedList(): List<CategoryItem> {
        return displayList.toList()
    }

    inner class CategoryManageViewHolder(val binding: ItemCategoryManageBinding) :
        RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("ClickableViewAccessibility")
        fun bind(item: CategoryItem) {
            binding.tvManageCategoryName.text = item.getLocalizedName(binding.root.context)

            binding.ivManageCategoryIcon.visibility = View.GONE
            binding.tvCategoryEmoji.visibility = View.VISIBLE
            binding.tvCategoryEmoji.text = item.emojiText

            try {
                val circleDrawable = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(item.colorHex.toColorInt())
                    if (item.colorHex.equals("#FFFFFF", ignoreCase = true)) {
                        setStroke(2, 0xFFCCCCCC.toInt())
                    }
                }
                binding.layoutManageIcon.background = circleDrawable
            } catch (_: Exception) {
            }

            binding.tvCategoryType.text = binding.root.context.getString(R.string.contains_records_format, item.itemCount)
            binding.btnDeleteCategoryItem.visibility = View.VISIBLE

            binding.btnEditCategoryItem.setOnClickListener {
                onEditClick(item)
            }

            binding.btnDeleteCategoryItem.setOnClickListener {
                onDeleteClick(item)
            }

            binding.btnDragHandle.setOnTouchListener { _, event ->
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    onStartDrag(this)
                }
                false
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryManageViewHolder {
        val binding = ItemCategoryManageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CategoryManageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryManageViewHolder, position: Int) {
        if (position in displayList.indices) {
            holder.bind(displayList[position])
        }
    }

    object DiffCallback : DiffUtil.ItemCallback<CategoryItem>() {
        override fun areItemsTheSame(oldItem: CategoryItem, newItem: CategoryItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: CategoryItem, newItem: CategoryItem): Boolean {
            return oldItem == newItem
        }
    }
}
