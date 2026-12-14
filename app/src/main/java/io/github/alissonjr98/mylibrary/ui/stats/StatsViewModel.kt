package io.github.alissonjr98.mylibrary.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.ReadingGoal
import io.github.alissonjr98.mylibrary.domain.repository.BookRepository
import io.github.alissonjr98.mylibrary.domain.repository.ReadingGoalRepository
import io.github.alissonjr98.mylibrary.domain.stats.GenreSlice
import io.github.alissonjr98.mylibrary.domain.stats.StatsCalculator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class StatsUiState(
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val genreScopeAll: Boolean = true,
    val totalReadAllTime: Int = 0,
    val totalReadInYear: Int = 0,
    val totalPagesRead: Int = 0,
    val averageDaysPerBook: Double? = null,
    val topAuthor: String? = null,
    val topGenre: BookGenre? = null,
    val goalTarget: Int? = null,
    val genreSlices: List<GenreSlice> = emptyList(),
    val monthlyReads: List<Int> = List(12) { 0 }
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatsViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val goalRepository: ReadingGoalRepository
) : ViewModel() {

    private val selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    private val genreScopeAll = MutableStateFlow(true)

    private val yearStatsFlow = selectedYear.flatMapLatest { year ->
        combine(
            bookRepository.observeReadCountInYear(year),
            bookRepository.observeMonthlyReadsInYear(year),
            goalRepository.observeGoal(year),
            genreScopeAll.flatMapLatest { all ->
                if (all) bookRepository.observeGenreDistributionAll()
                else bookRepository.observeGenreDistributionByYear(year)
            }
        ) { readInYear, monthlyRows, goal, genreRows ->
            YearBundle(
                year = year,
                readInYear = readInYear,
                monthly = StatsCalculator.monthlySeries(monthlyRows),
                goalTarget = goal?.targetBooks,
                slices = StatsCalculator.genreSlices(genreRows)
            )
        }
    }

    val uiState: StateFlow<StatsUiState> = combine(
        bookRepository.observeReadCountTotal(),
        bookRepository.observeTotalPagesRead(),
        bookRepository.observeTopAuthor(),
        bookRepository.observeAllBooks(),
        yearStatsFlow,
        genreScopeAll
    ) { values ->
        val totalRead = values[0] as Int
        val totalPages = values[1] as Int
        val topAuthorRow = values[2] as? io.github.alissonjr98.mylibrary.data.local.dao.AuthorCountRow
        @Suppress("UNCHECKED_CAST")
        val allBooks = values[3] as List<io.github.alissonjr98.mylibrary.domain.model.Book>
        val bundle = values[4] as YearBundle
        val scopeAll = values[5] as Boolean

        StatsUiState(
            selectedYear = bundle.year,
            genreScopeAll = scopeAll,
            totalReadAllTime = totalRead,
            totalReadInYear = bundle.readInYear,
            totalPagesRead = totalPages,
            averageDaysPerBook = StatsCalculator.averageDaysPerBook(allBooks),
            topAuthor = topAuthorRow?.author,
            topGenre = bundle.slices.firstOrNull()?.genre,
            goalTarget = bundle.goalTarget,
            genreSlices = bundle.slices,
            monthlyReads = bundle.monthly
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    fun changeYear(delta: Int) {
        selectedYear.value = (selectedYear.value + delta).coerceIn(1990, 2100)
    }

    fun setGenreScopeAll(all: Boolean) {
        genreScopeAll.value = all
    }

    fun saveGoal(targetBooks: Int) {
        if (targetBooks <= 0) return
        val year = selectedYear.value
        viewModelScope.launch {
            goalRepository.setGoal(ReadingGoal(year = year, targetBooks = targetBooks))
        }
    }

    private data class YearBundle(
        val year: Int,
        val readInYear: Int,
        val monthly: List<Int>,
        val goalTarget: Int?,
        val slices: List<GenreSlice>
    )
}
