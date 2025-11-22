package com.example.googlebooks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.googlebooks.data.BookItem
import com.example.googlebooks.network.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel untuk mengelola state pencarian buku
 * Menggunakan StateFlow untuk reactive UI updates
 */
class BooksViewModel : ViewModel() {

    // State untuk menyimpan hasil pencarian buku
    private val _results = MutableStateFlow<List<BookItem>>(emptyList())
    val results: StateFlow<List<BookItem>> = _results.asStateFlow()

    // State untuk menandakan proses loading
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // State untuk menyimpan pesan error
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /**
     * Fungsi untuk melakukan pencarian buku
     * @param query kata kunci pencarian
     */
    fun search(query: String) {
        // Trim whitespace dan validasi input
        val q = query.trim()
        if (q.isEmpty()) return

        // Jalankan coroutine di viewModelScope
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                // Panggil API menggunakan Retrofit
                val response = ApiClient.api.searchVolumes(q)

                // Update hasil pencarian
                _results.value = response.items ?: emptyList()

            } catch (e: Exception) {
                // Handle error dan update state error
                _error.value = e.message ?: "Terjadi kesalahan"
                _results.value = emptyList()

            } finally {
                // Set loading ke false setelah selesai
                _isLoading.value = false
            }
        }
    }
}