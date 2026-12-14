package io.github.alissonjr98.mylibrary.data.local.mapper

import io.github.alissonjr98.mylibrary.data.local.entity.BookEntity
import io.github.alissonjr98.mylibrary.data.local.entity.PriceRecordEntity
import io.github.alissonjr98.mylibrary.data.local.entity.ReadingGoalEntity
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.PriceRecord
import io.github.alissonjr98.mylibrary.domain.model.ReadingGoal

fun BookEntity.toDomain(): Book = Book(
    id = id,
    title = title,
    subtitle = subtitle,
    authors = authors,
    genre = genre,
    isbn10 = isbn10,
    isbn13 = isbn13,
    publisher = publisher,
    publishedYear = publishedYear,
    pageCount = pageCount,
    language = language,
    synopsis = synopsis,
    coverUrl = coverUrl,
    externalApiId = externalApiId,
    owned = owned,
    readingStatus = readingStatus,
    targetPriceCents = targetPriceCents,
    startDate = startDate,
    finishDate = finishDate,
    rating = rating,
    notes = notes,
    currentPage = currentPage,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Book.toEntity(): BookEntity = BookEntity(
    id = id,
    title = title.trim().take(300),
    subtitle = subtitle?.trim()?.take(300)?.ifBlank { null },
    authors = authors.map { it.trim() }.filter { it.isNotBlank() },
    primaryAuthor = primaryAuthor,
    genre = genre,
    isbn10 = isbn10?.trim()?.ifBlank { null },
    isbn13 = isbn13?.trim()?.ifBlank { null },
    publisher = publisher?.trim()?.take(200)?.ifBlank { null },
    publishedYear = publishedYear,
    pageCount = pageCount?.coerceAtLeast(0),
    language = language?.trim()?.take(16)?.ifBlank { null },
    synopsis = synopsis?.trim()?.take(5000)?.ifBlank { null },
    coverUrl = coverUrl?.trim()?.ifBlank { null },
    externalApiId = externalApiId?.trim()?.ifBlank { null },
    owned = owned,
    readingStatus = readingStatus,
    targetPriceCents = targetPriceCents?.coerceAtLeast(0L),
    startDate = startDate?.trim()?.ifBlank { null },
    finishDate = finishDate?.trim()?.ifBlank { null },
    rating = rating.coerceIn(0, 5),
    notes = notes?.trim()?.take(10000)?.ifBlank { null },
    currentPage = currentPage?.coerceAtLeast(0),
    createdAt = createdAt,
    updatedAt = System.currentTimeMillis()
)

fun PriceRecordEntity.toDomain(): PriceRecord = PriceRecord(
    id = id,
    bookId = bookId,
    store = store,
    priceCents = priceCents,
    shippingCents = shippingCents,
    url = url,
    recordedAt = recordedAt,
    source = source,
    isEbook = isEbook
)

fun PriceRecord.toEntity(): PriceRecordEntity = PriceRecordEntity(
    id = id,
    bookId = bookId,
    store = store,
    priceCents = priceCents.coerceAtLeast(0L),
    shippingCents = shippingCents.coerceAtLeast(0L),
    url = url?.trim()?.ifBlank { null },
    recordedAt = recordedAt,
    source = source,
    isEbook = isEbook
)

fun ReadingGoalEntity.toDomain(): ReadingGoal = ReadingGoal(
    year = year,
    targetBooks = targetBooks
)

fun ReadingGoal.toEntity(): ReadingGoalEntity = ReadingGoalEntity(
    year = year,
    targetBooks = targetBooks.coerceAtLeast(1)
)
