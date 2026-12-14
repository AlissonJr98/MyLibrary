package io.github.alissonjr98.mylibrary.domain.stats

import io.github.alissonjr98.mylibrary.data.local.dao.GenreCountRow
import io.github.alissonjr98.mylibrary.data.local.dao.MonthCountRow
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StatsCalculatorTest {

    @Test
    fun `calculates average days across year boundary and ignores books without dates`() {
        val books = listOf(
            // 2025-12-28 -> 2026-01-03 = 6 days diff + 1 = 7 days
            Book(title = "A", readingStatus = ReadingStatus.READ, startDate = "2025-12-28", finishDate = "2026-01-03"),
            // Same day = 1 day
            Book(title = "B", readingStatus = ReadingStatus.READ, startDate = "2026-02-10", finishDate = "2026-02-10"),
            // Missing finish date -> ignored
            Book(title = "C", readingStatus = ReadingStatus.READ, startDate = "2026-03-01", finishDate = null),
            // Not read -> ignored
            Book(title = "D", readingStatus = ReadingStatus.READING, startDate = "2026-01-01", finishDate = "2026-01-10")
        )
        assertEquals(4.0, StatsCalculator.averageDaysPerBook(books)!!, 0.01)
    }

    @Test
    fun `returns null when no valid dated books exist`() {
        val books = listOf(Book(title = "No Date", readingStatus = ReadingStatus.READ))
        assertNull(StatsCalculator.averageDaysPerBook(books))
    }

    @Test
    fun `builds 12 month series and genre percentages`() {
        val series = StatsCalculator.monthlySeries(
            listOf(MonthCountRow("01", 2), MonthCountRow("12", 5))
        )
        assertEquals(12, series.size)
        assertEquals(2, series[0])
        assertEquals(0, series[5])
        assertEquals(5, series[11])

        val slices = StatsCalculator.genreSlices(
            listOf(GenreCountRow(BookGenre.FANTASY, 3), GenreCountRow(BookGenre.SCI_FI, 1))
        )
        assertEquals(75f, slices[0].percentage, 0.01f)
        assertEquals(25f, slices[1].percentage, 0.01f)
    }
}
