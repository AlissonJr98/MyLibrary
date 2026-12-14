package io.github.alissonjr98.mylibrary.domain.stats

import io.github.alissonjr98.mylibrary.data.local.dao.GenreCountRow
import io.github.alissonjr98.mylibrary.data.local.dao.MonthCountRow
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class GenreSlice(
    val genre: BookGenre,
    val count: Int,
    val percentage: Float
)

object StatsCalculator {

    private fun parseIsoDayMs(iso: String?): Long? {
        if (iso.isNullOrBlank()) return null
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return runCatching { fmt.parse(iso.trim())?.time }.getOrNull()
    }

    /**
     * Calcula a média de dias por livro lido (mínimo 1 dia quando início == término).
     * Ignora livros sem data válida ou com término anterior ao início.
     */
    fun averageDaysPerBook(books: List<Book>): Double? {
        val durations = books
            .filter { it.readingStatus == ReadingStatus.READ }
            .mapNotNull { book ->
                val start = parseIsoDayMs(book.startDate) ?: return@mapNotNull null
                val end = parseIsoDayMs(book.finishDate) ?: return@mapNotNull null
                if (end < start) return@mapNotNull null
                val days = TimeUnit.MILLISECONDS.toDays(end - start)
                (days + 1L).toDouble()
            }
        if (durations.isEmpty()) return null
        return durations.average()
    }

    fun monthlySeries(rows: List<MonthCountRow>): List<Int> {
        val map = rows.associate { (it.month.toIntOrNull() ?: 0) to it.count }
        return (1..12).map { month -> map[month] ?: 0 }
    }

    fun genreSlices(rows: List<GenreCountRow>): List<GenreSlice> {
        val total = rows.sumOf { it.count }
        if (total <= 0) return emptyList()
        return rows.map { row ->
            GenreSlice(
                genre = row.genre,
                count = row.count,
                percentage = (row.count.toFloat() / total.toFloat()) * 100f
            )
        }
    }
}
