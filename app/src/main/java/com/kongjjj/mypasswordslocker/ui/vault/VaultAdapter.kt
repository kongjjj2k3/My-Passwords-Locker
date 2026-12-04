package com.kongjjj.mypasswordslocker.ui.vault

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kongjjj.mypasswordslocker.R
import com.kongjjj.mypasswordslocker.databinding.ItemVaultEntryBinding
import com.kongjjj.mypasswordslocker.model.CategoryItem
import com.kongjjj.mypasswordslocker.model.VaultItem

class VaultAdapter(
    private val onItemClick: (VaultItem) -> Unit,
    private val onFavoriteClick: (VaultItem) -> Unit,
    private val onCopyPasswordClick: (String) -> Unit,
    private val onCopyUsernameClick: (String) -> Unit
) : ListAdapter<VaultItem, VaultAdapter.VaultViewHolder>(DiffCallback) {

    private val visiblePasswordIds = mutableSetOf<Long>()
    private var categoryMap: Map<String, CategoryItem> = emptyMap()

    fun updateCategories(categories: List<CategoryItem>) {
        categoryMap = categories.associateBy { it.name.lowercase() }
        if (itemCount > 0) {
            notifyItemRangeChanged(0, itemCount)
        }
    }

    inner class VaultViewHolder(val binding: ItemVaultEntryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: VaultItem) {
            binding.tvTitle.text = item.title
            binding.tvCategoryName.text = CategoryItem.getLocalizedDefaultCategoryName(binding.root.context, item.categoryName)

            // Bind Card Background Color
            try {
                if (item.colorHex.isNotBlank() && item.colorHex != "#FFFFFF") {
                    binding.cardView.setCardBackgroundColor(item.colorHex.toColorInt())
                } else {
                    binding.cardView.setCardBackgroundColor(Color.WHITE)
                }
            } catch (_: Exception) {
                binding.cardView.setCardBackgroundColor(Color.WHITE)
            }

            val catItem = categoryMap[item.categoryName.lowercase()]
            val emojiText = catItem?.emojiText ?: "📁"

            binding.ivCategoryIcon.visibility = View.GONE
            binding.tvCategoryEmoji.visibility = View.VISIBLE
            binding.tvCategoryEmoji.text = emojiText

            catItem?.let { cat ->
                try {
                    val circleDrawable = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(cat.colorHex.toColorInt())
                        if (cat.colorHex.equals("#FFFFFF", ignoreCase = true)) {
                            setStroke(2, 0xFFCCCCCC.toInt())
                        }
                    }
                    binding.layoutCategoryIcon.background = circleDrawable
                } catch (_: Exception) {
                }
            }

            if (item.username.isNotBlank()) {
                binding.tvUsername.text = item.username
                binding.tvUsername.visibility = View.VISIBLE
                binding.btnCopyUsername.visibility = View.VISIBLE
            } else if (item.website.isNotBlank()) {
                binding.tvUsername.text = item.website
                binding.tvUsername.visibility = View.VISIBLE
                binding.btnCopyUsername.visibility = View.GONE
            } else {
                binding.tvUsername.visibility = View.GONE
                binding.btnCopyUsername.visibility = View.GONE
            }

            // Password Mask / Unmask Toggle
            val isPasswordVisible = visiblePasswordIds.contains(item.id)
            if (isPasswordVisible) {
                binding.tvPassword.text = item.password
                binding.btnTogglePassword.setImageResource(R.drawable.ic_visibility_off)
            } else {
                binding.tvPassword.text = "••••••••"
                binding.btnTogglePassword.setImageResource(R.drawable.ic_visibility)
            }

            // Favorite Star Icon
            if (item.isFavorite) {
                binding.btnFavorite.setImageResource(R.drawable.ic_star_filled)
            } else {
                binding.btnFavorite.setImageResource(R.drawable.ic_star_outline)
            }

            // Click Listeners
            binding.root.setOnClickListener {
                onItemClick(item)
            }

            binding.btnFavorite.setOnClickListener {
                onFavoriteClick(item)
            }

            binding.btnCopyUsername.setOnClickListener {
                if (item.username.isNotBlank()) {
                    onCopyUsernameClick(item.username)
                }
            }

            binding.btnTogglePassword.setOnClickListener {
                if (visiblePasswordIds.contains(item.id)) {
                    visiblePasswordIds.remove(item.id)
                } else {
                    visiblePasswordIds.add(item.id)
                }
                notifyItemChanged(bindingAdapterPosition)
            }

            binding.btnCopyPassword.setOnClickListener {
                onCopyPasswordClick(item.password)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VaultViewHolder {
        val binding = ItemVaultEntryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VaultViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VaultViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    object DiffCallback : DiffUtil.ItemCallback<VaultItem>() {
        override fun areItemsTheSame(oldItem: VaultItem, newItem: VaultItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: VaultItem, newItem: VaultItem): Boolean {
            return oldItem == newItem
        }
    }
}
