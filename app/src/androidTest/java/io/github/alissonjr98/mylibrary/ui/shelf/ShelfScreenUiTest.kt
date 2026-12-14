package io.github.alissonjr98.mylibrary.ui.shelf

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.ui.theme.MyLibraryTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ShelfScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsEmptyStateWhenNoBooks() {
        composeRule.setContent {
            MyLibraryTheme {
                ShelfScreen(
                    state = ShelfUiState(books = emptyList()),
                    isWishlist = false,
                    onTabSelected = {},
                    onSearchChanged = {},
                    onGenreSelected = {},
                    onSortSelected = {},
                    onBookClick = {},
                    onAdvanceStatus = {},
                    onDeleteBook = {},
                    onUndoDelete = {},
                    onAddBookClick = {}
                )
            }
        }
        composeRule.onNodeWithText("Nenhum livro encontrado").assertIsDisplayed()
    }

    @Test
    fun displaysBooksAndHandlesClick() {
        var clickedId = -1L
        val sample = Book(id = 42L, title = "O Hobbit", authors = listOf("J.R.R. Tolkien"), genre = BookGenre.FANTASY)
        composeRule.setContent {
            MyLibraryTheme {
                ShelfScreen(
                    state = ShelfUiState(books = listOf(sample)),
                    isWishlist = false,
                    onTabSelected = {},
                    onSearchChanged = {},
                    onGenreSelected = {},
                    onSortSelected = {},
                    onBookClick = { clickedId = it },
                    onAdvanceStatus = {},
                    onDeleteBook = {},
                    onUndoDelete = {},
                    onAddBookClick = {}
                )
            }
        }
        composeRule.onNodeWithText("O Hobbit").assertIsDisplayed().performClick()
        assertEquals(42L, clickedId)
    }
}
