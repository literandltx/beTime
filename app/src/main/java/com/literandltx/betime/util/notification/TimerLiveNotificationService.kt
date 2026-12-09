package com.literandltx.betime.util.notification

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.literandltx.betime.R

private const val TAG = "TimerLiveService"

class TimerLiveNotificationService : Service() {

    override fun onCreate() {
        super.onCreate()
        NotificationChannelRegistrar(applicationContext).register()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SHOW_OR_UPDATE -> {
                val timeLeftSeconds = intent.getIntExtra(EXTRA_TIME_LEFT_SECONDS, 0)
                val isRunning = intent.getBooleanExtra(EXTRA_IS_RUNNING, false)
                val labelName = intent.getStringExtra(EXTRA_LABEL_NAME).orEmpty()
                val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
                val labelColor = if (intent.hasExtra(EXTRA_LABEL_COLOR)) {
                    intent.getIntExtra(EXTRA_LABEL_COLOR, 0) or 0xFF000000.toInt()
                } else {
                    null
                }

                val notification = buildLiveNotification(
                    timeLeftSeconds = timeLeftSeconds,
                    isRunning = isRunning,
                    labelName = labelName,
                    title = title,
                    labelColor = labelColor
                )
                startForeground(NOTIFICATION_TIMER_RUNNING, notification)
                Log.d(TAG, "Live notification updated: timeLeft=${timeLeftSeconds}s, isRunning=$isRunning")
            }

            ACTION_TOGGLE -> {
                Log.d(TAG, "Notification action: TOGGLE")
                TimerActionBridge.onToggle?.invoke()
            }

            ACTION_ADD_MINUTE -> {
                Log.d(TAG, "Notification action: ADD_MINUTE")
                TimerActionBridge.onAddMinute?.invoke()
            }

            ACTION_FINISH -> {
                Log.d(TAG, "Notification action: FINISH")
                TimerActionBridge.onFinish?.invoke()
                stopSelfNotification(applicationContext)
            }

            ACTION_STOP -> {
                Log.d(TAG, "Notification action: STOP")
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun buildLiveNotification(
        timeLeftSeconds: Int,
        isRunning: Boolean,
        labelName: String,
        title: String,
        labelColor: Int?
    ): Notification {
        val safeSeconds = timeLeftSeconds.coerceAtLeast(0)

        val toggleTitle = if (isRunning) {
            getString(R.string.pauseAction)
        } else {
            getString(R.string.resumeAction)
        }

        val contentView = RemoteViews(packageName, R.layout.notification_timer_content).apply {
            setTextViewText(R.id.timerLabel, labelName.ifBlank { title })
            setChronometerCountDown(R.id.timerChronometer, true)
            setChronometer(
                R.id.timerChronometer,
                SystemClock.elapsedRealtime() + safeSeconds * 1000L,
                null,
                isRunning
            )
            if (labelColor != null) {
                setViewVisibility(R.id.timerLabelIcon, View.VISIBLE)
                setInt(R.id.timerLabelIcon, "setColorFilter", labelColor)
            } else {
                setViewVisibility(R.id.timerLabelIcon, View.GONE)
            }
        }

        val builder = NotificationCompat.Builder(this, NotificationChannelType.TIMER_RUNNING.id)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(contentView)
            .setShowWhen(false)
            .setUsesChronometer(false)
            .setContentIntent(createOpenAppPendingIntent())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .addAction(
                0,
                toggleTitle,
                createActionPendingIntent(ACTION_TOGGLE, requestCode = 101)
            )
            .addAction(
                0,
                getString(R.string.addMinuteTimerAction),
                createActionPendingIntent(ACTION_ADD_MINUTE, requestCode = 102)
            )
            .addAction(
                0,
                getString(R.string.finishAction),
                createActionPendingIntent(ACTION_FINISH, requestCode = 103)
            )

        if (labelColor != null) {
            builder.setColor(labelColor)
        }

        return builder.build()
    }

    private fun createOpenAppPendingIntent(): PendingIntent? {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        } ?: return null
        return PendingIntent.getActivity(
            this,
            100,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createActionPendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, TimerLiveNotificationService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_SHOW_OR_UPDATE = "com.literandltx.betime.action.TIMER_SHOW_OR_UPDATE"
        const val ACTION_TOGGLE = "com.literandltx.betime.action.TIMER_TOGGLE"
        const val ACTION_ADD_MINUTE = "com.literandltx.betime.action.TIMER_ADD_MINUTE"
        const val ACTION_FINISH = "com.literandltx.betime.action.TIMER_FINISH"
        const val ACTION_STOP = "com.literandltx.betime.action.TIMER_STOP"

        const val EXTRA_TIME_LEFT_SECONDS = "extra_time_left_seconds"
        const val EXTRA_IS_RUNNING = "extra_is_running"
        const val EXTRA_LABEL_NAME = "extra_label_name"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_LABEL_COLOR = "extra_label_color"

        fun sync(
            context: Context,
            timeLeftSeconds: Int,
            isRunning: Boolean,
            title: String = "",
            labelName: String,
            labelColor: Int? = null
        ) {
            val intent = Intent(context, TimerLiveNotificationService::class.java).apply {
                action = ACTION_SHOW_OR_UPDATE
                putExtra(EXTRA_TIME_LEFT_SECONDS, timeLeftSeconds)
                putExtra(EXTRA_IS_RUNNING, isRunning)
                putExtra(EXTRA_LABEL_NAME, labelName)
                putExtra(EXTRA_TITLE, title)
                if (labelColor != null) {
                    putExtra(EXTRA_LABEL_COLOR, labelColor)
                }
            }
            context.startForegroundService(intent)
        }

        fun stopSelfNotification(context: Context) {
            val intent = Intent(context, TimerLiveNotificationService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
