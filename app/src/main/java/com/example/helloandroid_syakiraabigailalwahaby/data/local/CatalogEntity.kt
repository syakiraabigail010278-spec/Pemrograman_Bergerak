package com.example.helloandroid_syakiraabigailalwahaby.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.helloandroid_syakiraabigailalwahaby.model.CatalogItem

@Entity(tableName = "catalog_items")
data class CatalogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val category: String,
    val description: String
)

// Helper konversi antara Entity (Database) dan Model UI (CatalogItem)
fun CatalogEntity.toCatalogItem(): CatalogItem = CatalogItem(
    id = id,
    name = name,
    category = category,
    description = description
)

fun CatalogItem.toEntity(): CatalogEntity = CatalogEntity(
    id = id,
    name = name,
    category = category,
    description = description
)