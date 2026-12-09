package com.literandltx.betime.util.notification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.preferences.SettingsPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val TAG = "AndroidNotifier"

const val NOTIFICATION_TIMER_RUNNING = 1
const val NOTIFICATION_TIMER_FINISHED = 2

private val DEFAULT_VIBRATION = longArrayOf(0L, 300L, 200L, 300L)

enum class NotificationChannelType(
    val id: String,
    val channelName: String,
    val channelDescription: String,
    val importance: Int,
    val vibrate: Boolean,
    val sound: Boolean,
) {
    TIMER_RUNNING(
        id = "timer_running_v1",
        channelName = "Timer running",
        channelDescription = "Ongoing timer countdown",
        importance = NotificationManagerCompat.IMPORTANCE_LOW,
        vibrate = false,
        sound = false,
    ),
    ALERT_SOUND_VIBRATION_BANNER(
        id = "alert_sv_banner_v3",
        channelName = "Sound + vibration (banner)",
        channelDescription = "Banner, sound and vibration when a timer ends",
        importance = NotificationManagerCompat.IMPORTANCE_HIGH,
        vibrate = true,
        sound = true,
    ),
    ALERT_SOUND_VIBRATION(
        id = "alert_sv_v3",
        channelName = "Sound + vibration",
        channelDescription = "Sound and vibration without banner when a timer ends",
        importance = NotificationManagerCompat.IMPORTANCE_DEFAULT,
        vibrate = true,
        sound = true,
    ),
    ALERT_VIBRATION_BANNER(
        id = "alert_v_banner_v3",
        channelName = "Vibration only (banner)",
        channelDescription = "Banner and vibration without sound when a timer ends",
        importance = NotificationManagerCompat.IMPORTANCE_HIGH,
        vibrate = true,
        sound = false,
    ),
    ALERT_VIBRATION(
        id = "alert_v_v3",
        channelName = "Vibration only",
        channelDescription = "Vibration without sound or banner when a timer ends",
        importance = NotificationManagerCompat.IMPORTANCE_DEFAULT,
        vibrate = true,
        sound = false,
    ),
    ALERT_SOUND_BANNER(
        id = "alert_s_banner_v3",
        channelName = "Sound only (banner)",
        channelDescription = "Banner and sound without vibration when a timer ends",
        importance = NotificationManagerCompat.IMPORTANCE_HIGH,
        vibrate = false,
        sound = true,
    ),
    ALERT_SOUND(
        id = "alert_s_v3",
        channelName = "Sound only",
        channelDescription = "Sound without vibration or banner when a timer ends",
        importance = NotificationManagerCompat.IMPORTANCE_DEFAULT,
        vibrate = false,
        sound = true,
    ),
    ALERT_SILENT(
        id = "alert_silent_v3",
        channelName = "Silent",
        channelDescription = "Notification only, no banner, sound or vibration",
        importance = NotificationManagerCompat.IMPORTANCE_LOW,
        vibrate = false,
        sound = false,
    );

    fun toChannel(): NotificationChannelCompat =
        NotificationChannelCompat.Builder(id, importance)
            .setName(channelName)
            .setDescription(channelDescription)
            .setVibrationEnabled(vibrate)
            .apply {
                if (vibrate) setVibrationPattern(DEFAULT_VIBRATION)
                if (!sound) setSound(null, null)
            }
            .build()

    companion object {
        fun resolve(
            banner: Boolean,
            sound: Boolean,
            vibration: Boolean,
        ): NotificationChannelType = when {
            !sound && !vibration -> ALERT_SILENT
            sound && vibration -> if (banner) ALERT_SOUND_VIBRATION_BANNER else ALERT_SOUND_VIBRATION
            sound -> if (banner) ALERT_SOUND_BANNER else ALERT_SOUND
            else -> if (banner) ALERT_VIBRATION_BANNER else ALERT_VIBRATION
        }
    }
}

class NotificationChannelRegistrar(private val context: Context) {
    fun register() {
        val manager = NotificationManagerCompat.from(context)
        NotificationChannelType.entries.forEach { manager.createNotificationChannel(it.toChannel()) }
    }
}

interface Notifier {
    fun hasPermission(): Boolean

    fun notify(
        channel: NotificationChannelType,
        notificationId: Int,
        title: String,
        content: String,
        ongoing: Boolean = false,
    )

    fun cancel(notificationId: Int)

    fun notifyTimerFinished(title: String, content: String)

    fun notifyTimerRunning(title: String, content: String) =
        notify(
            channel = NotificationChannelType.TIMER_RUNNING,
            notificationId = NOTIFICATION_TIMER_RUNNING,
            title = title,
            content = content,
            ongoing = true,
        )

    fun syncLiveTimerNotification(
        timeLeftSeconds: Int,
        isRunning: Boolean,
        label: LabelWithColor?
    )

    fun stopLiveTimerNotification()
}

class AndroidNotifier(
    private val context: Context,
    channelRegistrar: NotificationChannelRegistrar,
    private val settings: SettingsPreferences,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : Notifier {

    private val manager = NotificationManagerCompat.from(context)

    init {
        channelRegistrar.register()
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun notifyTimerFinished(title: String, content: String) {
        scope.launch {
            val banner = settings.alertBannerEnabledFlow.first()
            val sound = settings.alertSoundEnabledFlow.first()
            val vibration = settings.alertVibrationEnabledFlow.first()

            val channel = NotificationChannelType.resolve(
                banner = banner,
                sound = sound,
                vibration = vibration,
            )
            Log.d(TAG, "resolve banner=$banner sound=$sound vibration=$vibration -> ${channel.id}")

            notify(
                channel = channel,
                notificationId = NOTIFICATION_TIMER_FINISHED,
                title = title,
                content = content,
            )
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun notify(
        channel: NotificationChannelType,
        notificationId: Int,
        title: String,
        content: String,
        ongoing: Boolean,
    ) {
        if (!hasPermission()) {
            Log.w(TAG, "POST_NOTIFICATIONS not granted; skipping id=$notificationId")
            return
        }

        val notificationBuilder = NotificationCompat.Builder(context, channel.id)
            .setSmallIcon(com.literandltx.betime.R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setOngoing(ongoing)
            .setAutoCancel(!ongoing)
            .setPriority(
                if (channel.importance >= NotificationManagerCompat.IMPORTANCE_HIGH) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                }
            )

        if (!ongoing) {
            val showsBanner = channel.importance == NotificationManagerCompat.IMPORTANCE_HIGH
            notificationBuilder.setCategory(
                if (showsBanner) NotificationCompat.CATEGORY_ALARM
                else NotificationCompat.CATEGORY_REMINDER
            )
        }

        val actual = manager.getNotificationChannelCompat(channel.id)?.importance
        Log.d(TAG, "channel=${channel.id} declared=${channel.importance} actual=$actual")

        manager.notify(notificationId, notificationBuilder.build())
        Log.d(TAG, "Dispatched id=$notificationId channel=${channel.id}")
    }

    override fun syncLiveTimerNotification(
        timeLeftSeconds: Int,
        isRunning: Boolean,
        label: LabelWithColor?
    ) {
        if (!hasPermission()) {
            Log.w(TAG, "POST_NOTIFICATIONS not granted; skipping live notification")
            return
        }
        TimerLiveNotificationService.sync(
            context = context,
            timeLeftSeconds = timeLeftSeconds,
            isRunning = isRunning,
            labelName = label?.label?.name.orEmpty(),
            title = "Focus",
            labelColor = label?.color?.composeColor?.toArgb()
        )
    }

    override fun stopLiveTimerNotification() {
        TimerLiveNotificationService.stopSelfNotification(context)
        manager.cancel(NOTIFICATION_TIMER_RUNNING)
    }

    override fun cancel(notificationId: Int) = manager.cancel(notificationId)

    override fun hasPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
}
