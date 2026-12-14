package io.github.alissonjr98.mylibrary.data.repository

import io.github.alissonjr98.mylibrary.data.local.dao.AuthorCountRow
import io.github.alissonjr98.mylibrary.data.local.dao.BookDao
import io.github.alissonjr98.mylibrary.data.local.dao.GenreCountRow
import io.github.alissonjr98.mylibrary.data.local.dao.MonthCountRow
import io.github.alissonjr98.mylibrary.data.local.dao.PriceRecordDao
import io.github.alissonjr98.mylibrary.data.local.dao.ReadingGoalDao
import io.github.alissonjr98.mylibrary.data.local.mapper.toDomain
import io.github.alissonjr98.mylibrary.data.local.mapper.toEntity
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.PriceRecord
import io.github.alissonjr98.mylibrary.domain.model.ReadingGoal
import io.github.alissonjr98.mylibrary.domain.repository.BookRepository
import io.github.alissonjr98.mylibrary.domain.repository.PriceRepository
import io.github.alissonjr98.mylibrary.domain.repository.ReadingGoalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepositoryImpl @Inject constructor(
    private val bookDao: BookDao
) : BookRepository {

    override fun observeAllBooks(): Flow<List<Book>> =
        bookDao.observeAllBooks().map { list -> list.map { it.toDomain() } }

    override fun observeBookById(id: Long): Flow<Book?> =
        bookDao.observeBookById(id).map { it?.toDomain() }

    override suspend fun getBookById(id: Long): Book? =
        bookDao.getBookById(id)?.toDomain()

    override suspend fun getAllBooksOnce(): List<Book> =
        bookDao.getAllBooksOnce().map { it.toDomain() }

    override suspend fun findDuplicate(book: Book): Book? =
        bookDao.findDuplicate(
            isbn13 = book.isbn13,
            isbn10 = book.isbn10,
            title = book.title,
            primaryAuthor = book.primaryAuthor
        )?.toDomain()

    override suspend fun saveBook(book: Book): Long =
        bookDao.insert(book.toEntity())

    override suspend fun deleteBook(book: Book) {
        bookDao.delete(book.toEntity())
    }

    override fun observeReadCountTotal(): Flow<Int> =
        bookDao.observeReadCountTotal()

    override fun observeReadCountInYear(year: Int): Flow<Int> =
        bookDao.observeReadCountInYear("$year-%")

    override fun observeGenreDistributionAll(): Flow<List<GenreCountRow>> =
        bookDao.observeGenreDistributionAll()

    override fun observeGenreDistributionByYear(year: Int): Flow<List<GenreCountRow>> =
        bookDao.observeGenreDistributionByYear("$year-%")

    override fun observeMonthlyReadsInYear(year: Int): Flow<List<MonthCountRow>> =
        bookDao.observeMonthlyReadsInYear("$year-%")

    override fun observeTotalPagesRead(): Flow<Int> =
        bookDao.observeTotalPagesRead()

    override fun observeTopAuthor(): Flow<AuthorCountRow?> =
        bookDao.observeTopAuthor()
}

@Singleton
class PriceRepositoryImpl @Inject constructor(
    private val priceRecordDao: PriceRecordDao
) : PriceRepository {

    override fun observePricesForBook(bookId: Long): Flow<List<PriceRecord>> =
        priceRecordDao.observePricesForBook(bookId).map { list -> list.map { it.toDomain() } }

    override suspend fun getAllPricesOnce(): List<PriceRecord> =
        priceRecordDao.getAllOnce().map { it.toDomain() }

    override suspend fun addPrice(record: PriceRecord): Long =
        priceRecordDao.insert(record.toEntity())

    override suspend fun deletePrice(record: PriceRecord) {
        priceRecordDao.delete(record.toEntity())
    }
}

@Singleton
class ReadingGoalRepositoryImpl @Inject constructor(
    private val readingGoalDao: ReadingGoalDao
) : ReadingGoalRepository {

    override fun observeGoal(year: Int): Flow<ReadingGoal?> =
        readingGoalDao.observeGoal(year).map { it?.toDomain() }

    override suspend fun getAllGoalsOnce(): List<ReadingGoal> =
        readingGoalDao.getAllOnce().map { it.toDomain() }

    override suspend fun setGoal(goal: ReadingGoal) {
        readingGoalDao.upsert(goal.toEntity())
    }
}
