package com.example.helloandroid_syakiraabigailalwahaby.data.repository

import com.example.helloandroid_syakiraabigailalwahaby.data.local.CatalogDao
import com.example.helloandroid_syakiraabigailalwahaby.data.local.SettingsDataStore
import com.example.helloandroid_syakiraabigailalwahaby.data.local.toCatalogItem
import com.example.helloandroid_syakiraabigailalwahaby.data.local.toEntity
import com.example.helloandroid_syakiraabigailalwahaby.model.CatalogItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CatalogRepository(
    private val catalogDao: CatalogDao,
    private val settingsDataStore: SettingsDataStore
) {
    // Room Flow & CRUD
    val allItems: Flow<List<CatalogItem>> = catalogDao.observeAll()
        .map { entities -> entities.map { it.toCatalogItem() } }

    suspend fun getItemById(id: Int): CatalogItem? =
        catalogDao.getById(id)?.toCatalogItem()

    suspend fun insertItem(item: CatalogItem) =
        catalogDao.insert(item.toEntity())

    suspend fun updateItem(item: CatalogItem) =
        catalogDao.update(item.toEntity())

    suspend fun deleteItem(item: CatalogItem) =
        catalogDao.delete(item.toEntity())

    // DataStore Flows & Updates
    val isDarkMode: Flow<Boolean> = settingsDataStore.isDarkMode
    val isSortAscending: Flow<Boolean> = settingsDataStore.isSortAscending

    suspend fun setDarkMode(enabled: Boolean) = settingsDataStore.setDarkMode(enabled)
    suspend fun setSortAscending(ascending: Boolean) = settingsDataStore.setSortAscending(ascending)
}