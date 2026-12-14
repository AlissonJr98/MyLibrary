package io.github.alissonjr98.mylibrary.data.backup

import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.IsbnValidator
import io.github.alissonjr98.mylibrary.domain.model.PriceRecord
import io.github.alissonjr98.mylibrary.domain.model.PriceSource
import io.github.alissonjr98.mylibrary.domain.model.ReadingGoal
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus
import io.github.alissonjr98.mylibrary.domain.model.StoreType
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(
    val schemaVersion: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val books: List<BackupBookDto> = emptyList(),
    val prices: List<BackupPriceDto> = emptyList(),
    val goals: List<BackupGoalDto> = emptyList()
)

@Serializable
data class BackupBookDto(
    val id: Long,
    val title: String,
    val subtitle: String? = null,
    val authors: List<String> = emptyList(),
    val genre: String = BookGenre.OTHER.name,
    val isbn10: String? = null,
    val isbn13: String? = null,
    val publisher: String? = null,
    val publishedYear: Int? = null,
    val pageCount: Int? = null,
    val language: String? = null,
    val synopsis: String? = null,
    val coverUrl: String? = null,
    val externalApiId: String? = null,
    val owned: Boolean = true,
    val readingStatus: String = ReadingStatus.WANT_TO_READ.name,
    val targetPriceCents: Long? = null,
    val startDate: String? = null,
    val finishDate: String? = null,
    val rating: Int = 0,
    val notes: String? = null,
    val currentPage: Int? = null,
    val createdAt: Long = 0L
)

@Serializable
data class BackupPriceDto(
    val bookId: Long,
    val store: String,
    val priceCents: Long,
    val shippingCents: Long = 0L,
    val url: String? = null,
    val recordedAt: Long = 0L,
    val source: String = PriceSource.MANUAL.name,
    val isEbook: Boolean = false
)

@Serializable
data class BackupGoalDto(
    val year: Int,
    val targetBooks: Int
)

object BackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun exportJson(books: List<Book>, prices: List<PriceRecord>, goals: List<ReadingGoal>): String {
        val payload = BackupPayload(
            books = books.map {
                BackupBookDto(
                    id = it.id,
                    title = it.title,
                    subtitle = it.subtitle,
                    authors = it.authors,
                    genre = it.genre.name,
                    isbn10 = it.isbn10,
                    isbn13 = it.isbn13,
                    publisher = it.publisher,
                    publishedYear = it.publishedYear,
                    pageCount = it.pageCount,
                    language = it.language,
                    synopsis = it.synopsis,
                    coverUrl = it.coverUrl,
                    externalApiId = it.externalApiId,
                    owned = it.owned,
                    readingStatus = it.readingStatus.name,
                    targetPriceCents = it.targetPriceCents,
                    startDate = it.startDate,
                    finishDate = it.finishDate,
                    rating = it.rating,
                    notes = it.notes,
                    currentPage = it.currentPage,
                    createdAt = it.createdAt
                )
            },
            prices = prices.map {
                BackupPriceDto(
                    bookId = it.bookId,
                    store = it.store.name,
                    priceCents = it.priceCents,
                    shippingCents = it.shippingCents,
                    url = it.url,
                    recordedAt = it.recordedAt,
                    source = it.source.name,
                    isEbook = it.isEbook
                )
            },
            goals = goals.map { BackupGoalDto(it.year, it.targetBooks) }
        )
        return json.encodeToString(payload)
    }

    fun parseJson(raw: String): Result<BackupPayload> = runCatching {
        val payload = json.decodeFromString<BackupPayload>(raw)
        require(payload.schemaVersion >= 1) { "Versão de backup inválida." }
        payload
    }

    fun exportCsv(books: List<Book>): String {
        val sb = StringBuilder()
        sb.appendLine("Title,Authors,Genre,ISBN13,Status,Owned,Rating,Pages,StartDate,FinishDate")
        books.forEach { b ->
            val cols = listOf(
                b.title,
                b.authors.joinToString("; "),
                b.genre.displayNamePt,
                b.isbn13 ?: b.isbn10.orEmpty(),
                b.readingStatus.name,
                b.owned.toString(),
                b.rating.toString(),
                b.pageCount?.toString().orEmpty(),
                b.startDate.orEmpty(),
                b.finishDate.orEmpty()
            ).joinToString(",") { escapeCsv(it) }
            sb.appendLine(cols)
        }
        return sb.toString()
    }

    fun parseGoodreadsCsv(raw: String): Result<List<Book>> = runCatching {
        val lines = raw.lineSequence().filter { it.isNotBlank() }.toList()
        if (lines.size < 2) return@runCatching emptyList()
        val headers = parseCsvLine(lines.first()).map { it.trim().lowercase() }
        fun idx(name: String): Int = headers.indexOf(name.lowercase())

        val titleIdx = idx("Title")
        require(titleIdx >= 0) { "Arquivo CSV do Goodreads inválido (coluna Title ausente)." }
        val authorIdx = idx("Author")
        val isbn13Idx = idx("ISBN13")
        val isbnIdx = idx("ISBN")
        val publisherIdx = idx("Publisher")
        val yearIdx = idx("Year Published")
        val pagesIdx = idx("Number of Pages")
        val shelfIdx = idx("Exclusive Shelf")
        val ratingIdx = idx("My Rating")
        val dateReadIdx = idx("Date Read")
        val reviewIdx = idx("My Review")

        lines.drop(1).mapNotNull { line ->
            val cols = parseCsvLine(line)
            val title = cols.getOrNull(titleIdx)?.trim().orEmpty()
            if (title.isBlank()) return@mapNotNull null

            val cleanIsbn13 = cols.getOrNull(isbn13Idx)?.replace("=", "")?.replace("\"", "")?.let {
                IsbnValidator.normalize(it).takeIf { c -> c.length == 13 }
            }
            val cleanIsbn10 = cols.getOrNull(isbnIdx)?.replace("=", "")?.replace("\"", "")?.let {
                IsbnValidator.normalize(it).takeIf { c -> c.length == 10 }
            }
            val shelf = cols.getOrNull(shelfIdx)?.trim()?.lowercase().orEmpty()
            val status = when (shelf) {
                "read" -> ReadingStatus.READ
                "currently-reading" -> ReadingStatus.READING
                else -> ReadingStatus.WANT_TO_READ
            }
            val finishDate = cols.getOrNull(dateReadIdx)?.trim()?.replace("/", "-")?.ifBlank { null }

            Book(
                title = title,
                authors = listOfNotNull(cols.getOrNull(authorIdx)?.trim()?.ifBlank { null }),
                isbn10 = cleanIsbn10,
                isbn13 = cleanIsbn13,
                publisher = cols.getOrNull(publisherIdx)?.trim()?.ifBlank { null },
                publishedYear = cols.getOrNull(yearIdx)?.trim()?.toIntOrNull(),
                pageCount = cols.getOrNull(pagesIdx)?.trim()?.toIntOrNull(),
                owned = true,
                readingStatus = status,
                rating = cols.getOrNull(ratingIdx)?.trim()?.toIntOrNull()?.coerceIn(0, 5) ?: 0,
                finishDate = finishDate,
                notes = cols.getOrNull(reviewIdx)?.trim()?.ifBlank { null }
            )
        }
    }

    private fun escapeCsv(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString())
        return result
    }
}
