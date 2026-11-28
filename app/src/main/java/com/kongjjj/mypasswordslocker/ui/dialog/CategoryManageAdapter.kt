package com.kongjjj.mypasswordslocker.ui.dialog

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kongjjj.mypasswordslocker.databinding.ItemCategoryManageBinding
import com.kongjjj.mypasswordslocker.model.CategoryItem

class CategoryManageAdapter(
    private val onEditClick: (CategoryItem) -> Unit,
    private val onDeleteClick: (CategoryItem) -> Unit
) : ListAdapter<CategoryItem, CategoryManageAdapter.CategoryManageViewHolder>(DiffCallback) {

    inner class CategoryManageViewHolder(val binding: ItemCategoryManageBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CategoryItem) {
            binding.tvManageCategoryName.text = item.name
            binding.ivManageCategoryIcon.setImageResource(item.iconRes)

            try {
                val circleDrawable = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(item.colorHex.toColorInt())
                }
                binding.layoutManageIcon.background = circleDrawable
            } catch (_: Exception) {
            }

            if (item.isSystem) {
                binding.tvCategoryType.text = "系統預設 (${item.itemCount})"
                binding.btnDeleteCategoryItem.visibility = View.GONE
            } else {
                binding.tvCategoryType.text = "自訂分類 (${item.itemCount})"
                binding.btnDeleteCategoryItem.visibility = View.VISIBLE
            }

            binding.btnEditCategoryItem.setOnClickListener {
                onEditClick(item)
            }

            binding.btnDeleteCategoryItem.setOnClickListener {
                onDeleteClick(item)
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
        holder.bind(getItem(position))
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
