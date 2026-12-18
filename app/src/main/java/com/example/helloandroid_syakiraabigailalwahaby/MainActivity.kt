package com.example.helloandroid_syakiraabigailalwahaby

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.helloandroid_syakiraabigailalwahaby.data.local.AppDatabase
import com.example.helloandroid_syakiraabigailalwahaby.data.local.SettingsDataStore
import com.example.helloandroid_syakiraabigailalwahaby.data.remote.NetworkModule
import com.example.helloandroid_syakiraabigailalwahaby.data.repository.AlbumRepository
import com.example.helloandroid_syakiraabigailalwahaby.data.repository.CatalogRepository
import com.example.helloandroid_syakiraabigailalwahaby.ui.CatalogRoute
import com.example.helloandroid_syakiraabigailalwahaby.ui.CatalogViewModel
import com.example.helloandroid_syakiraabigailalwahaby.ui.CatalogViewModelFactory
import com.example.helloandroid_syakiraabigailalwahaby.ui.album.AlbumViewModel
import com.example.helloandroid_syakiraabigailalwahaby.ui.album.AlbumViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inisialisasi Database, DataStore, dan Repository di luar Composable
        val database = AppDatabase.getDatabase(applicationContext)
        val settingsDataStore = SettingsDataStore(applicationContext)
        val repository = CatalogRepository(database.catalogDao(), settingsDataStore)
        val factory = CatalogViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory)[CatalogViewModel::class.java]

        // Remote data source (Retrofit) -> Repository -> ViewModel
        val albumRepository = AlbumRepository(NetworkModule.albumApi)
        val albumViewModel = ViewModelProvider(this, AlbumViewModelFactory(albumRepository))[AlbumViewModel::class.java]

        setContent {
            CatalogRoute(viewModel = viewModel, albumViewModel = albumViewModel)
        }
    }
}