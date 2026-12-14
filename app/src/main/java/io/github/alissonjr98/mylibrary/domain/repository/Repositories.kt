package io.github.alissonjr98.mylibrary.domain.repository

import io.github.alissonjr98.mylibrary.data.local.dao.AuthorCountRow
import io.github.alissonjr98.mylibrary.data.local.dao.GenreCountRow
import io.github.alissonjr98.mylibrary.data.local.dao.MonthCountRow
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.PriceRecord
import io.github.alissonjr98.mylibrary.domain.model.ReadingGoal
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeAllBooks(): Flow<List<Book>>
    fun observeBookById(id: Long): Flow<Book?>
    suspend fun getBookById(id: Long): Book?
    suspend fun getAllBooksOnce(): List<Book>
    suspend fun findDuplicate(book: Book): Book?
    suspend fun saveBook(book: Book): Long
    suspend fun deleteBook(book: Book)

    fun observeReadCountTotal(): Flow<Int>
    fun observeReadCountInYear(year: Int): Flow<Int>
    fun observeGenreDistributionAll(): Flow<List<GenreCountRow>>
    fun observeGenreDistributionByYear(year: Int): Flow<List<GenreCountRow>>
    fun observeMonthlyReadsInYear(year: Int): Flow<List<MonthCountRow>>
    fun observeTotalPagesRead(): Flow<Int>
    fun observeTopAuthor(): Flow<AuthorCountRow?>
}

interface PriceRepository {
    fun observePricesForBook(bookId: Long): Flow<List<PriceRecord>>
    suspend fun getAllPricesOnce(): List<PriceRecord>
    suspend fun addPrice(record: PriceRecord): Long
    suspend fun deletePrice(record: PriceRecord)
}

interface ReadingGoalRepository {
    fun observeGoal(year: Int): Flow<ReadingGoal?>
    suspend fun getAllGoalsOnce(): List<ReadingGoal>
    suspend fun setGoal(goal: ReadingGoal)
}
