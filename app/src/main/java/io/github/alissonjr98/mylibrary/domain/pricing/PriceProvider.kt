package io.github.alissonjr98.mylibrary.domain.pricing

import io.github.alissonjr98.mylibrary.domain.model.PriceRecord
import io.github.alissonjr98.mylibrary.domain.model.StoreType
import javax.inject.Inject
import javax.inject.Singleton

data class PriceOffer(
    val store: StoreType,
    val priceCents: Long,
    val shippingCents: Long = 0L,
    val url: String? = null,
    val isEbook: Boolean = false
)

/**
 * Camada 3 (arquitetura extensível):
 * Contrato para provedores oficiais de preço por ISBN/título.
 * Para plugar uma API oficial no futuro (ex.: Amazon PA-API, Mercado Livre API,
 * Shopee Affiliate API), basta criar uma nova implementação desta interface
 * e registrá-la no Hilt sem alterar telas nem banco Room.
 */
interface PriceProvider {
    val providerName: String
    suspend fun fetchOffers(isbn: String?, title: String, author: String?): List<PriceOffer>
}

@Singleton
class ManualPriceProvider @Inject constructor() : PriceProvider {
    override val providerName: String = "Manual"
    override suspend fun fetchOffers(isbn: String?, title: String, author: String?): List<PriceOffer> =
        emptyList()
}
