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
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentVaultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearchAndFilter()
        setupActionButtons()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = VaultAdapter(
            onItemClick = { item ->
                val dialog = AddEditEntryDialogFragment.newInstance(item)
                dialog.onSaveListener = { updated ->
                    viewModel.saveVaultItem(updated)
                }
                dialog.onDeleteListener = { id ->
                    viewModel.deleteVaultItem(id)
                }
                dialog.show(childFragmentManager, "EditEntryDialog")
            },
            onFavoriteClick = { item ->
                viewModel.toggleFavorite(item)
            },
            onCopyPasswordClick = { password ->
                ClipboardHelper.copyToClipboard(requireContext(), getString(R.string.password), password)
            },
        ) { username ->
            ClipboardHelper.copyToClipboard(requireContext(), getString(R.string.username_email), username)
        }

        binding.rvVaultEntries.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVaultEntries.adapter = adapter
    }

    private fun setupSearchAndFilter() {
        binding.etSearch.doAfterTextChanged { text ->
            viewModel.setSearchQuery(text?.toString() ?: "")
        }
    }

    private fun setupActionButtons() {
        binding.fabAdd.setOnClickListener {
            val dialog = AddEditEntryDialogFragment.newInstance(null)
            dialog.onSaveListener = { newItem ->
                viewModel.saveVaultItem(newItem)
            }
            dialog.show(childFragmentManager, "AddEntryDialog")
        }

        binding.btnGenerator.setOnClickListener {
            val dialog = PasswordGeneratorDialogFragment()
            dialog.onUsePasswordListener = { generatedPass ->
                val addDialog = AddEditEntryDialogFragment.newInstance(
                    VaultItem(title = "", password = generatedPass),
                )
                addDialog.onSaveListener = { newItem ->
                    viewModel.saveVaultItem(newItem)
                }
                addDialog.show(childFragmentManager, "AddDialog")
            }
            dialog.show(childFragmentManager, "GeneratorDialog")
        }

        binding.btnSort.setOnClickListener { anchor ->
            val popup = PopupMenu(requireContext(), anchor)
            popup.menu.add(0, 1, 0, getString(R.string.sort_title_asc))
            popup.menu.add(0, 2, 1, getString(R.string.sort_title_desc))
            popup.menu.add(0, 3, 2, getString(R.string.sort_recent))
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

        binding.btnLock.setOnClickListener {
            viewModel.lockVault()
            findNavController().navigate(R.id.action_vaultFragment_to_loginFragment)
        }

        binding.btnMoreMenu.setOnClickListener { anchor ->
            val popup = PopupMenu(requireContext(), anchor)
            popup.menu.add(0, 1, 0, getString(R.string.settings))
            popup.menu.add(0, 2, 1, getString(R.string.manage_categories))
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
                            val localizedName = category.getLocalizedName(requireContext())
                            val chip = Chip(requireContext()).apply {
                                text = getString(R.string.chip_category_format, category.emojiText, localizedName, category.itemCount)
                                isCheckable = true
                                isChecked = category.name.equals(viewModel.selectedCategoryName.value, ignoreCase = true)
                                chipIcon = null
                                setOnClickListener {
                                    viewModel.setCategoryFilter(category.name)
                                }
                            }
                            binding.chipGroupCategories.addView(chip)
                        }

                        // Add "+ Manage Categories" action chip
                        val manageChip = Chip(requireContext()).apply {
                            text = getString(R.string.chip_manage_categories, getString(R.string.manage_categories))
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
