package com.example.helloandroid_syakiraabigailalwahaby.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.helloandroid_syakiraabigailalwahaby.data.repository.CatalogRepository
import com.example.helloandroid_syakiraabigailalwahaby.model.CatalogItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CatalogViewModel(private val repository: CatalogRepository) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")
    private val _selectedItem = MutableStateFlow<CatalogItem?>(null)

    init {
        // Seed data awal hanya jika database Room benar-benar masih kosong
        viewModelScope.launch {
            if (repository.allItems.first().isEmpty()) {
                repository.insertItem(CatalogItem(0, "Lab Jaringan & Database", "Fasilitas", "Laboratorium utama Informatika UAI untuk praktikum."))
                repository.insertItem(CatalogItem(0, "HMIF UAI", "Organisasi", "Himpunan Mahasiswa Informatika Universitas Al-Azhar Indonesia."))
                repository.insertItem(CatalogItem(0, "Beasiswa Akademik", "Informasi", "Program bantuan biaya pendidikan mahasiswa berprestasi."))
            }
        }
    }

    val uiState: StateFlow<CatalogUiState> = combine(
        repository.allItems,
        repository.isDarkMode,
        repository.isSortAscending,
        _query,
        _selectedCategory
    ) { items, darkMode, sortAsc, query, category ->
        val filtered = items.filter { item ->
            val matchesQuery = item.name.contains(query, ignoreCase = true) ||
                    item.description.contains(query, ignoreCase = true)
            val matchesCategory = if (category == "All") true else item.category == category
            matchesQuery && matchesCategory
        }

        val sorted = if (sortAsc) {
            filtered.sortedBy { it.name.lowercase() }
        } else {
            filtered.sortedByDescending { it.name.lowercase() }
        }

        CatalogUiState(
            items = sorted,
            query = query,
            selectedCategory = category,
            selectedItem = _selectedItem.value,
            isDarkMode = darkMode,
            isSortAscending = sortAsc
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CatalogUiState(isLoading = true)
    )

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun onSelectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun onResetFilter() {
        _query.value = ""
        _selectedCategory.value = "All"
    }

    fun onSelectItem(item: CatalogItem?) {
        _selectedItem.value = item
    }

    // CRUD Operations via Repository
    fun addItem(name: String, category: String, description: String) {
        viewModelScope.launch {
            repository.insertItem(CatalogItem(0, name, category, description))
        }
    }

    fun updateItem(item: CatalogItem) {
        viewModelScope.launch {
            repository.updateItem(item)
        }
    }

    fun deleteItem(item: CatalogItem) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }

    // DataStore Preferences Updates
    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDarkMode(enabled)
        }
    }

    fun setSortAscending(ascending: Boolean) {
        viewModelScope.launch {
            repository.setSortAscending(ascending)
        }
    }
}

class CatalogViewModelFactory(private val repository: CatalogRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CatalogViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CatalogViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}