package com.kongjjj.mypasswordslocker.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kongjjj.mypasswordslocker.databinding.DialogManageCategoriesBinding
import com.kongjjj.mypasswordslocker.ui.viewmodel.VaultViewModel
import kotlinx.coroutines.launch

class ManageCategoriesDialogFragment : DialogFragment() {

    private var _binding: DialogManageCategoriesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VaultViewModel by activityViewModels()
    private lateinit var adapter: CategoryManageAdapter
    private lateinit var itemTouchHelper: ItemTouchHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogManageCategoriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            val displayMetrics = resources.displayMetrics
            val height = (displayMetrics.heightPixels * 0.82).toInt()
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                height
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CategoryManageAdapter(
            onEditClick = { category ->
                val dialog = AddEditCategoryDialogFragment.newInstance(category)
                dialog.onSaveListener = { updated ->
                    viewModel.saveCategory(updated)
                }
                dialog.onDeleteListener = { id ->
                    viewModel.deleteCategory(id)
                }
                dialog.show(childFragmentManager, "AddEditCatDialog")
            },
            onDeleteClick = { category ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("刪除分類")
                    .setMessage("確定要刪除「${category.name}」分類嗎？")
                    .setNegativeButton("取消", null)
                    .setPositiveButton("刪除") { _, _ ->
                        viewModel.deleteCategory(category.id)
                    }
                    .show()
            },
            onStartDrag = { viewHolder ->
                itemTouchHelper.startDrag(viewHolder)
            }
        )

        binding.rvManageCategories.layoutManager = LinearLayoutManager(requireContext())
        binding.rvManageCategories.adapter = adapter

        // Setup ItemTouchHelper for Drag and Drop Reordering
        itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val fromPos = viewHolder.bindingAdapterPosition
                val toPos = target.bindingAdapterPosition
                if (fromPos != RecyclerView.NO_POSITION && toPos != RecyclerView.NO_POSITION) {
                    adapter.moveItem(fromPos, toPos)
                    return true
                }
                return false
            }

            override fun clearView(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ) {
                super.clearView(recyclerView, viewHolder)
                // Save final custom order to Room DB ONLY when finger is released!
                val finalOrderList = adapter.getFinalOrderedList()
                if (finalOrderList.isNotEmpty()) {
                    viewModel.saveCategoryOrders(finalOrderList)
                }
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}
        })

        itemTouchHelper.attachToRecyclerView(binding.rvManageCategories)

        binding.btnAddCategory.setOnClickListener {
            val dialog = AddEditCategoryDialogFragment.newInstance(null)
            dialog.onSaveListener = { newCat ->
                viewModel.saveCategory(newCat)
            }
            dialog.show(childFragmentManager, "AddCatDialog")
        }

        binding.btnCloseManageCategories.setOnClickListener {
            dismiss()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.categories.collect { list ->
                    // Exclude "ALL" from manage list
                    adapter.submitList(list.filter { it.id != -1L })
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
