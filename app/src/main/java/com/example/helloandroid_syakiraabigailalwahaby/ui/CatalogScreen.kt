package com.example.helloandroid_syakiraabigailalwahaby.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.helloandroid_syakiraabigailalwahaby.model.CatalogItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    uiState: CatalogUiState,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onResetClick: () -> Unit,
    onItemClick: (CatalogItem) -> Unit,
    onAddItem: (String, String, String) -> Unit,
    onUpdateItem: (CatalogItem) -> Unit,
    onDeleteItem: (CatalogItem) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onSortOrderChange: (Boolean) -> Unit,
    remoteContent: @Composable (Modifier) -> Unit
) {
    // 4 Destination: 0 = Katalog, 1 = Form Tambah/Edit, 2 = Pengaturan DataStore, 3 = Album Remote (Retrofit)
    // rememberSaveable agar posisi tab & item yang diedit bertahan saat rotasi layar
    var currentDestination by rememberSaveable { mutableIntStateOf(0) }
    var editingItemId by rememberSaveable { mutableStateOf<Int?>(null) }
    val editingItem = uiState.items.firstOrNull { it.id == editingItemId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (currentDestination) {
                            0 -> "Campus Catalog (Room + DataStore)"
                            1 -> if (editingItem == null) "Tambah Item Katalog" else "Edit Item Katalog"
                            2 -> "Pengaturan Aplikasi"
                            else -> "Album Remote (Retrofit)"
                        }
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentDestination == 0,
                    onClick = {
                        editingItemId = null
                        currentDestination = 0
                    },
                    icon = { Text("📚") },
                    label = { Text("Katalog") }
                )
                NavigationBarItem(
                    selected = currentDestination == 1,
                    onClick = {
                        editingItemId = null
                        currentDestination = 1
                    },
                    icon = { Text("➕") },
                    label = { Text("Tambah") }
                )
                NavigationBarItem(
                    selected = currentDestination == 2,
                    onClick = { currentDestination = 2 },
                    icon = { Text("⚙️") },
                    label = { Text("Setting") }
                )
                NavigationBarItem(
                    selected = currentDestination == 3,
                    onClick = {
                        editingItemId = null
                        currentDestination = 3
                    },
                    icon = { Text("🌐") },
                    label = { Text("Remote") }
                )
            }
        }
    ) { paddingValues ->
        when (currentDestination) {
            0 -> CatalogListDestination(
                modifier = Modifier.padding(paddingValues),
                uiState = uiState,
                onQueryChange = onQueryChange,
                onResetClick = onResetClick,
                onEditClick = { item ->
                    onItemClick(item)
                    editingItemId = item.id
                    currentDestination = 1
                },
                onDeleteClick = onDeleteItem
            )
            1 -> CatalogFormDestination(
                modifier = Modifier.padding(paddingValues),
                existingItem = editingItem,
                onSave = { name, category, desc ->
                    if (editingItem == null) {
                        onAddItem(name, category, desc)
                    } else {
                        onUpdateItem(editingItem.copy(name = name, category = category, description = desc))
                    }
                    editingItemId = null
                    currentDestination = 0
                },
                onCancel = {
                    editingItemId = null
                    currentDestination = 0
                }
            )
            2 -> SettingsDestination(
                modifier = Modifier.padding(paddingValues),
                isDarkMode = uiState.isDarkMode,
                isSortAscending = uiState.isSortAscending,
                onDarkModeChange = onDarkModeChange,
                onSortOrderChange = onSortOrderChange
            )
            3 -> remoteContent(Modifier.padding(paddingValues))
        }
    }
}

@Composable
private fun CatalogListDestination(
    modifier: Modifier = Modifier,
    uiState: CatalogUiState,
    onQueryChange: (String) -> Unit,
    onResetClick: () -> Unit,
    onEditClick: (CatalogItem) -> Unit,
    onDeleteClick: (CatalogItem) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = uiState.query,
            onValueChange = onQueryChange,
            label = { Text("Cari item/katalog...") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onResetClick) {
                Text("Reset Filter")
            }
            Text(
                text = "Total: ${uiState.items.size} item (${if (uiState.isSortAscending) "A-Z" else "Z-A"})",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isEmpty) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Data kosong. Tambahkan item melalui tab Tambah.")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.items, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEditClick(item) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.name, style = MaterialTheme.typography.titleMedium)
                                Text(text = item.category, style = MaterialTheme.typography.labelSmall)
                                Text(text = item.description, style = MaterialTheme.typography.bodySmall)
                            }
                            TextButton(onClick = { onDeleteClick(item) }) {
                                Text("Hapus")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogFormDestination(
    modifier: Modifier = Modifier,
    existingItem: CatalogItem?,
    onSave: (String, String, String) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember(existingItem) { mutableStateOf(existingItem?.name ?: "") }
    var category by remember(existingItem) { mutableStateOf(existingItem?.category ?: "Fasilitas") }
    var description by remember(existingItem) { mutableStateOf(existingItem?.description ?: "") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nama Item") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Kategori (Fasilitas/Organisasi/Informasi)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Deskripsi") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (name.isNotBlank() && description.isNotBlank()) {
                        onSave(name.trim(), category.trim(), description.trim())
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (existingItem == null) "Simpan ke Room" else "Update Data")
            }
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                Text("Batal")
            }
        }
    }
}

@Composable
private fun SettingsDestination(
    modifier: Modifier = Modifier,
    isDarkMode: Boolean,
    isSortAscending: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onSortOrderChange: (Boolean) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Preferensi Aplikasi (Preferences DataStore)", style = MaterialTheme.typography.titleMedium)

        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Mode Gelap (Dark Mode)", style = MaterialTheme.typography.bodyLarge)
                    Text("Simpan tema aplikasi secara persisten", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = isDarkMode, onCheckedChange = onDarkModeChange)
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Urutkan Nama A → Z", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        if (isSortAscending) "Aktif: Ascending (A-Z)" else "Nonaktif: Descending (Z-A)",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(checked = isSortAscending, onCheckedChange = onSortOrderChange)
            }
        }
    }
}