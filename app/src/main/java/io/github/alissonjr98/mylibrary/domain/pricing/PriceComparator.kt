package io.github.alissonjr98.mylibrary.domain.pricing

import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.PriceRecord
import io.github.alissonjr98.mylibrary.domain.model.StoreType
import java.net.URLEncoder

data class PriceComparisonSummary(
    val cheapest: PriceRecord,
    val savingsVsHighestCents: Long,
    val savingsPercent: Float
)

object PriceComparator {

    fun summarize(records: List<PriceRecord>): PriceComparisonSummary? {
        if (records.isEmpty()) return null
        val sorted = records.sortedBy { it.totalCents }
        val cheapest = sorted.first()
        val highest = sorted.last()
        val diff = (highest.totalCents - cheapest.totalCents).coerceAtLeast(0L)
        val percent = if (highest.totalCents > 0L) {
            (diff.toFloat() / highest.totalCents.toFloat()) * 100f
        } else {
            0f
        }
        return PriceComparisonSummary(
            cheapest = cheapest,
            savingsVsHighestCents = diff,
            savingsPercent = percent
        )
    }

    fun buildStoreSearchUrl(store: StoreType, book: Book): String {
        val rawQuery = book.isbn13?.takeIf { it.isNotBlank() }
            ?: book.isbn10?.takeIf { it.isNotBlank() }
            ?: listOf(book.title, book.primaryAuthor).filter { it.isNotBlank() }.joinToString(" ")
        val encoded = URLEncoder.encode(rawQuery, "UTF-8")
        return when (store) {
            StoreType.AMAZON -> "https://www.amazon.com.br/s?k=$encoded"
            StoreType.SHOPEE -> "https://shopee.com.br/search?keyword=$encoded"
            StoreType.MERCADO_LIVRE -> "https://lista.mercadolivre.com.br/$encoded"
            StoreType.PLAY_BOOKS -> "https://play.google.com/store/search?q=$encoded&c=books"
            StoreType.OTHER -> "https://www.google.com/search?q=$encoded"
        }
    }

    fun formatBrl(cents: Long): String {
        val reais = cents / 100.0
        return "R$ %.2f".format(reais).replace(".", ",")
    }
}
