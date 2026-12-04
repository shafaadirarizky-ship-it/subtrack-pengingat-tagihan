package com.example.langganandigitaldanpengingattagihan.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.langganandigitaldanpengingattagihan.MainActivity
import com.example.langganandigitaldanpengingattagihan.R

class NotificationWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "Pengingat Tagihan SubTrack"
        val message = inputData.getString(KEY_MESSAGE) ?: "Tagihan langganan Anda akan segera jatuh tempo."
        val notificationId = inputData.getInt(KEY_NOTIFICATION_ID, System.currentTimeMillis().toInt())

        showNotification(title, message, notificationId)
        return Result.success()
    }

    private fun showNotification(title: String, message: String, notificationId: Int) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Suara Notifikasi Kustom (Chime Melodis SubTrack)
        val customSoundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.notif_chime}")

        // Pola Getar: jeda 0ms, getar 250ms, jeda 150ms, getar 250ms
        val vibrationPattern = longArrayOf(0, 250, 150, 250)

        // Konfigurasi AudioAttributes untuk suara notifikasi event / alarm pengingat
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Saluran Notifikasi Pengingat Tagihan SubTrack dengan Suara Kustom & Getar"
                enableLights(true)
                enableVibration(true)
                setSound(customSoundUri, audioAttributes)
                this.vibrationPattern = vibrationPattern
            }
            notificationManager.createNotificationChannel(channel)
        }

        // PendingIntent ketika notifikasi ditekan -> Buka Beranda Aplikasi
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bell)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_LIGHTS)
            .setSound(customSoundUri)
            .setVibrate(vibrationPattern)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        notificationManager.notify(notificationId, builder.build())
    }

    companion object {
        // Channel v4 untuk mengaktifkan suara kustom chime modern terbaru tanpa tertahan cache sistem Android
        const val CHANNEL_ID = "subtrack_bills_reminder_channel_v4"
        const val CHANNEL_NAME = "Pengingat Tagihan SubTrack"
        const val KEY_TITLE = "key_title"
        const val KEY_MESSAGE = "key_message"
        const val KEY_NOTIFICATION_ID = "key_notification_id"
    }
}