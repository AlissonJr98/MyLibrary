package io.github.alissonjr98.mylibrary.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class GenreMapperTest {

    @Test
    fun `maps messy English and Portuguese API categories to fixed genres`() {
        assertEquals(BookGenre.SCI_FI, GenreMapper.map(listOf("Fiction / Science Fiction / General")))
        assertEquals(BookGenre.YOUNG_ADULT, GenreMapper.map(listOf("Juvenile Fiction")))
        assertEquals(BookGenre.SELF_HELP, GenreMapper.map(listOf("Self-Help / Personal Growth")))
        assertEquals(BookGenre.COMICS, GenreMapper.map(listOf("Comics & Graphic Novels")))
        assertEquals(BookGenre.TECHNOLOGY, GenreMapper.map(listOf("Computers / Programming")))
        assertEquals(BookGenre.OTHER, GenreMapper.map(emptyList()))
        assertEquals(BookGenre.OTHER, GenreMapper.map(listOf("Unknown Category XYZ")))
    }
}
