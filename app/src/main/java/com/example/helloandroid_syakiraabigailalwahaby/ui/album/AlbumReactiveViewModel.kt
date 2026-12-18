package com.example.helloandroid_syakiraabigailalwahaby.ui.album

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.helloandroid_syakiraabigailalwahaby.data.ReactiveAlbumRepository
import com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto.AlbumDto

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AlbumReactiveUiState(
    val albums: List<AlbumDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedAlbumId: Int? = null
)

@OptIn(FlowPreview::class)
class AlbumReactiveViewModel(
    private val repository: ReactiveAlbumRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _loading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _selectedId = MutableStateFlow<Int?>(null)

    private val filteredAlbums =
        _query
            .debounce(400)
            .map { it.trim().lowercase() }
            .distinctUntilChanged()
            .combine(repository.observeAlbums()) { query, albums ->
                if (query.isBlank()) {
                    albums
                } else {
                    albums.filter {
                        it.title.lowercase().contains(query)
                    }
                }
            }

    val uiState: StateFlow<AlbumReactiveUiState> =
        combine(
            filteredAlbums,
            _loading,
            _error,
            _selectedId
        ) { albums, loading, error, selectedId ->
            AlbumReactiveUiState(
                albums = albums,
                isLoading = loading,
                error = error,
                selectedAlbumId = selectedId
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            AlbumReactiveUiState()
        )

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun selectAlbum(id: Int) {
        _selectedId.value = id
    }

    fun refresh() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                repository.refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value =
                    e.message ?: "Gagal mengambil data"
            } finally {
                _loading.value = false
            }
        }
    }

    init {
        refresh()
    }
}