# Pemrograman Bergerak | Tugas Pertemuan 9

## Reactive Data Pipeline Challenge: Album / Photo

Repository ini berisi pengembangan tugas mata kuliah Pemrograman Bergerak. Pada Pertemuan 9, fokus pengembangan adalah penerapan **Kotlin Coroutines**, **Flow**, **StateFlow**, dan **Repository Pattern** untuk mengelola data album secara reaktif dalam aplikasi Android berbasis **Jetpack Compose**.

## Identitas Mahasiswa

- **Nama:** Syakira Abigail Al Wahaby
- **NIM:** 0102523055
- **Program Studi:** Informatika, Universitas Al-Azhar Indonesia
- **Mata Kuliah:** Pemrograman Bergerak
- **Tema Pertemuan 9:** Album / Photo

## Tujuan Pengembangan

1. Memisahkan akses data dari logika tampilan menggunakan Repository Pattern.
2. Menggunakan `suspend` function untuk proses pengambilan data asynchronous.
3. Mengamati perubahan data melalui `Flow` dan mengekspos UI state dengan `StateFlow`.
4. Menerapkan pencarian reaktif menggunakan operator Flow.
5. Menyiapkan state untuk loading, error, refresh, dan retry.

## Gambaran Arsitektur

```text
Jetpack Compose UI
        |
        v
AlbumReactiveViewModel (StateFlow, viewModelScope)
        |
        v
ReactiveAlbumRepository (suspend, Flow)
        |
        v
Remote API / Retrofit (pengembangan dari P8)
```

UI bertugas membaca state dan mengirim event pengguna. ViewModel mengelola query pencarian, state tampilan, dan coroutine. Repository menyediakan aliran data serta proses refresh dari sumber data.

## Komponen Implementasi P9

| Komponen | Tanggung jawab |
| --- | --- |
| `ReactiveAlbumRepository.kt` | Menyediakan `observeAlbums()` berbasis Flow dan `refresh()` berbasis suspend function. |
| `AlbumReactiveViewModel.kt` | Mengelola query, loading, error, pilihan album, dan `uiState` menggunakan StateFlow. |
| `AlbumReactiveScreen.kt` | Menampilkan kolom pencarian, daftar album, tombol refresh, dan pesan error pada Compose. |
| Kode API dari P8 | Menjadi sumber data remote yang perlu dihubungkan ke repository reaktif. |

## Alur Pencarian Reaktif

Pencarian dirancang melalui pipeline:

```text
Input pengguna
    -> debounce(400)
    -> map { trim + lowercase }
    -> distinctUntilChanged()
    -> combine(query, data album)
    -> daftar album terfilter
    -> StateFlow UI
```

- **`debounce`**: mengurangi pemrosesan saat pengguna mengetik cepat.
- **`map`**: merapikan kata kunci pencarian.
- **`distinctUntilChanged`**: menghindari pemrosesan berulang untuk nilai query yang sama.
- **`combine`**: menggabungkan query dengan daftar album terbaru.

## State dan Penanganan Kesalahan

Desain UI menggunakan:

- `isLoading` untuk menunjukkan proses pengambilan data.
- `error` untuk menampilkan pesan ketika operasi gagal.
- Tombol **Refresh** untuk mengambil ulang data.
- Tombol **Coba Lagi** untuk mengulangi proses setelah error.
- Pesan kosong apabila pencarian tidak menemukan album.

## Cara Membuka Project

1. Clone atau unduh repository ini.
2. Buka folder utama project menggunakan Android Studio.
3. Jalankan **Gradle Sync**.
4. Pilih emulator/perangkat Android yang siap digunakan.
5. Jalankan konfigurasi **app**.

## Status Implementasi dan Pengujian

**Status saat dokumentasi ini disusun:** komponen kode pipeline reaktif sudah dibuat, tetapi integrasi penuh dan keberhasilan menjalankan fitur P9 belum terverifikasi. Pada percobaan sebelumnya, emulator **Medium Phone API 37** berhenti pada tampilan logo Google dan muncul pesan `cmd: Can't find service: activity`.

Skenario yang **masih perlu diverifikasi** setelah emulator berfungsi:

- Memuat daftar album dari data remote.
- Pencarian cepat dan perubahan hasil secara reaktif.
- Kondisi tidak ada hasil pencarian.
- Refresh dan retry ketika koneksi terputus.
- Perubahan orientasi perangkat.
- Perilaku loading dan error.

> **Catatan:** Daftar di atas adalah rencana pengujian, bukan klaim bahwa seluruh pengujian sudah berhasil.

## Riwayat Pengembangan

- **Pertemuan 7:** Campus Catalog dengan Room dan Preferences DataStore.
- **Pertemuan 8:** Pengembangan akses data remote untuk tema Album / Photo.
- **Pertemuan 9:** Pengembangan pipeline reaktif berbasis Coroutine, Flow, StateFlow, dan Compose.

## Repository

[GitHub Pemrograman_Bergerak](https://github.com/syakiraabigail010278-spec/Pemrograman_Bergerak)

## Deklarasi Penggunaan AI

Dalam proses pengerjaan, saya menggunakan bantuan **Microsoft Copilot dan Claude** sebagai referensi pembelajaran, penyusunan contoh kode, dokumentasi, dan bantuan analisis kendala. Implementasi serta hasil pengujian perlu diperiksa kembali sesuai kondisi project sebenarnya.
