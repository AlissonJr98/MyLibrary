package io.github.alissonjr98.mylibrary.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import io.github.alissonjr98.mylibrary.domain.pricing.PriceComparator

class PriceAlertWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val bookTitle = inputData.getString(KEY_BOOK_TITLE) ?: return Result.failure()
        val totalCents = inputData.getLong(KEY_TOTAL_CENTS, -1L)
        val targetCents = inputData.getLong(KEY_TARGET_CENTS, -1L)
        if (totalCents < 0L || targetCents < 0L) return Result.failure()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        ensureChannel()

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Preço-alvo atingido!")
            .setContentText(
                "\"$bookTitle\" por ${PriceComparator.formatBrl(totalCents)} (alvo: ${PriceComparator.formatBrl(targetCents)})"
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext)
            .notify(bookTitle.hashCode(), notification)

        return Result.success()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alertas de preço",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "price_alerts"
        const val KEY_BOOK_TITLE = "book_title"
        const val KEY_TOTAL_CENTS = "total_cents"
        const val KEY_TARGET_CENTS = "target_cents"
    }
}
