package io.github.alissonjr98.mylibrary.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus

@Entity(
    tableName = "books",
    indices = [
        Index(value = ["isbn13"]),
        Index(value = ["isbn10"]),
        Index(value = ["owned"]),
        Index(value = ["reading_status"]),
        Index(value = ["finish_date"])
    ]
)
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subtitle: String? = null,
    @ColumnInfo(name = "authors_json") val authors: List<String> = emptyList(),
    @ColumnInfo(name = "primary_author") val primaryAuthor: String = "",
    val genre: BookGenre = BookGenre.OTHER,
    val isbn10: String? = null,
    val isbn13: String? = null,
    val publisher: String? = null,
    @ColumnInfo(name = "published_year") val publishedYear: Int? = null,
    @ColumnInfo(name = "page_count") val pageCount: Int? = null,
    val language: String? = null,
    val synopsis: String? = null,
    @ColumnInfo(name = "cover_url") val coverUrl: String? = null,
    @ColumnInfo(name = "external_api_id") val externalApiId: String? = null,
    val owned: Boolean = true,
    @ColumnInfo(name = "reading_status") val readingStatus: ReadingStatus = ReadingStatus.WANT_TO_READ,
    @ColumnInfo(name = "target_price_cents") val targetPriceCents: Long? = null,
    @ColumnInfo(name = "start_date") val startDate: String? = null,
    @ColumnInfo(name = "finish_date") val finishDate: String? = null,
    val rating: Int = 0,
    val notes: String? = null,
    @ColumnInfo(name = "current_page") val currentPage: Int? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)
