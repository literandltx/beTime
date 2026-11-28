package com.literandltx.betime.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.literandltx.betime.R

private const val CHANNEL_ID = "timer_channel_id"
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
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Timer Notifications",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifications for timer completion"
        }
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    override fun notify(title: String, content: String, notificationId: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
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
