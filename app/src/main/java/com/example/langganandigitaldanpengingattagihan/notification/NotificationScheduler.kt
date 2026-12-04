package com.example.langganandigitaldanpengingattagihan.notification

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.langganandigitaldanpengingattagihan.data.model.Subscription
import com.example.langganandigitaldanpengingattagihan.util.CurrencyUtil
import com.example.langganandigitaldanpengingattagihan.util.DateUtil
import java.util.Calendar
import java.util.concurrent.TimeUnit

object NotificationScheduler {

    fun scheduleReminderForSubscription(
        context: Context,
        subscription: Subscription
    ) {
        scheduleSubscriptionNotifications(context, subscription)
    }

    fun scheduleSubscriptionNotifications(
        context: Context,
        subscription: Subscription,
        triggerUrgentIfDueSoon: Boolean = true
    ) {
        if (!subscription.isActive) {
            cancelSubscriptionNotifications(context, subscription.id)
            return
        }

        val formattedCost = CurrencyUtil.formatRupiah(subscription.cost)
        val remainingDays = DateUtil.getRemainingDays(subscription.nextBillingDate)
        val subIdentifier = if (subscription.id.isNotEmpty() && subscription.id != "temp_id") {
            subscription.id
        } else {
            subscription.serviceName.lowercase().trim().replace(" ", "_")
        }

        // 1. Trigger Cerdas Tagihan Mendesak (Untuk Demo & Alert Riil):
        // Jika tagihan jatuh tempo hari ini (0 hari) atau besok (1 hari),
        // jadwalkan alert otomatis dalam 5 detik agar pengguna langsung terperingatkan dengan suara & getar.
        if (triggerUrgentIfDueSoon && remainingDays in 0..1) {
            val urgentTitle = if (remainingDays == 0) {
                "⚠️ Tagihan Hari Ini: ${subscription.serviceName}"
            } else {
                "🔔 Tagihan Besok: ${subscription.serviceName}"
            }
            val urgentMessage = if (remainingDays == 0) {
                "${subscription.serviceName} ditagih $formattedCost hari ini! Pastikan saldo pembayaran Anda mencukupi."
            } else {
                "${subscription.serviceName} akan ditagih $formattedCost besok. Batalkan sekarang jika tidak ingin diperpanjang."
            }

            val inputData = Data.Builder()
                .putString(NotificationWorker.KEY_TITLE, urgentTitle)
                .putString(NotificationWorker.KEY_MESSAGE, urgentMessage)
                .putInt(NotificationWorker.KEY_NOTIFICATION_ID, (subIdentifier.hashCode() * 10) + remainingDays)
                .build()

            val urgentWorkRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
                .setInitialDelay(5, TimeUnit.SECONDS)
                .setInputData(inputData)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "subtrack_urgent_${subIdentifier}",
                ExistingWorkPolicy.REPLACE,
                urgentWorkRequest
            )
        }

        // 2. Jadwal Pengingat Standar H-2 (2 Hari Sebelum Jam 09:00 Pagi)
        scheduleReminderWork(
            context = context,
            subscriptionId = subIdentifier,
            daysBefore = 2,
            targetBillingMillis = subscription.nextBillingDate,
            title = "Pengingat Tagihan: ${subscription.serviceName}",
            message = "${subscription.serviceName} akan ditagih $formattedCost dalam 2 hari lagi. Batalkan sekarang jika tidak ingin lanjut."
        )

        // 3. Jadwal Pengingat Standar H-1 (1 Hari Sebelum Jam 09:00 Pagi)
        scheduleReminderWork(
            context = context,
            subscriptionId = subIdentifier,
            daysBefore = 1,
            targetBillingMillis = subscription.nextBillingDate,
            title = "Tagihan Besok: ${subscription.serviceName}",
            message = "${subscription.serviceName} akan ditagih $formattedCost besok. Batalkan sekarang jika tidak ingin lanjut."
        )
    }

    private fun scheduleReminderWork(
        context: Context,
        subscriptionId: String,
        daysBefore: Int,
        targetBillingMillis: Long,
        title: String,
        message: String
    ) {
        val reminderCal = Calendar.getInstance().apply {
            timeInMillis = targetBillingMillis
            add(Calendar.DAY_OF_YEAR, -daysBefore)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }

        val delayMillis = reminderCal.timeInMillis - System.currentTimeMillis()
        if (delayMillis <= 0) return // Abaikan jika waktu di masa lalu

        val inputData = Data.Builder()
            .putString(NotificationWorker.KEY_TITLE, title)
            .putString(NotificationWorker.KEY_MESSAGE, message)
            .putInt(NotificationWorker.KEY_NOTIFICATION_ID, (subscriptionId.hashCode() * 10) + daysBefore)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .build()

        val uniqueWorkName = "subtrack_reminder_${subscriptionId}_${daysBefore}day"
        WorkManager.getInstance(context).enqueueUniqueWork(
            uniqueWorkName,
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun cancelSubscriptionNotifications(context: Context, subscriptionId: String) {
        if (subscriptionId.isEmpty()) return
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork("subtrack_reminder_${subscriptionId}_1day")
        workManager.cancelUniqueWork("subtrack_reminder_${subscriptionId}_2day")
        workManager.cancelUniqueWork("subtrack_urgent_${subscriptionId}")
    }

    fun sendInstantTestNotification(context: Context) {
        val inputData = Data.Builder()
            .putString(NotificationWorker.KEY_TITLE, "🔔 Pengingat Tagihan: Netflix (Tes Suara)")
            .putString(NotificationWorker.KEY_MESSAGE, "Notifikasi pengingat bersuara aktif! Tagihan Netflix Rp 186.000 jatuh tempo besok.")
            .putInt(NotificationWorker.KEY_NOTIFICATION_ID, 99999)
            .build()

        val testWorkRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInputData(inputData)
            .build()

        WorkManager.getInstance(context).enqueue(testWorkRequest)
    }
}
