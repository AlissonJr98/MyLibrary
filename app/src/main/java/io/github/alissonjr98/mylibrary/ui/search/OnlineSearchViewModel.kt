package io.github.alissonjr98.mylibrary.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.alissonjr98.mylibrary.data.repository.OnlineBookResult
import io.github.alissonjr98.mylibrary.data.repository.OnlineBookSearchRepository
import io.github.alissonjr98.mylibrary.data.repository.SearchOutcome
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.PriceRecord
import io.github.alissonjr98.mylibrary.domain.model.PriceSource
import io.github.alissonjr98.mylibrary.domain.model.StoreType
import io.github.alissonjr98.mylibrary.domain.repository.BookRepository
import io.github.alissonjr98.mylibrary.domain.repository.PriceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnlineSearchUiState(
    val query: String = "",
    val portugueseOnly: Boolean = true,
    val isLoading: Boolean = false,
    val results: List<OnlineBookResult> = emptyList(),
    val hasMore: Boolean = false,
    val errorMessage: String? = null,
    val pendingDuplicate: OnlineBookResult? = null,
    val duplicateExistingTitle: String? = null,
    val addedMessage: String? = null
)

@HiltViewModel
class OnlineSearchViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val searchRepository: OnlineBookSearchRepository,
    private val bookRepository: BookRepository,
    private val priceRepository: PriceRepository
) : ViewModel() {

    private val isWishlist: Boolean = savedStateHandle.get<Boolean>("wishlist") ?: false
    private val initialQuery: String = savedStateHandle.get<String>("query") ?: ""

    private val _uiState = MutableStateFlow(OnlineSearchUiState(query = initialQuery))
    val uiState: StateFlow<OnlineSearchUiState> = _uiState.asStateFlow()

    private var currentPage = 0
    private var searchJob: Job? = null

    init {
        if (initialQuery.isNotBlank()) {
            triggerSearch(initialQuery, immediate = true)
        }
    }

    fun onQueryChanged(newQuery: String) {
        _uiState.update { it.copy(query = newQuery, errorMessage = null) }
        triggerSearch(newQuery, immediate = false)
    }

    fun onTogglePortugueseOnly(enabled: Boolean) {
        _uiState.update { it.copy(portugueseOnly = enabled) }
        triggerSearch(_uiState.value.query, immediate = true)
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || !state.hasMore) return
        currentPage += 1
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val outcome = searchRepository.search(state.query, state.portugueseOnly, currentPage)) {
                is SearchOutcome.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        results = it.results + outcome.items,
                        hasMore = outcome.hasMore
                    )
                }
                is SearchOutcome.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = outcome.message)
                }
            }
        }
    }

    fun addResult(result: OnlineBookResult, force: Boolean = false) {
        viewModelScope.launch {
            val bookToSave = result.book.copy(owned = !isWishlist)
            if (!force) {
                val dup = bookRepository.findDuplicate(bookToSave)
                if (dup != null) {
                    _uiState.update {
                        it.copy(pendingDuplicate = result, duplicateExistingTitle = dup.title)
                    }
                    return@launch
                }
            }
            val newId = bookRepository.saveBook(bookToSave)
            // Camada 2 de preços: se a Google Books retornou preço de e-book, já registra!
            result.ebookPriceCents?.let { cents ->
                priceRepository.addPrice(
                    PriceRecord(
                        bookId = newId,
                        store = StoreType.PLAY_BOOKS,
                        priceCents = cents,
                        url = result.ebookBuyUrl,
                        source = PriceSource.API,
                        isEbook = true
                    )
                )
            }
            _uiState.update {
                it.copy(
                    pendingDuplicate = null,
                    duplicateExistingTitle = null,
                    addedMessage = "\"${bookToSave.title}\" adicionado!"
                )
            }
        }
    }

    fun dismissDuplicate() {
        _uiState.update { it.copy(pendingDuplicate = null, duplicateExistingTitle = null) }
    }

    fun clearAddedMessage() {
        _uiState.update { it.copy(addedMessage = null) }
    }

    private fun triggerSearch(query: String, immediate: Boolean) {
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _uiState.update { it.copy(results = emptyList(), hasMore = false, isLoading = false) }
            return
        }
        currentPage = 0
        searchJob = viewModelScope.launch {
            if (!immediate) delay(450L)
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val outcome = searchRepository.search(query, _uiState.value.portugueseOnly, 0)) {
                is SearchOutcome.Success -> _uiState.update {
                    it.copy(isLoading = false, results = outcome.items, hasMore = outcome.hasMore)
                }
                is SearchOutcome.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = outcome.message, results = emptyList())
                }
            }
        }
    }
}
