package io.github.alissonjr98.mylibrary.ui.bookform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.IsbnValidator
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus
import io.github.alissonjr98.mylibrary.domain.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BookFormUiState(
    val id: Long = 0L,
    val title: String = "",
    val subtitle: String = "",
    val authorsText: String = "",
    val genre: BookGenre = BookGenre.OTHER,
    val isbn: String = "",
    val publisher: String = "",
    val publishedYear: String = "",
    val pageCount: String = "",
    val language: String = "pt",
    val synopsis: String = "",
    val coverUrl: String = "",
    val owned: Boolean = true,
    val readingStatus: ReadingStatus = ReadingStatus.WANT_TO_READ,
    val targetPriceText: String = "",
    val notes: String = "",
    val errorMessage: String? = null,
    val duplicateFound: Book? = null,
    val savedSuccessfully: Boolean = false
)

@HiltViewModel
class BookFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val bookRepository: BookRepository
) : ViewModel() {

    private val initialBookId: Long = savedStateHandle.get<Long>("bookId") ?: -1L
    private val initialWishlist: Boolean = savedStateHandle.get<Boolean>("wishlist") ?: false

    private val _uiState = MutableStateFlow(BookFormUiState(owned = !initialWishlist))
    val uiState: StateFlow<BookFormUiState> = _uiState.asStateFlow()

    init {
        if (initialBookId > 0L) {
            viewModelScope.launch {
                bookRepository.getBookById(initialBookId)?.let { book ->
                    _uiState.update {
                        it.copy(
                            id = book.id,
                            title = book.title,
                            subtitle = book.subtitle.orEmpty(),
                            authorsText = book.authors.joinToString(", "),
                            genre = book.genre,
                            isbn = book.isbn13 ?: book.isbn10.orEmpty(),
                            publisher = book.publisher.orEmpty(),
                            publishedYear = book.publishedYear?.toString().orEmpty(),
                            pageCount = book.pageCount?.toString().orEmpty(),
                            language = book.language.orEmpty(),
                            synopsis = book.synopsis.orEmpty(),
                            coverUrl = book.coverUrl.orEmpty(),
                            owned = book.owned,
                            readingStatus = book.readingStatus,
                            targetPriceText = book.targetPriceCents?.let { c -> "%.2f".format(c / 100.0) }.orEmpty(),
                            notes = book.notes.orEmpty()
                        )
                    }
                }
            }
        }
    }

    fun updateState(transform: (BookFormUiState) -> BookFormUiState) {
        _uiState.update { transform(it).copy(errorMessage = null) }
    }

    fun dismissDuplicateWarning() {
        _uiState.update { it.copy(duplicateFound = null) }
    }

    fun save(forceIfDuplicate: Boolean = false) {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "O título é obrigatório.") }
            return
        }

        val cleanIsbn = IsbnValidator.normalize(state.isbn)
        if (cleanIsbn.isNotEmpty() && !IsbnValidator.isValid(cleanIsbn)) {
            _uiState.update { it.copy(errorMessage = "ISBN inválido (verifique os dígitos).") }
            return
        }

        val isbn10 = if (cleanIsbn.length == 10) cleanIsbn else null
        val isbn13 = if (cleanIsbn.length == 13) cleanIsbn else null
        val targetCents = state.targetPriceText
            .replace(",", ".")
            .toDoubleOrNull()
            ?.let { (it * 100).toLong() }

        val book = Book(
            id = state.id,
            title = state.title.trim(),
            subtitle = state.subtitle.trim().ifBlank { null },
            authors = state.authorsText.split(",").map { it.trim() }.filter { it.isNotBlank() },
            genre = state.genre,
            isbn10 = isbn10,
            isbn13 = isbn13,
            publisher = state.publisher.trim().ifBlank { null },
            publishedYear = state.publishedYear.toIntOrNull(),
            pageCount = state.pageCount.toIntOrNull(),
            language = state.language.trim().ifBlank { null },
            synopsis = state.synopsis.trim().ifBlank { null },
            coverUrl = state.coverUrl.trim().ifBlank { null },
            owned = state.owned,
            readingStatus = state.readingStatus,
            targetPriceCents = if (!state.owned) targetCents else null,
            notes = state.notes.trim().ifBlank { null }
        )

        viewModelScope.launch {
            if (!forceIfDuplicate && state.id == 0L) {
                val duplicate = bookRepository.findDuplicate(book)
                if (duplicate != null) {
                    _uiState.update { it.copy(duplicateFound = duplicate) }
                    return@launch
                }
            }
            bookRepository.saveBook(book)
            _uiState.update { it.copy(duplicateFound = null, savedSuccessfully = true) }
        }
    }
}
