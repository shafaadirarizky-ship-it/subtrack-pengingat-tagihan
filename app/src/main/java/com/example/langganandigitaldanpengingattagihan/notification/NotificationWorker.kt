package com.example.langganandigitaldanpengingattagihan.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.langganandigitaldanpengingattagihan.MainActivity
import com.example.langganandigitaldanpengingattagihan.R
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

class NotificationWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "Pengingat Tagihan SubTrack"
        val message = inputData.getString(KEY_MESSAGE) ?: "Tagihan langganan Anda akan segera jatuh tempo."
        val notificationId = inputData.getInt(KEY_NOTIFICATION_ID, System.currentTimeMillis().toInt())

        showNotification(title, message, notificationId)
        playCustomChimeAndAwait()
        return Result.success()
    }

    private fun showNotification(title: String, message: String, notificationId: Int) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val vibrationPattern = longArrayOf(0, 250, 150, 250)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Saluran Notifikasi Pengingat Tagihan SubTrack dengan Suara Kustom & Getar"
                enableLights(true)
                enableVibration(true)
                setSound(null, null)
                this.vibrationPattern = vibrationPattern
            }
            notificationManager.createNotificationChannel(channel)
        }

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
            .setVibrate(vibrationPattern)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        notificationManager.notify(notificationId, builder.build())
    }

    private suspend fun playCustomChimeAndAwait() {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) return

        val playedCustom = withTimeoutOrNull(2500L) {
            suspendCancellableCoroutine<Boolean> { cont ->
                var mediaPlayer: MediaPlayer? = null
                try {
                    val afd = context.resources.openRawResourceFd(R.raw.notif_chime)
                    if (afd == null) {
                        if (cont.isActive) cont.resume(false)
                        return@suspendCancellableCoroutine
                    }

                    mediaPlayer = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                                .build()
                        )
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()

                        setOnCompletionListener { mp ->
                            mp.release()
                            if (cont.isActive) cont.resume(true)
                        }
                        setOnErrorListener { mp, _, _ ->
                            mp.release()
                            if (cont.isActive) cont.resume(false)
                            true
                        }
                        prepare()
                        start()
                    }

                    cont.invokeOnCancellation {
                        try {
                            mediaPlayer?.release()
                        } catch (_: Exception) {
                        }
                    }
                } catch (_: Exception) {
                    try {
                        mediaPlayer?.release()
                    } catch (_: Exception) {
                    }
                    if (cont.isActive) cont.resume(false)
                }
            }
        } ?: false

        // Fallback ke ringtone notifikasi default jika MediaPlayer gagal
        if (!playedCustom) {
            try {
                val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                RingtoneManager.getRingtone(context, defaultUri)?.play()
            } catch (_: Exception) {
            }
        }
    }

    companion object {
        const val CHANNEL_ID = "subtrack_bills_reminder_channel_v6"
        const val CHANNEL_NAME = "Pengingat Tagihan SubTrack"
        const val KEY_TITLE = "key_title"
        const val KEY_MESSAGE = "key_message"
        const val KEY_NOTIFICATION_ID = "key_notification_id"
    }
}
