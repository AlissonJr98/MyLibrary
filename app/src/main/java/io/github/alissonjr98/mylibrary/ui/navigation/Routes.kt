package io.github.alissonjr98.mylibrary.ui.navigation

object Routes {
    const val SHELF = "shelf"
    const val WISHLIST = "wishlist"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val BOOK_FORM = "book_form?bookId={bookId}&wishlist={wishlist}"
    const val BOOK_DETAIL = "book_detail/{bookId}"

    fun bookForm(bookId: Long? = null, wishlist: Boolean = false): String =
        "book_form?bookId=${bookId ?: -1L}&wishlist=$wishlist"

    fun bookDetail(bookId: Long): String = "book_detail/$bookId"
}
