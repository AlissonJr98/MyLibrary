package io.github.alissonjr98.mylibrary.domain.pricing

import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.PriceRecord
import io.github.alissonjr98.mylibrary.domain.model.StoreType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PriceComparatorTest {

    @Test
    fun `finds cheapest including shipping and computes savings`() {
        val records = listOf(
            PriceRecord(id = 1, bookId = 1, store = StoreType.AMAZON, priceCents = 4000, shippingCents = 1500), // 5500
            PriceRecord(id = 2, bookId = 1, store = StoreType.SHOPEE, priceCents = 4500, shippingCents = 0),    // 4500 (cheapest)
            PriceRecord(id = 3, bookId = 1, store = StoreType.MERCADO_LIVRE, priceCents = 6000, shippingCents = 0) // 6000
        )
        val summary = PriceComparator.summarize(records)!!
        assertEquals(StoreType.SHOPEE, summary.cheapest.store)
        assertEquals(1500L, summary.savingsVsHighestCents)
        assertEquals(25f, summary.savingsPercent, 0.01f)
    }

    @Test
    fun `builds store search URLs prioritizing ISBN`() {
        val book = Book(title = "Clean Code", isbn13 = "9780132350884")
        assertTrue(PriceComparator.buildStoreSearchUrl(StoreType.AMAZON, book).contains("9780132350884"))
        assertTrue(PriceComparator.buildStoreSearchUrl(StoreType.SHOPEE, book).contains("9780132350884"))
        assertTrue(PriceComparator.buildStoreSearchUrl(StoreType.MERCADO_LIVRE, book).contains("9780132350884"))
    }
}
