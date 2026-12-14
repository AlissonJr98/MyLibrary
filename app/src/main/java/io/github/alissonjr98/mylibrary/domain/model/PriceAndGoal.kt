package io.github.alissonjr98.mylibrary.domain.model

data class PriceRecord(
    val id: Long = 0L,
    val bookId: Long,
    val store: StoreType,
    val priceCents: Long,
    val shippingCents: Long = 0L,
    val url: String? = null,
    val recordedAt: Long = System.currentTimeMillis(),
    val source: PriceSource = PriceSource.MANUAL,
    val isEbook: Boolean = false
) {
    val totalCents: Long
        get() = priceCents + shippingCents
}

data class ReadingGoal(
    val year: Int,
    val targetBooks: Int
)
