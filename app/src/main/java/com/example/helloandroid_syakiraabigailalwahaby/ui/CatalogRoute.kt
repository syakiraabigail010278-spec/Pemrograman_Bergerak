package com.example.helloandroid_syakiraabigailalwahaby.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.helloandroid_syakiraabigailalwahaby.ui.album.AlbumRoute
import com.example.helloandroid_syakiraabigailalwahaby.ui.album.AlbumViewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize

@Composable
fun CatalogRoute(
    viewModel: CatalogViewModel,
    albumViewModel: AlbumViewModel,
    onNavigateToDetail: (Int) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colorScheme = if (uiState.isDarkMode) darkColorScheme() else lightColorScheme()

    MaterialTheme(colorScheme = colorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            CatalogScreen(
                uiState = uiState,
                onQueryChange = viewModel::onQueryChange,
                onCategorySelect = viewModel::onSelectCategory,
                onResetClick = viewModel::onResetFilter,
                onItemClick = { item ->
                    viewModel.onSelectItem(item)
                    onNavigateToDetail(item.id)
                },
                onAddItem = viewModel::addItem,
                onUpdateItem = viewModel::updateItem,
                onDeleteItem = viewModel::deleteItem,
                onDarkModeChange = viewModel::setDarkMode,
                onSortOrderChange = viewModel::setSortAscending,
                remoteContent = { modifier -> AlbumRoute(viewModel = albumViewModel, modifier = modifier) }
            )
        }
    }
}