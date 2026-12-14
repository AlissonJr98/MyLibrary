package io.github.alissonjr98.mylibrary.ui.navigation

import android.net.Uri

object Routes {
    const val SHELF = "shelf"
    const val WISHLIST = "wishlist"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val BOOK_FORM = "book_form?bookId={bookId}&wishlist={wishlist}"
    const val ONLINE_SEARCH = "online_search?wishlist={wishlist}&query={query}"
    const val BOOK_DETAIL = "book_detail/{bookId}"
    const val BOOK_PRICES = "book_prices/{bookId}"

    fun bookForm(bookId: Long? = null, wishlist: Boolean = false): String =
        "book_form?bookId=${bookId ?: -1L}&wishlist=$wishlist"

    fun onlineSearch(wishlist: Boolean = false, query: String = ""): String =
        "online_search?wishlist=$wishlist&query=${Uri.encode(query)}"

    fun bookDetail(bookId: Long): String = "book_detail/$bookId"

    fun bookPrices(bookId: Long): String = "book_prices/$bookId"
}
