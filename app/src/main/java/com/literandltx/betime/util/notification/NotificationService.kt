package com.literandltx.betime.util.notification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.literandltx.betime.R
import com.literandltx.betime.data.preferences.SettingsPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

private const val TAG = "AndroidNotifier"

const val NOTIFICATION_TIMER_RUNNING = 1
const val NOTIFICATION_TIMER_FINISHED = 2

private val DEFAULT_VIBRATION = longArrayOf(0L, 300L, 200L, 300L)

private data class AlertChannelSettings(
    val bannerEnabled: Boolean = SettingsPreferences.DEFAULT_ALERT_BANNER_ENABLED,
    val soundEnabled: Boolean = SettingsPreferences.DEFAULT_ALERT_SOUND_ENABLED,
    val vibrationEnabled: Boolean = SettingsPreferences.DEFAULT_ALERT_VIBRATION_ENABLED,
)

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
        id = "alert_sv_banner_v2",
        channelName = "Sound + vibration (banner)",
        channelDescription = "Banner, sound and vibration when a timer ends",
        importance = NotificationManagerCompat.IMPORTANCE_HIGH,
        vibrate = true,
        sound = true,
    ),
    ALERT_SOUND_VIBRATION(
        id = "alert_sv_v2",
        channelName = "Sound + vibration",
        channelDescription = "Sound and vibration without banner when a timer ends",
        importance = NotificationManagerCompat.IMPORTANCE_DEFAULT,
        vibrate = true,
        sound = true,
    ),
    ALERT_VIBRATION_BANNER(
        id = "alert_v_banner_v2",
        channelName = "Vibration only (banner)",
        channelDescription = "Banner and vibration without sound when a timer ends",
        importance = NotificationManagerCompat.IMPORTANCE_HIGH,
        vibrate = true,
        sound = false,
    ),
    ALERT_VIBRATION(
        id = "alert_v_v2",
        channelName = "Vibration only",
        channelDescription = "Vibration without sound or banner when a timer ends",
        importance = NotificationManagerCompat.IMPORTANCE_DEFAULT,
        vibrate = true,
        sound = false,
    ),
    ALERT_SOUND_BANNER(
        id = "alert_s_banner_v2",
        channelName = "Sound only (banner)",
        channelDescription = "Banner and sound without vibration when a timer ends",
        importance = NotificationManagerCompat.IMPORTANCE_HIGH,
        vibrate = false,
        sound = true,
    ),
    ALERT_SOUND(
        id = "alert_s_v2",
        channelName = "Sound only",
        channelDescription = "Sound without vibration or banner when a timer ends",
        importance = NotificationManagerCompat.IMPORTANCE_DEFAULT,
        vibrate = false,
        sound = true,
    ),
    ALERT_SILENT(
        id = "alert_silent_v2",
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
}

class AndroidNotifier(
    private val context: Context,
    channelRegistrar: NotificationChannelRegistrar,
    settings: SettingsPreferences,
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : Notifier {

    private val manager = NotificationManagerCompat.from(context)

    @Volatile
    private var currentAlertSettings = AlertChannelSettings()

    init {
        channelRegistrar.register()
        scope.launch {
            combine(
                settings.alertBannerEnabledFlow,
                settings.alertSoundEnabledFlow,
                settings.alertVibrationEnabledFlow,
            ) { banner, sound, vibration ->
                AlertChannelSettings(
                    bannerEnabled = banner,
                    soundEnabled = sound,
                    vibrationEnabled = vibration,
                )
            }.collect { latest ->
                currentAlertSettings = latest
            }
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun notifyTimerFinished(title: String, content: String) {
        val alert = currentAlertSettings
        val channel = NotificationChannelType.resolve(
            banner = alert.bannerEnabled,
            sound = alert.soundEnabled,
            vibration = alert.vibrationEnabled,
        )

        notify(
            channel = channel,
            notificationId = NOTIFICATION_TIMER_FINISHED,
            title = title,
            content = content,
        )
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
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setOngoing(ongoing)
            .setAutoCancel(!ongoing)

        if (!ongoing) {
            notificationBuilder.setCategory(NotificationCompat.CATEGORY_ALARM)
        }

        manager.notify(notificationId, notificationBuilder.build())
        Log.d(TAG, "Dispatched id=$notificationId channel=${channel.id}")
    }

    override fun cancel(notificationId: Int) = manager.cancel(notificationId)

    override fun hasPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
}
