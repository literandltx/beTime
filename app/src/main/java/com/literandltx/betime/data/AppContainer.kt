package com.literandltx.betime.data

import android.content.Context
import com.literandltx.betime.data.preferences.SettingsPreferences
import com.literandltx.betime.data.preferences.dataStore
import com.literandltx.betime.data.repository.LabelsRepository
import com.literandltx.betime.data.repository.impl.OfflineLabelsRepository
import com.literandltx.betime.data.repository.impl.OfflineTimerOptionsRepository
import com.literandltx.betime.data.repository.TimerOptionsRepository
import com.literandltx.betime.data.repository.ActivePresetRepository
import com.literandltx.betime.data.repository.LabelColorsRepository
import com.literandltx.betime.data.repository.impl.OfflineActivePresetRepository
import com.literandltx.betime.data.repository.impl.OfflineTimerRecordRepository
import com.literandltx.betime.data.repository.TimerRecordRepository
import com.literandltx.betime.data.repository.impl.OfflineLabelColorsRepository
import com.literandltx.betime.util.notification.AndroidNotifier
import com.literandltx.betime.util.notification.NotificationChannelRegistrar
import com.literandltx.betime.util.notification.Notifier

interface AppContainer {
    val labelsRepository: LabelsRepository
    val timerOptionRepository: TimerOptionsRepository
    val activePresetRepository: ActivePresetRepository
    val timerRecordRepository: TimerRecordRepository
    val labelColorsRepository: LabelColorsRepository
    val settingsPreferences: SettingsPreferences
    val notificationChannelRegistrar: NotificationChannelRegistrar
    val notifier: Notifier
}

class AppDataContainer(private val context: Context) : AppContainer {

    override val labelsRepository: LabelsRepository by lazy {
        OfflineLabelsRepository(
            labelDao = TimerDatabase.getDatabase(context).labelDao()
        )
    }

    override val timerOptionRepository: TimerOptionsRepository by lazy {
        OfflineTimerOptionsRepository(
            timerOptionDao = TimerDatabase.getDatabase(context).timerOptionDao()
        )
    }

    override val activePresetRepository: ActivePresetRepository by lazy {
        OfflineActivePresetRepository(
            activePresetDao = TimerDatabase.getDatabase(context).activePresetDao()
        )
    }

    override val timerRecordRepository: TimerRecordRepository by lazy {
        OfflineTimerRecordRepository(
            timerRecordDao = TimerDatabase.getDatabase(context).timerRecordDao()
        )
    }

    override val labelColorsRepository: LabelColorsRepository by lazy {
        OfflineLabelColorsRepository(
            labelColorDao = TimerDatabase.getDatabase(context).labelColorDao()
        )
    }

    override val settingsPreferences: SettingsPreferences by lazy {
        SettingsPreferences(context.dataStore)
    }

    override val notificationChannelRegistrar: NotificationChannelRegistrar by lazy {
        NotificationChannelRegistrar(context.applicationContext)
    }

    override val notifier: Notifier by lazy {
        AndroidNotifier(
            context = context.applicationContext,
            channelRegistrar = notificationChannelRegistrar,
            settings = settingsPreferences
        )
    }

}
