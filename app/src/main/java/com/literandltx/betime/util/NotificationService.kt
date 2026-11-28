package com.literandltx.betime.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.literandltx.betime.R

private const val TAG = "AndroidNotifier"
private const val CHANNEL_ID = "timer_channel_high_v2"
const val NOTIFICATION_TIMER_RUNNING = 1
const val NOTIFICATION_TIMER_FINISHED = 2

interface Notifier {
    fun notify(
        title: String,
        content: String,
        notificationId: Int = NOTIFICATION_TIMER_FINISHED
    )

    fun notifyTimerFinished(title: String, content: String)

    fun cancel(notificationId: Int)
}

class AndroidNotifier(
    private val context: Context
) : Notifier {

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val vibrationPattern = longArrayOf(0L, 300L, 200L, 300L)
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Timer Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when a timer finishes"
                enableVibration(true)
                this.vibrationPattern = vibrationPattern
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun notify(title: String, content: String, notificationId: Int) {
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

        Log.d(TAG, "notify() called: id=$notificationId, hasPermission=$hasPermission")

        if (!hasPermission) {
            Log.w(TAG, "POST_NOTIFICATIONS permission not granted; skipping notification")
            return
        }

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val vibrationPattern = longArrayOf(0L, 300L, 200L, 300L)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(soundUri)
            .setVibrate(vibrationPattern)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
        Log.d(TAG, "Notification dispatched: id=$notificationId, title=\"$title\"")
    }

    override fun notifyTimerFinished(title: String, content: String) {
        notify(
            title = title,
            content = content,
            notificationId = NOTIFICATION_TIMER_FINISHED
        )
    }

    override fun cancel(notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }
}
