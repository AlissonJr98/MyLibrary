package io.github.alissonjr98.mylibrary.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class GoogleBooksResponseDto(
    val totalItems: Int = 0,
    val items: List<GoogleBookItemDto> = emptyList()
)

@Serializable
data class GoogleBookItemDto(
    val id: String = "",
    val volumeInfo: GoogleVolumeInfoDto = GoogleVolumeInfoDto(),
    val saleInfo: GoogleSaleInfoDto? = null
)

@Serializable
data class GoogleVolumeInfoDto(
    val title: String = "",
    val subtitle: String? = null,
    val authors: List<String> = emptyList(),
    val publisher: String? = null,
    val publishedDate: String? = null,
    val description: String? = null,
    val pageCount: Int? = null,
    val categories: List<String> = emptyList(),
    val language: String? = null,
    val imageLinks: GoogleImageLinksDto? = null,
    val industryIdentifiers: List<GoogleIndustryIdDto> = emptyList()
)

@Serializable
data class GoogleImageLinksDto(
    val smallThumbnail: String? = null,
    val thumbnail: String? = null
)

@Serializable
data class GoogleIndustryIdDto(
    val type: String = "",
    val identifier: String = ""
)

@Serializable
data class GoogleSaleInfoDto(
    val saleability: String? = null,
    val isEbook: Boolean? = null,
    val listPrice: GooglePriceDto? = null,
    val retailPrice: GooglePriceDto? = null,
    val buyLink: String? = null
)

@Serializable
data class GooglePriceDto(
    val amount: Double? = null,
    val currencyCode: String? = null
)

interface GoogleBooksApi {
    @GET("volumes")
    suspend fun searchVolumes(
        @Query("q") query: String,
        @Query("startIndex") startIndex: Int = 0,
        @Query("maxResults") maxResults: Int = 20,
        @Query("langRestrict") langRestrict: String? = null,
        @Query("key") apiKey: String? = null
    ): GoogleBooksResponseDto
}
