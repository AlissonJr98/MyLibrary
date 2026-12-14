package io.github.alissonjr98.mylibrary.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus
import io.github.alissonjr98.mylibrary.domain.repository.BookRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class BookDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val bookRepository: BookRepository
) : ViewModel() {

    private val bookId: Long = savedStateHandle.get<Long>("bookId") ?: -1L

    val book: StateFlow<Book?> = bookRepository.observeBookById(bookId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun updateStatus(status: ReadingStatus, startDate: String?, finishDate: String?) {
        val current = book.value ?: return
        viewModelScope.launch {
            bookRepository.saveBook(
                current.copy(
                    readingStatus = status,
                    startDate = startDate?.trim()?.ifBlank { null },
                    finishDate = finishDate?.trim()?.ifBlank { null }
                )
            )
        }
    }

    fun updateRating(rating: Int) {
        val current = book.value ?: return
        viewModelScope.launch {
            bookRepository.saveBook(current.copy(rating = rating.coerceIn(0, 5)))
        }
    }

    fun updateNotes(notes: String) {
        val current = book.value ?: return
        viewModelScope.launch {
            bookRepository.saveBook(current.copy(notes = notes.ifBlank { null }))
        }
    }

    fun updateCurrentPage(pageText: String) {
        val current = book.value ?: return
        val page = pageText.toIntOrNull()
        viewModelScope.launch {
            bookRepository.saveBook(current.copy(currentPage = page))
        }
    }

    fun toggleOwned() {
        val current = book.value ?: return
        viewModelScope.launch {
            bookRepository.saveBook(current.copy(owned = !current.owned))
        }
    }

    fun deleteBook(onDeleted: () -> Unit) {
        val current = book.value ?: return
        viewModelScope.launch {
            bookRepository.deleteBook(current)
            onDeleted()
        }
    }

    fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
