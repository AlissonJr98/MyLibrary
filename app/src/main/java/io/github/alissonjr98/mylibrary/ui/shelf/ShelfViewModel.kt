package io.github.alissonjr98.mylibrary.ui.shelf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus
import io.github.alissonjr98.mylibrary.domain.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

enum class ShelfTab { ALL_OWNED, READING, READ, WANT_TO_READ }
enum class SortOption { RECENT, TITLE, AUTHOR, RATING }

data class ShelfUiState(
    val books: List<Book> = emptyList(),
    val selectedTab: ShelfTab = ShelfTab.ALL_OWNED,
    val searchQuery: String = "",
    val selectedGenre: BookGenre? = null,
    val sortOption: SortOption = SortOption.RECENT
)

@HiltViewModel
class ShelfViewModel @Inject constructor(
    private val bookRepository: BookRepository
) : ViewModel() {

    private val selectedTab = MutableStateFlow(ShelfTab.ALL_OWNED)
    private val searchQuery = MutableStateFlow("")
    private val selectedGenre = MutableStateFlow<BookGenre?>(null)
    private val sortOption = MutableStateFlow(SortOption.RECENT)

    private var lastDeletedBook: Book? = null

    val shelfState: StateFlow<ShelfUiState> = combine(
        bookRepository.observeAllBooks(),
        selectedTab,
        searchQuery,
        selectedGenre,
        sortOption
    ) { allBooks, tab, query, genre, sort ->
        val filtered = allBooks
            .filter { it.owned }
            .filter { book ->
                when (tab) {
                    ShelfTab.ALL_OWNED -> true
                    ShelfTab.READING -> book.readingStatus == ReadingStatus.READING
                    ShelfTab.READ -> book.readingStatus == ReadingStatus.READ
                    ShelfTab.WANT_TO_READ -> book.readingStatus == ReadingStatus.WANT_TO_READ
                }
            }
            .applyCommonFilters(query, genre, sort)

        ShelfUiState(
            books = filtered,
            selectedTab = tab,
            searchQuery = query,
            selectedGenre = genre,
            sortOption = sort
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShelfUiState())

    val wishlistState: StateFlow<ShelfUiState> = combine(
        bookRepository.observeAllBooks(),
        searchQuery,
        selectedGenre,
        sortOption
    ) { allBooks, query, genre, sort ->
        val filtered = allBooks
            .filter { !it.owned }
            .applyCommonFilters(query, genre, sort)

        ShelfUiState(
            books = filtered,
            searchQuery = query,
            selectedGenre = genre,
            sortOption = sort
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShelfUiState())

    fun onTabSelected(tab: ShelfTab) {
        selectedTab.value = tab
    }

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }

    fun onGenreFilterSelected(genre: BookGenre?) {
        selectedGenre.value = genre
    }

    fun onSortSelected(option: SortOption) {
        sortOption.value = option
    }

    fun advanceReadingStatus(book: Book) {
        val today = todayIso()
        val updated = when (book.readingStatus) {
            ReadingStatus.WANT_TO_READ -> book.copy(
                readingStatus = ReadingStatus.READING,
                startDate = book.startDate ?: today
            )
            ReadingStatus.READING -> book.copy(
                readingStatus = ReadingStatus.READ,
                startDate = book.startDate ?: today,
                finishDate = book.finishDate ?: today
            )
            ReadingStatus.READ -> book.copy(readingStatus = ReadingStatus.WANT_TO_READ)
        }
        viewModelScope.launch {
            bookRepository.saveBook(updated)
        }
    }

    fun deleteBook(book: Book) {
        lastDeletedBook = book
        viewModelScope.launch {
            bookRepository.deleteBook(book)
        }
    }

    fun undoDelete() {
        val toRestore = lastDeletedBook ?: return
        lastDeletedBook = null
        viewModelScope.launch {
            bookRepository.saveBook(toRestore.copy(id = 0L))
        }
    }

    private fun List<Book>.applyCommonFilters(
        query: String,
        genre: BookGenre?,
        sort: SortOption
    ): List<Book> {
        val q = query.trim().lowercase()
        val filtered = filter { book ->
            val matchesQuery = q.isBlank() ||
                book.title.lowercase().contains(q) ||
                book.authors.any { it.lowercase().contains(q) } ||
                (book.isbn13?.contains(q) == true)
            val matchesGenre = genre == null || book.genre == genre
            matchesQuery && matchesGenre
        }
        return when (sort) {
            SortOption.RECENT -> filtered.sortedByDescending { it.createdAt }
            SortOption.TITLE -> filtered.sortedBy { it.title.lowercase() }
            SortOption.AUTHOR -> filtered.sortedBy { it.primaryAuthor.lowercase() }
            SortOption.RATING -> filtered.sortedByDescending { it.rating }
        }
    }

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
