package io.github.alissonjr98.mylibrary.ui.prices

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.PriceRecord
import io.github.alissonjr98.mylibrary.domain.model.PriceSource
import io.github.alissonjr98.mylibrary.domain.model.StoreType
import io.github.alissonjr98.mylibrary.domain.pricing.PriceComparator
import io.github.alissonjr98.mylibrary.domain.pricing.PriceComparisonSummary
import io.github.alissonjr98.mylibrary.domain.repository.BookRepository
import io.github.alissonjr98.mylibrary.domain.repository.PriceRepository
import io.github.alissonjr98.mylibrary.worker.PriceAlertWorker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BookPricesUiState(
    val book: Book? = null,
    val records: List<PriceRecord> = emptyList(),
    val summary: PriceComparisonSummary? = null
)

@HiltViewModel
class BookPricesViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val bookRepository: BookRepository,
    private val priceRepository: PriceRepository
) : ViewModel() {

    private val bookId: Long = savedStateHandle.get<Long>("bookId") ?: -1L

    val uiState: StateFlow<BookPricesUiState> = combine(
        bookRepository.observeBookById(bookId),
        priceRepository.observePricesForBook(bookId)
    ) { book, records ->
        BookPricesUiState(
            book = book,
            records = records,
            summary = PriceComparator.summarize(records)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BookPricesUiState())

    fun addPrice(store: StoreType, priceText: String, shippingText: String, url: String) {
        val priceCents = parseCents(priceText) ?: return
        val shippingCents = parseCents(shippingText) ?: 0L
        val currentBook = uiState.value.book ?: return

        val record = PriceRecord(
            bookId = bookId,
            store = store,
            priceCents = priceCents,
            shippingCents = shippingCents,
            url = url.trim().ifBlank { null },
            source = PriceSource.MANUAL,
            isEbook = store == StoreType.PLAY_BOOKS
        )

        viewModelScope.launch {
            priceRepository.addPrice(record)
            val target = currentBook.targetPriceCents
            if (target != null && record.totalCents <= target) {
                enqueuePriceAlert(currentBook.title, record.totalCents, target)
            }
        }
    }

    fun updateTargetPrice(targetText: String) {
        val currentBook = uiState.value.book ?: return
        val targetCents = parseCents(targetText)
        viewModelScope.launch {
            bookRepository.saveBook(currentBook.copy(targetPriceCents = targetCents))
        }
    }

    fun deletePrice(record: PriceRecord) {
        viewModelScope.launch {
            priceRepository.deletePrice(record)
        }
    }

    private fun enqueuePriceAlert(bookTitle: String, totalCents: Long, targetCents: Long) {
        val data = Data.Builder()
            .putString(PriceAlertWorker.KEY_BOOK_TITLE, bookTitle)
            .putLong(PriceAlertWorker.KEY_TOTAL_CENTS, totalCents)
            .putLong(PriceAlertWorker.KEY_TARGET_CENTS, targetCents)
            .build()
        val request = OneTimeWorkRequestBuilder<PriceAlertWorker>()
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }

    private fun parseCents(raw: String): Long? =
        raw.trim().replace(",", ".").toDoubleOrNull()?.let { (it * 100).toLong() }
}
