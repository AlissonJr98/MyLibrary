package io.github.alissonjr98.mylibrary.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import io.github.alissonjr98.mylibrary.domain.model.PriceSource
import io.github.alissonjr98.mylibrary.domain.model.StoreType

@Entity(
    tableName = "price_records",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["book_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["book_id"])]
)
data class PriceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @ColumnInfo(name = "book_id") val bookId: Long,
    val store: StoreType,
    @ColumnInfo(name = "price_cents") val priceCents: Long,
    @ColumnInfo(name = "shipping_cents") val shippingCents: Long = 0L,
    val url: String? = null,
    @ColumnInfo(name = "recorded_at") val recordedAt: Long = System.currentTimeMillis(),
    val source: PriceSource = PriceSource.MANUAL,
    @ColumnInfo(name = "is_ebook") val isEbook: Boolean = false
)

@Entity(tableName = "reading_goals")
data class ReadingGoalEntity(
    @PrimaryKey val year: Int,
    @ColumnInfo(name = "target_books") val targetBooks: Int
)
