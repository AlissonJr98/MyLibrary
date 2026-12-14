package io.github.alissonjr98.mylibrary.data.backup

import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSerializerTest {

    @Test
    fun `round-trips JSON backup and rejects malformed JSON safely`() {
        val books = listOf(Book(id = 1, title = "Duna", authors = listOf("Frank Herbert"), genre = BookGenre.SCI_FI))
        val json = BackupSerializer.exportJson(books, emptyList(), emptyList())
        val parsed = BackupSerializer.parseJson(json)
        assertTrue(parsed.isSuccess)
        assertEquals("Duna", parsed.getOrThrow().books.first().title)

        val broken = BackupSerializer.parseJson("{ invalid json")
        assertTrue(broken.isFailure)
    }

    @Test
    fun `imports Goodreads CSV mapping shelves and ISBN13`() {
        val csv = """
            Title,Author,ISBN,ISBN13,Publisher,Year Published,Number of Pages,Exclusive Shelf,My Rating,Date Read,My Review
            "Clean Code","Robert C. Martin","=""0132350882""","=""9780132350884""","Prentice Hall",2008,464,read,5,2026/05/12,"Excelente"
        """.trimIndent()

        val result = BackupSerializer.parseGoodreadsCsv(csv)
        assertTrue(result.isSuccess)
        val book = result.getOrThrow().first()
        assertEquals("Clean Code", book.title)
        assertEquals("9780132350884", book.isbn13)
        assertEquals(ReadingStatus.READ, book.readingStatus)
        assertEquals("2026-05-12", book.finishDate)
        assertEquals(5, book.rating)
    }
}
