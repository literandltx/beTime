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
            val defaultColors = listOf(
                "blue" to Color(0xFF2979FF),
                "red" to Color(0xFFFF5252),
                "green" to Color(0xFF4CAF50),
                "amber" to Color(0xFFFFB300),
                "purple" to Color(0xFFAB47BC),
                "coral" to Color(0xFFFF7043),
                "teal" to Color(0xFF26A69A),
                "pink" to Color(0xFFEC407A)
            )

            defaultColors.forEachIndexed { index, (_, color) ->
                labelColorDao.insert(
                    LabelColor(
                        colorArgb = color.toArgb(),
                        orderIndex = index
                    )
                )
            }

            val insertedColors = labelColorDao.getAllColorsOnce()
            val colorIds = insertedColors.associate { it.colorArgb to it.id }

            val defaultLabels = listOf(
                Label(name = "Work", colorId = colorIds.getValue(Color(0xFF4CAF50).toArgb()), orderIndex = 0),
                Label(name = "Rest", colorId = colorIds.getValue(Color(0xFFFFB300).toArgb()), orderIndex = 1),
                Label(name = "Study", colorId = colorIds.getValue(Color(0xFFFF7043).toArgb()), orderIndex = 2)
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
