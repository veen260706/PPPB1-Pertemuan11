package com.example.googlebooks.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton object untuk konfigurasi Retrofit client
 */
object ApiClient {

    // Base URL untuk Google Books API
    private const val BASE_URL = "https://www.googleapis.com/books/v1/"

    // Logging interceptor untuk debugging (melihat request/response)
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    // OkHttp client dengan logging interceptor
    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    /**
     * Instance GoogleBooksApi yang sudah dikonfigurasi
     * Menggunakan lazy initialization
     */
    val api: GoogleBooksApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GoogleBooksApi::class.java)
    }
}