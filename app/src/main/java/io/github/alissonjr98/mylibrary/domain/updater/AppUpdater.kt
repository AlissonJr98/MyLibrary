package io.github.alissonjr98.mylibrary.domain.updater

/**
 * Contrato comum de atualização do app.
 * Cada flavor (github / play) fornece sua própria implementação via Hilt,
 * garantindo que o flavor play nunca contenha código de download/instalação de APK.
 */
interface AppUpdater {
    val channelName: String
    val supportsManualCheck: Boolean
}
