package io.github.alissonjr98.mylibrary.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class OpenLibrarySearchResponseDto(
    val numFound: Int = 0,
    val docs: List<OpenLibraryDocDto> = emptyList()
)

@Serializable
data class OpenLibraryDocDto(
    val key: String = "",
    val title: String = "",
    @SerialName("author_name") val authorName: List<String> = emptyList(),
    @SerialName("first_publish_year") val firstPublishYear: Int? = null,
    val publisher: List<String> = emptyList(),
    val isbn: List<String> = emptyList(),
    @SerialName("number_of_pages_median") val pageCount: Int? = null,
    val subject: List<String> = emptyList(),
    val language: List<String> = emptyList(),
    @SerialName("cover_i") val coverId: Long? = null
)

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun search(
        @Query("q") query: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): OpenLibrarySearchResponseDto
}
