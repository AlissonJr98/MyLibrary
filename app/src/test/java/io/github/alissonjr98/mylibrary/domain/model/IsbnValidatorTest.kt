package io.github.alissonjr98.mylibrary.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IsbnValidatorTest {

    @Test
    fun `validates ISBN-13 with and without hyphens`() {
        assertTrue(IsbnValidator.isValid("978-85-359-0277-8"))
        assertTrue(IsbnValidator.isValid("9780132350884"))
        assertFalse(IsbnValidator.isValid("9780132350885"))
    }

    @Test
    fun `validates ISBN-10 including X check digit`() {
        assertTrue(IsbnValidator.isValid("0-306-40615-2"))
        assertTrue(IsbnValidator.isValid("080442957X"))
        assertFalse(IsbnValidator.isValid("0306406153"))
    }

    @Test
    fun `price record computes total with shipping`() {
        val record = PriceRecord(
            bookId = 1L,
            store = StoreType.AMAZON,
            priceCents = 4990L,
            shippingCents = 1200L
        )
        assertEquals(6190L, record.totalCents)
    }
}
