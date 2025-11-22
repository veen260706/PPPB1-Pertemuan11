package com.example.googlebooks.data

/**
 * Model untuk response dari Google Books API
 */
data class BooksResponse(
    val items: List<BookItem>?
)

/**
 * Model untuk setiap item buku
 */
data class BookItem(
    val id: String,
    val volumeInfo: VolumeInfo
)

/**
 * Model untuk informasi detail buku
 */
data class VolumeInfo(
    val title: String? = null,
    val authors: List<String>? = null,
    val description: String? = null,
    val imageLinks: ImageLinks? = null
)

/**
 * Model untuk link gambar cover buku
 */
data class ImageLinks(
    val smallThumbnail: String? = null,
    val thumbnail: String? = null
)