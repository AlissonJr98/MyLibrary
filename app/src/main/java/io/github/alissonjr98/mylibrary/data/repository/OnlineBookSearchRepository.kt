package io.github.alissonjr98.mylibrary.data.repository

import io.github.alissonjr98.mylibrary.BuildConfig
import io.github.alissonjr98.mylibrary.data.remote.GoogleBookItemDto
import io.github.alissonjr98.mylibrary.data.remote.GoogleBooksApi
import io.github.alissonjr98.mylibrary.data.remote.OpenLibraryApi
import io.github.alissonjr98.mylibrary.data.remote.OpenLibraryDocDto
import io.github.alissonjr98.mylibrary.domain.model.Book
import io.github.alissonjr98.mylibrary.domain.model.GenreMapper
import io.github.alissonjr98.mylibrary.domain.model.IsbnValidator
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

data class OnlineBookResult(
    val book: Book,
    val sourceLabel: String,
    val ebookPriceCents: Long? = null,
    val ebookBuyUrl: String? = null
)

sealed interface SearchOutcome {
    data class Success(val items: List<OnlineBookResult>, val hasMore: Boolean) : SearchOutcome
    data class Error(val message: String) : SearchOutcome
}

@Singleton
class OnlineBookSearchRepository @Inject constructor(
    private val googleBooksApi: GoogleBooksApi,
    private val openLibraryApi: OpenLibraryApi
) {
    private val cache = object : LinkedHashMap<String, List<OnlineBookResult>>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<OnlineBookResult>>?): Boolean =
            size > 30
    }

    suspend fun search(
        rawQuery: String,
        portugueseOnly: Boolean,
        page: Int = 0
    ): SearchOutcome {
        val query = rawQuery.trim()
        if (query.isBlank()) return SearchOutcome.Success(emptyList(), false)

        val formattedQuery = if (IsbnValidator.isValid(query)) {
            "isbn:${IsbnValidator.normalize(query)}"
        } else {
            query
        }

        val cacheKey = "$formattedQuery|$portugueseOnly|$page"
        cache[cacheKey]?.let { cached ->
            return SearchOutcome.Success(cached, cached.size >= PAGE_SIZE)
        }

        val apiKey = BuildConfig.GOOGLE_BOOKS_API_KEY.ifBlank { null }
        val lang = if (portugueseOnly) "pt" else null

        try {
            val response = googleBooksApi.searchVolumes(
                query = formattedQuery,
                startIndex = page * PAGE_SIZE,
                maxResults = PAGE_SIZE,
                langRestrict = lang,
                apiKey = apiKey
            )
            val mapped = response.items
                .filter { it.volumeInfo.title.isNotBlank() }
                .map { it.toOnlineResult() }

            if (mapped.isNotEmpty()) {
                cache[cacheKey] = mapped
                return SearchOutcome.Success(mapped, response.totalItems > (page + 1) * PAGE_SIZE)
            }
        } catch (e: HttpException) {
            if (e.code() == 429) {
                return fallbackOpenLibrary(query, page, cacheKey, rateLimited = true)
            }
        } catch (_: IOException) {
            return SearchOutcome.Error("Sem conexão com a internet.")
        } catch (_: Exception) {
            // Tenta Open Library como apoio
        }

        return fallbackOpenLibrary(query, page, cacheKey, rateLimited = false)
    }

    private suspend fun fallbackOpenLibrary(
        query: String,
        page: Int,
        cacheKey: String,
        rateLimited: Boolean
    ): SearchOutcome {
        return try {
            val ol = openLibraryApi.search(query = query, page = page + 1, limit = PAGE_SIZE)
            val mapped = ol.docs
                .filter { it.title.isNotBlank() }
                .map { it.toOnlineResult() }
            cache[cacheKey] = mapped
            SearchOutcome.Success(mapped, ol.numFound > (page + 1) * PAGE_SIZE)
        } catch (_: IOException) {
            SearchOutcome.Error("Sem conexão com a internet.")
        } catch (_: Exception) {
            val msg = if (rateLimited) {
                "Limite da Google Books atingido e Open Library indisponível."
            } else {
                "Não foi possível buscar livros agora. Tente novamente."
            }
            SearchOutcome.Error(msg)
        }
    }

    private fun GoogleBookItemDto.toOnlineResult(): OnlineBookResult {
        val info = volumeInfo
        val isbn13 = info.industryIdentifiers.firstOrNull { it.type == "ISBN_13" }?.identifier
        val isbn10 = info.industryIdentifiers.firstOrNull { it.type == "ISBN_10" }?.identifier
        val cover = (info.imageLinks?.thumbnail ?: info.imageLinks?.smallThumbnail)
            ?.replace("http://", "https://")
        val year = info.publishedDate?.take(4)?.toIntOrNull()
        val ebookAmount = saleInfo?.retailPrice?.amount ?: saleInfo?.listPrice?.amount
        val ebookCents = if (saleInfo?.isEbook == true && ebookAmount != null) {
            (ebookAmount * 100).toLong()
        } else {
            null
        }

        return OnlineBookResult(
            book = Book(
                title = info.title,
                subtitle = info.subtitle,
                authors = info.authors,
                genre = GenreMapper.map(info.categories),
                isbn10 = isbn10,
                isbn13 = isbn13,
                publisher = info.publisher,
                publishedYear = year,
                pageCount = info.pageCount,
                language = info.language,
                synopsis = info.description,
                coverUrl = cover,
                externalApiId = "google:$id"
            ),
            sourceLabel = "Google Books",
            ebookPriceCents = ebookCents,
            ebookBuyUrl = saleInfo?.buyLink
        )
    }

    private fun OpenLibraryDocDto.toOnlineResult(): OnlineBookResult {
        val isbn13 = isbn.firstOrNull { it.length == 13 }
        val isbn10 = isbn.firstOrNull { it.length == 10 }
        val cover = coverId?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" }

        return OnlineBookResult(
            book = Book(
                title = title,
                authors = authorName,
                genre = GenreMapper.map(subject),
                isbn10 = isbn10,
                isbn13 = isbn13,
                publisher = publisher.firstOrNull(),
                publishedYear = firstPublishYear,
                pageCount = pageCount,
                language = language.firstOrNull(),
                coverUrl = cover,
                externalApiId = "openlibrary:$key"
            ),
            sourceLabel = "Open Library"
        )
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
}
