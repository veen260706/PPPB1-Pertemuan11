package com.example.googlebooks

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.googlebooks.data.BookItem

/**
 * Activity utama aplikasi untuk pencarian buku
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BooksScreen()
                }
            }
        }
    }
}

/**
 * Screen utama untuk menampilkan UI pencarian dan hasil
 */
@Composable
fun BooksScreen(vm: BooksViewModel = viewModel()) {
    val context = LocalContext.current

    // Collect StateFlow dari ViewModel
    val results by vm.results.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    // State lokal untuk input query
    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Pencarian Buku",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Input field dan tombol pencarian
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Nama buku") },
                placeholder = { Text("Masukkan judul buku...") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            Button(
                onClick = { vm.search(query) },
                enabled = query.isNotBlank()
            ) {
                Text("Cari")
            }
        }

        Spacer(Modifier.height(12.dp))

        // Loading indicator
        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
        }

        // Error message
        error?.let { err ->
            Text(
                text = "Error: $err",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        // Hasil pencarian
        if (results.isEmpty() && !isLoading && error == null) {
            // Empty state
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Cari buku untuk menampilkan hasil",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray
                )
            }
        } else {
            // List hasil pencarian
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results, key = { it.id }) { item ->
                    BookRow(
                        item = item,
                        onClick = {
                            // Navigasi ke DetailActivity
                            val vi = item.volumeInfo
                            val authors = vi.authors?.joinToString(", ") ?: "-"
                            val cover = secureImageUrl(
                                vi.imageLinks?.thumbnail
                                    ?: vi.imageLinks?.smallThumbnail
                            )

                            val intent = Intent(context, DetailActivity::class.java).apply {
                                putExtra("title", vi.title ?: "-")
                                putExtra("authors", authors)
                                putExtra("cover", cover ?: "")
                                putExtra("description", vi.description ?: "-")
                            }
                            context.startActivity(intent)
                        }
                    )
                }
            }
        }
    }
}

/**
 * Composable untuk menampilkan satu item buku dalam list
 */
@Composable
fun BookRow(item: BookItem, onClick: () -> Unit) {
    val vi = item.volumeInfo
    val authors = vi.authors?.joinToString(", ") ?: "-"
    val cover = secureImageUrl(
        vi.imageLinks?.thumbnail
            ?: vi.imageLinks?.smallThumbnail
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Cover buku
        AsyncImage(
            model = cover,
            contentDescription = "Cover buku ${vi.title}",
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.LightGray)
        )

        Spacer(Modifier.width(12.dp))

        // Informasi buku
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = vi.title ?: "-",
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = authors,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

/**
 * Helper function untuk mengubah URL http menjadi https
 * Google Books API terkadang mengembalikan URL http
 */
fun secureImageUrl(url: String?): String? {
    return url?.replace("http://", "https://")
}