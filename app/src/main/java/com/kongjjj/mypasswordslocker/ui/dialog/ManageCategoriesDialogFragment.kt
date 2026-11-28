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
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kongjjj.mypasswordslocker.databinding.DialogManageCategoriesBinding
import com.kongjjj.mypasswordslocker.ui.viewmodel.VaultViewModel
import kotlinx.coroutines.launch

class ManageCategoriesDialogFragment : DialogFragment() {

    private var _binding: DialogManageCategoriesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VaultViewModel by activityViewModels()
    private lateinit var adapter: CategoryManageAdapter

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
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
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
            }
        )

        binding.rvManageCategories.layoutManager = LinearLayoutManager(requireContext())
        binding.rvManageCategories.adapter = adapter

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
