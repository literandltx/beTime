package com.literandltx.betime.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.room3.AutoMigration
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.DeleteColumn
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.withWriteTransaction
import com.literandltx.betime.data.dao.ActivePresetDao
import com.literandltx.betime.data.dao.DatabaseMetadataDao
import com.literandltx.betime.data.dao.LabelColorDao
import com.literandltx.betime.data.dao.LabelDao
import com.literandltx.betime.data.dao.TimerOptionDao
import com.literandltx.betime.data.dao.TimerRecordDao
import com.literandltx.betime.data.model.ActivePreset
import com.literandltx.betime.data.model.DatabaseMetadata
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.model.TimerOption
import com.literandltx.betime.data.model.TimerRecord
import com.literandltx.betime.data.util.DateTimePickModeConverter

@Database(
    entities = [
        Label::class,
        LabelColor::class,
        TimerOption::class,
        ActivePreset::class,
        TimerRecord::class,
        DatabaseMetadata::class
    ],
    version = 3,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(
            from = 2,
            to = 3,
            spec = TimerDatabase.ColorMigrationSpec::class
        )
    ]
)
@ColumnTypeConverters(DateTimePickModeConverter::class)
abstract class TimerDatabase : RoomDatabase() {

    @DeleteColumn(tableName = "labels", columnName = "color")
    class ColorMigrationSpec : AutoMigrationSpec

    abstract fun labelDao(): LabelDao
    abstract fun labelColorDao(): LabelColorDao
    abstract fun timerOptionDao(): TimerOptionDao
    abstract fun activePresetDao(): ActivePresetDao
    abstract fun timerRecordDao(): TimerRecordDao
    abstract fun databaseMetadataDao(): DatabaseMetadataDao

    companion object {
        @Volatile
        private var Instance: TimerDatabase? = null

        fun getDatabase(context: Context): TimerDatabase {
            return Instance ?: synchronized(this) {
                Instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TimerDatabase::class.java,
                    "timer_database"
                )
                    .build()
                    .also { Instance = it }
            }
        }

        suspend fun initialize(context: Context) {
            val db = getDatabase(context)

            db.withWriteTransaction {
                if (!db.databaseMetadataDao().isInitialized()) {
                    populateDatabase(
                        labelDao = db.labelDao(),
                        labelColorDao = db.labelColorDao(),
                        timerOptionDao = db.timerOptionDao(),
                        activePresetDao = db.activePresetDao()
                    )
                    db.databaseMetadataDao().insert(DatabaseMetadata())
                }
            }
        }

        private suspend fun populateDatabase(
            labelDao: LabelDao,
            labelColorDao: LabelColorDao,
            timerOptionDao: TimerOptionDao,
            activePresetDao: ActivePresetDao
        ) {
            val greenArgb = Color(0xFF4CAF50).toArgb()
            val amberArgb = Color(0xFFFFB300).toArgb()
            val coralArgb = Color(0xFFFF7043).toArgb()

            val defaultColors = listOf(
                LabelColor(colorArgb = greenArgb, orderIndex = 0),
                LabelColor(colorArgb = amberArgb, orderIndex = 1),
                LabelColor(colorArgb = coralArgb, orderIndex = 2)
            )
            defaultColors.forEach { labelColorDao.insert(it) }

            val insertedColors = labelColorDao.getAllColorsOnce()
            val greenId = insertedColors.first { it.colorArgb == greenArgb }.id
            val amberId = insertedColors.first { it.colorArgb == amberArgb }.id
            val coralId = insertedColors.first { it.colorArgb == coralArgb }.id

            val defaultLabels = listOf(
                Label(name = "Work", colorId = greenId, orderIndex = 0),
                Label(name = "Rest", colorId = amberId, orderIndex = 1),
                Label(name = "Study", colorId = coralId, orderIndex = 2)
            )
            defaultLabels.forEach { labelDao.insert(it) }

            val defaultTimerOptions = listOf(
                TimerOption(value = 20),
                TimerOption(value = 45),
                TimerOption(value = 60)
            )
            defaultTimerOptions.forEach { timerOptionDao.insert(it) }

            activePresetDao.setActivePreset(
                ActivePreset(
                    id = 1,
                    labelId = 1,
                    timerOptionId = 1
                )
            )
        }
    }
}
