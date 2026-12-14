package io.github.alissonjr98.mylibrary.data.local.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import io.github.alissonjr98.mylibrary.data.local.entity.BookEntity
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus
import kotlinx.coroutines.flow.Flow

data class GenreCountRow(
    val genre: BookGenre,
    val count: Int
)

data class MonthCountRow(
    val month: String, // "01".."12"
    val count: Int
)

data class AuthorCountRow(
    @ColumnInfo(name = "primary_author") val author: String,
    val count: Int
)

@Dao
interface BookDao {

    @Query("SELECT * FROM books ORDER BY created_at DESC")
    fun observeAllBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :id")
    fun observeBookById(id: Long): Flow<BookEntity?>

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun getBookById(id: Long): BookEntity?

    @Query("SELECT * FROM books")
    suspend fun getAllBooksOnce(): List<BookEntity>

    @Query(
        """
        SELECT * FROM books
        WHERE (:isbn13 IS NOT NULL AND isbn13 = :isbn13)
           OR (:isbn10 IS NOT NULL AND isbn10 = :isbn10)
           OR (LOWER(TRIM(title)) = LOWER(TRIM(:title)) AND LOWER(TRIM(primary_author)) = LOWER(TRIM(:primaryAuthor)))
        LIMIT 1
        """
    )
    suspend fun findDuplicate(
        isbn13: String?,
        isbn10: String?,
        title: String,
        primaryAuthor: String
    ): BookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(book: BookEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(books: List<BookEntity>)

    @Update
    suspend fun update(book: BookEntity)

    @Delete
    suspend fun delete(book: BookEntity)

    // --- Estatísticas (consultas SQL diretas no Room) ---

    @Query("SELECT COUNT(*) FROM books WHERE reading_status = :status")
    fun observeReadCountTotal(status: ReadingStatus = ReadingStatus.READ): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) FROM books
        WHERE reading_status = 'READ' AND finish_date LIKE :yearPrefix
        """
    )
    fun observeReadCountInYear(yearPrefix: String): Flow<Int>

    @Query(
        """
        SELECT genre, COUNT(*) as count FROM books
        WHERE reading_status = 'READ'
        GROUP BY genre
        ORDER BY count DESC
        """
    )
    fun observeGenreDistributionAll(): Flow<List<GenreCountRow>>

    @Query(
        """
        SELECT genre, COUNT(*) as count FROM books
        WHERE reading_status = 'READ' AND finish_date LIKE :yearPrefix
        GROUP BY genre
        ORDER BY count DESC
        """
    )
    fun observeGenreDistributionByYear(yearPrefix: String): Flow<List<GenreCountRow>>

    @Query(
        """
        SELECT SUBSTR(finish_date, 6, 2) as month, COUNT(*) as count FROM books
        WHERE reading_status = 'READ' AND finish_date LIKE :yearPrefix
        GROUP BY month
        ORDER BY month ASC
        """
    )
    fun observeMonthlyReadsInYear(yearPrefix: String): Flow<List<MonthCountRow>>

    @Query(
        """
        SELECT COALESCE(SUM(page_count), 0) FROM books
        WHERE reading_status = 'READ'
        """
    )
    fun observeTotalPagesRead(): Flow<Int>

    @Query(
        """
        SELECT primary_author, COUNT(*) as count FROM books
        WHERE reading_status = 'READ' AND primary_author != ''
        GROUP BY primary_author
        ORDER BY count DESC
        LIMIT 1
        """
    )
    fun observeTopAuthor(): Flow<AuthorCountRow?>
}
