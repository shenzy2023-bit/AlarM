package com.hotaro.mascot.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [AlarmEntity::class], version = 6, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao

    companion object {
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE alarms ADD COLUMN mathOperations TEXT NOT NULL DEFAULT 'Addition,Subtraction'")
                db.execSQL("ALTER TABLE alarms ADD COLUMN mathDifficulty TEXT NOT NULL DEFAULT 'Easy'")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE alarms ADD COLUMN label TEXT NOT NULL DEFAULT 'Tatlı Sabah Uyanışı'")
                db.execSQL("ALTER TABLE alarms ADD COLUMN missionSubMode TEXT NOT NULL DEFAULT 'default'")
                db.execSQL("ALTER TABLE alarms ADD COLUMN difficulty TEXT NOT NULL DEFAULT 'MEDIUM'")
                db.execSQL("ALTER TABLE alarms ADD COLUMN rounds INTEGER NOT NULL DEFAULT 3")
                db.execSQL("ALTER TABLE alarms ADD COLUMN customPhrase TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE alarms ADD COLUMN progressiveVolume INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE alarms ADD COLUMN volumeLockEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE alarms ADD COLUMN wallpaperTheme TEXT NOT NULL DEFAULT 'classic_pink'")
                db.execSQL("ALTER TABLE alarms ADD COLUMN wallpaperUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE alarms ADD COLUMN snoozeLimit INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE alarms ADD COLUMN snoozeUsed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE alarms ADD COLUMN wakeUpCheckEnabled INTEGER NOT NULL DEFAULT 1")
                // Normalize legacy challenges into the 7 allowed Stitch missions
                db.execSQL("UPDATE alarms SET challengeType = 'MATH' WHERE UPPER(challengeType) IN ('QR_CODE', 'QR CODE', 'QR', 'CAMERA', 'AI_CAMERA', 'NONE', '')")
                db.execSQL("UPDATE alarms SET challengeType = 'MEMORY' WHERE UPPER(challengeType) = 'PUZZLE'")
                db.execSQL("UPDATE alarms SET challengeType = 'SHAKE' WHERE UPPER(challengeType) IN ('SHAKE', 'REFLEX')")
                db.execSQL("UPDATE alarms SET challengeType = 'MATH' WHERE UPPER(challengeType) NOT IN ('MATH', 'TYPING', 'PATTERN', 'MEMORY', 'STROOP', 'SHAKE', 'COMBO')")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "strict_clock_database"
                )
                    .addMigrations(MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
