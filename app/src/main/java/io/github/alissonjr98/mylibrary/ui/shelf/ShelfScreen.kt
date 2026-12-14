package io.github.alissonjr98.mylibrary.ui.shelf

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus
import kotlinx.coroutines.launch

@Composable
fun ShelfScreen(
    state: ShelfUiState,
    isWishlist: Boolean,
    onTabSelected: (ShelfTab) -> Unit,
    onSearchChanged: (String) -> Unit,
    onGenreSelected: (BookGenre?) -> Unit,
    onSortSelected: (SortOption) -> Unit,
    onBookClick: (Long) -> Unit,
    onAdvanceStatus: (Book) -> Unit,
    onDeleteBook: (Book) -> Unit,
    onUndoDelete: () -> Unit,
    onAddBookClick: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showSortMenu by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddBookClick) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar livro")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!isWishlist) {
                val tabs = listOf(
                    ShelfTab.ALL_OWNED to "Estante",
                    ShelfTab.READING to "Lendo",
                    ShelfTab.READ to "Lidos",
                    ShelfTab.WANT_TO_READ to "Quero ler"
                )
                ScrollableTabRow(
                    selectedTabIndex = tabs.indexOfFirst { it.first == state.selectedTab }.coerceAtLeast(0),
                    edgePadding = 12.dp
                ) {
                    tabs.forEach { (tab, label) ->
                        Tab(
                            selected = state.selectedTab == tab,
                            onClick = { onTabSelected(tab) },
                            text = { Text(label) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChanged,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Buscar por título, autor ou ISBN") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Default.Sort, contentDescription = "Ordenar")
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        SortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        when (option) {
                                            SortOption.RECENT -> "Mais recentes"
                                            SortOption.TITLE -> "Título (A-Z)"
                                            SortOption.AUTHOR -> "Autor (A-Z)"
                                            SortOption.RATING -> "Melhor avaliação"
                                        }
                                    )
                                },
                                onClick = {
                                    onSortSelected(option)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.selectedGenre == null,
                        onClick = { onGenreSelected(null) },
                        label = { Text("Todos") }
                    )
                }
                items(BookGenre.entries) { genre ->
                    FilterChip(
                        selected = state.selectedGenre == genre,
                        onClick = {
                            onGenreSelected(if (state.selectedGenre == genre) null else genre)
                        },
                        label = { Text(genre.displayNamePt) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (state.books.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Book,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isWishlist) "Sua lista de desejos está vazia" else "Nenhum livro encontrado",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Toque no botão + para adicionar seu primeiro livro.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.books,
                        key = { it.id },
                        contentType = { "book_card" }
                    ) { book ->
                        BookListCard(
                            book = book,
                            onClick = { onBookClick(book.id) },
                            onAdvanceStatus = { onAdvanceStatus(book) },
                            onDelete = {
                                onDeleteBook(book)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "\"${book.title}\" removido",
                                        actionLabel = "Desfazer",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        onUndoDelete()
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BookListCard(
    book: Book,
    onClick: () -> Unit,
    onAdvanceStatus: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!book.coverUrl.isNullOrBlank()) {
                AsyncImage(
                    model = book.coverUrl,
                    contentDescription = "Capa de ${book.title}",
                    modifier = Modifier.size(width = 56.dp, height = 84.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier.size(width = 56.dp, height = 84.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Book,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (book.authors.isNotEmpty()) {
                    Text(
                        text = book.authors.joinToString(", "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = onAdvanceStatus,
                        label = {
                            Text(
                                when (book.readingStatus) {
                                    ReadingStatus.WANT_TO_READ -> "Quero ler"
                                    ReadingStatus.READING -> "Lendo"
                                    ReadingStatus.READ -> "Lido"
                                }
                            )
                        }
                    )
                    Text(
                        text = book.genre.displayNamePt,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Excluir livro")
            }
        }
    }
}
