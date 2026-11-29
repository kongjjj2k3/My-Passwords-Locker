package com.kongjjj.mypasswordslocker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kongjjj.mypasswordslocker.data.AppDatabase
import com.kongjjj.mypasswordslocker.data.CategoryRepository
import com.kongjjj.mypasswordslocker.data.PasswordRepository
import com.kongjjj.mypasswordslocker.model.CategoryItem
import com.kongjjj.mypasswordslocker.model.VaultItem
import com.kongjjj.mypasswordslocker.security.SecurityManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class SortOption {
    TITLE_ASC,
    TITLE_DESC,
    RECENT
}

class VaultViewModel(application: Application) : AndroidViewModel(application) {

    private val securityManager = SecurityManager(application)
    private val passwordRepository: PasswordRepository
    private val categoryRepository: CategoryRepository

    private val _isVaultSetUp = MutableStateFlow(securityManager.isVaultSetUp())
    val isVaultSetUp: StateFlow<Boolean> = _isVaultSetUp.asStateFlow()

    private val _isUnlocked = MutableStateFlow(securityManager.isUnlocked)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(securityManager.isBiometricEnabled)
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    private val _rawItems = MutableStateFlow<List<VaultItem>>(emptyList())

    private val _categories = MutableStateFlow<List<CategoryItem>>(emptyList())
    val categories: StateFlow<List<CategoryItem>> = _categories.asStateFlow()

    private val _selectedCategoryName = MutableStateFlow("全部")
    val selectedCategoryName: StateFlow<String> = _selectedCategoryName.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.TITLE_ASC)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _filteredItems = MutableStateFlow<List<VaultItem>>(emptyList())
    val filteredItems: StateFlow<List<VaultItem>> = _filteredItems.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        passwordRepository = PasswordRepository(db.passwordDao())
        categoryRepository = CategoryRepository(application, db.categoryDao())

        viewModelScope.launch {
            categoryRepository.ensureDefaultCategories()
        }

        viewModelScope.launch {
            passwordRepository.getAllVaultItems().collect { list ->
                _rawItems.value = list
            }
        }

        viewModelScope.launch {
            combine(categoryRepository.getAllCategories(), _rawItems) { catList, items ->
                val countsMap = items.groupingBy { it.categoryName }.eachCount()

                val allCategory = CategoryItem.ALL.copy(itemCount = items.size)
                val updatedList = mutableListOf(allCategory)

                catList.forEach { cat ->
                    updatedList.add(cat.copy(itemCount = countsMap[cat.name] ?: 0))
                }
                updatedList
            }.collect { list ->
                _categories.value = list
            }
        }

        viewModelScope.launch {
            combine(_rawItems, _selectedCategoryName, _searchQuery, _sortOption) { items, categoryName, query, sort ->
                var list = items

                // Filter by category name
                if (categoryName != "全部") {
                    list = list.filter { it.categoryName.equals(categoryName, ignoreCase = true) }
                }

                // Filter by search query
                if (query.isNotBlank()) {
                    val q = query.trim().lowercase()
                    list = list.filter {
                        it.title.lowercase().contains(q) ||
                                it.username.lowercase().contains(q) ||
                                it.website.lowercase().contains(q) ||
                                it.categoryName.lowercase().contains(q)
                    }
                }

                // Sort
                list = when (sort) {
                    SortOption.TITLE_ASC -> list.sortedWith(compareByDescending<VaultItem> { it.isFavorite }.thenBy { it.title.lowercase() })
                    SortOption.TITLE_DESC -> list.sortedWith(compareByDescending<VaultItem> { it.isFavorite }.thenByDescending { it.title.lowercase() })
                    SortOption.RECENT -> list.sortedWith(compareByDescending<VaultItem> { it.isFavorite }.thenByDescending { it.updatedAt })
                }

                list
            }.collect { result ->
                _filteredItems.value = result
            }
        }
    }

    fun checkStatus() {
        _isVaultSetUp.value = securityManager.isVaultSetUp()
        _isUnlocked.value = securityManager.isUnlocked
        _isBiometricEnabled.value = securityManager.isBiometricEnabled
    }

    fun setBiometricEnabled(enabled: Boolean) {
        securityManager.isBiometricEnabled = enabled
        _isBiometricEnabled.value = enabled
    }

    fun unlockWithBiometric() {
        securityManager.unlockWithBiometric()
        _isUnlocked.value = true
    }

    fun setupMasterPassword(password: String): Boolean {
        val success = securityManager.setupMasterPassword(password)
        if (success) {
            _isVaultSetUp.value = true
            _isUnlocked.value = true
        }
        return success
    }

    fun login(password: String): Boolean {
        val success = securityManager.login(password)
        if (success) {
            _isUnlocked.value = true
        }
        return success
    }

    fun changeMasterPassword(oldPass: String, newPass: String): Boolean {
        return securityManager.changeMasterPassword(oldPass, newPass)
    }

    fun lockVault() {
        securityManager.lockVault()
        _isUnlocked.value = false
    }

    fun saveVaultItem(item: VaultItem) {
        viewModelScope.launch {
            passwordRepository.saveVaultItem(item)
        }
    }

    fun deleteVaultItem(id: Long) {
        viewModelScope.launch {
            passwordRepository.deleteVaultItem(id)
        }
    }

    fun toggleFavorite(item: VaultItem) {
        viewModelScope.launch {
            val updated = item.copy(isFavorite = !item.isFavorite)
            passwordRepository.saveVaultItem(updated)
        }
    }

    fun setCategoryFilter(categoryName: String) {
        _selectedCategoryName.value = categoryName
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun saveCategory(categoryItem: CategoryItem) {
        viewModelScope.launch {
            categoryRepository.saveCategory(categoryItem)
        }
    }

    fun saveCategoryOrders(categories: List<CategoryItem>) {
        viewModelScope.launch {
            categoryRepository.saveCategoryOrders(categories)
        }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch {
            categoryRepository.deleteCategory(id)
        }
    }
}
