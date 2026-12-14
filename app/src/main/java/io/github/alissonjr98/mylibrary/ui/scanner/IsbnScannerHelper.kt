package io.github.alissonjr98.mylibrary.ui.scanner

import android.content.Context
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import io.github.alissonjr98.mylibrary.domain.model.IsbnValidator

object IsbnScannerHelper {

    /**
     * Abre o Google Code Scanner (não exige permissão CAMERA no Manifest).
     * Retorna o ISBN validado em [onScanned] ou uma mensagem amigável em [onError].
     */
    fun scanIsbn(
        context: Context,
        onScanned: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8)
            .enableAutoZoom()
            .build()

        val scanner = GmsBarcodeScanning.getClient(context, options)
        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val raw = barcode.rawValue.orEmpty()
                val normalized = IsbnValidator.normalize(raw)
                if (IsbnValidator.isValid(normalized)) {
                    onScanned(normalized)
                } else {
                    onError("Código lido ($raw) não é um ISBN válido.")
                }
            }
            .addOnCanceledListener {
                // Usuário cancelou voluntariamente; não exibe erro.
            }
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Não foi possível iniciar o scanner.")
            }
    }
}
