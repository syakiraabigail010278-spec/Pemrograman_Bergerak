package com.example.helloandroid_syakiraabigailalwahaby.ui.album

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParseException
import com.example.helloandroid_syakiraabigailalwahaby.data.remote.dto.AlbumDto
import com.example.helloandroid_syakiraabigailalwahaby.data.repository.AlbumRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class AlbumViewModel(
    private val repository: AlbumRepository
) : ViewModel() {

    // Hasil fetch mentah dari repository (internal)
    private sealed interface Fetch {
        data object Loading : Fetch
        data class Loaded(val albums: List<AlbumDto>) : Fetch
        data class Failed(val message: String) : Fetch
    }

    private val _fetch = MutableStateFlow<Fetch>(Fetch.Loading)
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // State list = gabungan hasil fetch + kata kunci pencarian
    val listState: StateFlow<AlbumListUiState> = combine(_fetch, _query) { fetch, q ->
        when (fetch) {
            Fetch.Loading -> AlbumListUiState.Loading
            is Fetch.Failed -> AlbumListUiState.Error(fetch.message)
            is Fetch.Loaded -> {
                val keyword = q.trim()
                val filtered = if (keyword.isEmpty()) fetch.albums
                else fetch.albums.filter { it.title.contains(keyword, ignoreCase = true) }
                if (filtered.isEmpty()) AlbumListUiState.Empty(keyword)
                else AlbumListUiState.Success(filtered)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AlbumListUiState.Loading
    )

    private val _detailState = MutableStateFlow<AlbumDetailUiState>(AlbumDetailUiState.Loading)
    val detailState: StateFlow<AlbumDetailUiState> = _detailState.asStateFlow()

    private var detailJob: Job? = null
    private var loadedDetailId: Int? = null

    init {
        loadAlbums() // tanpa ini UI akan terus Loading
    }

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    /** Dipakai saat pertama kali dan oleh tombol Retry di halaman list. */
    fun loadAlbums() {
        viewModelScope.launch {
            _fetch.value = Fetch.Loading
            _fetch.value = try {
                Fetch.Loaded(repository.getAlbums())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Fetch.Failed(e.toUserMessage())
            }
        }
    }

    /** Memuat detail album (GET /albums/{id}) beserta fotonya (GET /albums/{id}/photos). */
    fun loadDetail(id: Int, force: Boolean = false) {
        // Hindari muat ulang setelah rotasi jika data album yang sama sudah sukses
        if (!force && loadedDetailId == id && _detailState.value is AlbumDetailUiState.Success) return

        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            _detailState.value = AlbumDetailUiState.Loading
            _detailState.value = try {
                val album = repository.getAlbum(id)
                val photos = repository.getPhotosByAlbum(id)
                loadedDetailId = id
                if (photos.isEmpty()) AlbumDetailUiState.Empty(album)
                else AlbumDetailUiState.Success(album, photos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AlbumDetailUiState.Error(e.toUserMessage())
            }
        }
    }

    fun clearDetail() {
        detailJob?.cancel()
        loadedDetailId = null
        _detailState.value = AlbumDetailUiState.Loading
    }
}

/** Ubah exception teknis menjadi pesan yang ramah untuk pengguna. */
private fun Throwable.toUserMessage(): String = when (this) {
    is SocketTimeoutException -> "Koneksi timeout. Coba lagi beberapa saat."
    is IOException -> "Tidak ada koneksi internet. Periksa jaringanmu lalu coba lagi."
    is HttpException -> when (code()) {
        404 -> "Data/endpoint tidak ditemukan (404)."
        in 500..599 -> "Server sedang bermasalah (kode ${code()})."
        else -> "Permintaan gagal (kode ${code()})."
    }
    is JsonParseException -> "Format data dari server tidak sesuai."
    else -> "Terjadi kesalahan: ${message ?: "tidak diketahui"}"
}

class AlbumViewModelFactory(
    private val repository: AlbumRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AlbumViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AlbumViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
