package com.example.helloandroid_syakiraabigailalwahaby.data.local

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {
    @Query("SELECT * FROM catalog_items")
    fun observeAll(): Flow<List<CatalogEntity>>

    @Query("SELECT * FROM catalog_items WHERE id = :id")
    suspend fun getById(id: Int): CatalogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CatalogEntity)

    @Update
    suspend fun update(item: CatalogEntity)

    @Delete
    suspend fun delete(item: CatalogEntity)
}