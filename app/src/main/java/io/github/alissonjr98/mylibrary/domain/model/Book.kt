package io.github.alissonjr98.mylibrary.domain.model

data class Book(
    val id: Long = 0L,
    val title: String,
    val subtitle: String? = null,
    val authors: List<String> = emptyList(),
    val genre: BookGenre = BookGenre.OTHER,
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
    val readingStatus: ReadingStatus = ReadingStatus.WANT_TO_READ,
    val targetPriceCents: Long? = null,
    val startDate: String? = null,   // ISO YYYY-MM-DD
    val finishDate: String? = null,  // ISO YYYY-MM-DD
    val rating: Int = 0,             // 0..5
    val notes: String? = null,
    val currentPage: Int? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val primaryAuthor: String
        get() = authors.firstOrNull()?.trim().orEmpty()

    val isWishlist: Boolean
        get() = !owned
}
