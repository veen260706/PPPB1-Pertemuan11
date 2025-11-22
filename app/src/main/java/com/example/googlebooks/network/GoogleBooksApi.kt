package com.example.googlebooks.network

import com.example.googlebooks.data.BooksResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interface untuk mendefinisikan endpoint Google Books API
 */
interface GoogleBooksApi {

    /**
     * Endpoint untuk mencari buku berdasarkan query
     * @param query kata kunci pencarian
     * @param maxResults jumlah maksimal hasil (default 20)
     * @return BooksResponse berisi daftar buku
     */
    @GET("volumes")
    suspend fun searchVolumes(
        @Query("q") query: String,
        @Query("maxResults") maxResults: Int = 20
    ): BooksResponse
}