package com.kongjjj.mypasswordslocker.ui.vault

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.kongjjj.mypasswordslocker.R
import com.kongjjj.mypasswordslocker.databinding.FragmentVaultBinding
import com.kongjjj.mypasswordslocker.model.VaultItem
import com.kongjjj.mypasswordslocker.ui.dialog.AddEditEntryDialogFragment
import com.kongjjj.mypasswordslocker.ui.dialog.ChangeMasterPasswordDialogFragment
import com.kongjjj.mypasswordslocker.ui.dialog.ManageCategoriesDialogFragment
import com.kongjjj.mypasswordslocker.ui.dialog.PasswordGeneratorDialogFragment
import com.kongjjj.mypasswordslocker.ui.dialog.SettingsDialogFragment
import com.kongjjj.mypasswordslocker.ui.viewmodel.SortOption
import com.kongjjj.mypasswordslocker.ui.viewmodel.VaultViewModel
import com.kongjjj.mypasswordslocker.utils.ClipboardHelper
import kotlinx.coroutines.launch

class VaultFragment : Fragment() {

    private var _binding: FragmentVaultBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VaultViewModel by activityViewModels()
    private lateinit var adapter: VaultAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVaultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupActionButtons()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = VaultAdapter(
            onItemClick = { item ->
                val dialog = AddEditEntryDialogFragment.newInstance(item)
                dialog.onSaveListener = { updatedItem ->
                    viewModel.saveVaultItem(updatedItem)
                }
                dialog.onDeleteListener = { id ->
                    viewModel.deleteVaultItem(id)
                }
                dialog.show(childFragmentManager, "AddEditDialog")
            },
            onFavoriteClick = { item ->
                viewModel.toggleFavorite(item)
            },
            onCopyPasswordClick = { password ->
                ClipboardHelper.copyToClipboard(requireContext(), "密碼", password)
            },
            onCopyUsernameClick = { username ->
                ClipboardHelper.copyToClipboard(requireContext(), "帳號", username)
            }
        )

        binding.rvVaultEntries.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVaultEntries.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.doAfterTextChanged { text ->
            viewModel.setSearchQuery(text?.toString() ?: "")
        }
    }

    private fun setupActionButtons() {
        binding.fabAdd.setOnClickListener {
            val dialog = AddEditEntryDialogFragment.newInstance(null)
            dialog.onSaveListener = { item ->
                viewModel.saveVaultItem(item)
            }
            dialog.show(childFragmentManager, "AddDialog")
        }

        binding.btnGenerator.setOnClickListener {
            val dialog = PasswordGeneratorDialogFragment()
            dialog.onUsePasswordListener = { pass ->
                val addDialog = AddEditEntryDialogFragment.newInstance(VaultItem(title = "", password = pass))
                addDialog.onSaveListener = { item ->
                    viewModel.saveVaultItem(item)
                }
                addDialog.show(childFragmentManager, "AddDialog")
            }
            dialog.show(childFragmentManager, "GeneratorDialog")
        }

        binding.btnSort.setOnClickListener { anchor ->
            val popup = PopupMenu(requireContext(), anchor)
            popup.menu.add(0, 1, 0, "依標題 (A-Z)")
            popup.menu.add(0, 2, 1, "依標題 (Z-A)")
            popup.menu.add(0, 3, 2, "依最近修改")
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> viewModel.setSortOption(SortOption.TITLE_ASC)
                    2 -> viewModel.setSortOption(SortOption.TITLE_DESC)
                    3 -> viewModel.setSortOption(SortOption.RECENT)
                }
                true
            }
            popup.show()
        }

        binding.btnMoreMenu.setOnClickListener { anchor ->
            val popup = PopupMenu(requireContext(), anchor)
            popup.menu.add(0, 1, 0, "設置")
            popup.menu.add(0, 2, 1, "分類管理")
            popup.menu.add(0, 3, 2, "修改主密碼")
            popup.menu.add(0, 4, 3, "立即上鎖密碼庫")
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> {
                        val dialog = SettingsDialogFragment()
                        dialog.show(childFragmentManager, "SettingsDialog")
                    }
                    2 -> {
                        val dialog = ManageCategoriesDialogFragment()
                        dialog.show(childFragmentManager, "ManageCatDialog")
                    }
                    3 -> {
                        val dialog = ChangeMasterPasswordDialogFragment()
                        dialog.show(childFragmentManager, "ChangePassDialog")
                    }
                    4 -> {
                        viewModel.lockVault()
                        findNavController().navigate(R.id.action_vaultFragment_to_loginFragment)
                    }
                }
                true
            }
            popup.show()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.categories.collect { categories ->
                        adapter.updateCategories(categories)

                        binding.chipGroupCategories.removeAllViews()
                        categories.forEach { category ->
                            val chip = Chip(requireContext()).apply {
                                text = "${category.emojiText} ${category.name} (${category.itemCount})"
                                isCheckable = true
                                isChecked = category.name.equals(viewModel.selectedCategoryName.value, ignoreCase = true)
                                chipIcon = null
                                setOnClickListener {
                                    viewModel.setCategoryFilter(category.name)
                                }
                            }
                            binding.chipGroupCategories.addView(chip)
                        }

                        // Add "+ 分類管理" action chip
                        val manageChip = Chip(requireContext()).apply {
                            text = "+ 分類管理"
                            setChipIconResource(R.drawable.ic_add)
                            setOnClickListener {
                                val dialog = ManageCategoriesDialogFragment()
                                dialog.show(childFragmentManager, "ManageCatDialog")
                            }
                        }
                        binding.chipGroupCategories.addView(manageChip)
                    }
                }

                launch {
                    viewModel.filteredItems.collect { list ->
                        adapter.submitList(list)
                        if (list.isEmpty()) {
                            binding.layoutEmpty.visibility = View.VISIBLE
                            binding.rvVaultEntries.visibility = View.GONE
                        } else {
                            binding.layoutEmpty.visibility = View.GONE
                            binding.rvVaultEntries.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
