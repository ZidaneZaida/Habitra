package com.habitra.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.habitra.app.data.local.dao.AppSettingsDao
import com.habitra.app.data.local.dao.HabitDao
import com.habitra.app.data.local.dao.HabitLogDao
import com.habitra.app.data.local.dao.IdentityDao
import com.habitra.app.data.local.entity.AppSettingsEntity
import com.habitra.app.data.local.entity.HabitEntity
import com.habitra.app.data.local.entity.HabitLogEntity
import com.habitra.app.data.local.entity.IdentityEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Main Room Database for Habitra application.
 * Fully local and offline-first persistence.
 */
@Database(
    entities = [
        HabitEntity::class,
        IdentityEntity::class,
        HabitLogEntity::class,
        AppSettingsEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class HabitraDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun identityDao(): IdentityDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: HabitraDatabase? = null

        /**
         * Adds the identity snapshot column required to attribute identity votes historically
         * without rewriting existing completion rows (PRD §6.8).
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habit_logs ADD COLUMN identityIdSnapshot TEXT")
            }
        }

        /**
         * Adds the single-row settings table used for the custom day reset and reminder switch.
         * Existing installs keep working: the repository falls back to defaults until the first write.
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS app_settings (
                        id INTEGER NOT NULL PRIMARY KEY,
                        dayResetHour INTEGER NOT NULL,
                        dayResetMinute INTEGER NOT NULL,
                        notificationEnabled INTEGER NOT NULL,
                        updatedAtEpochMilli INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Obtains the singleton HabitraDatabase instance.
         */
        fun getInstance(context: Context): HabitraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HabitraDatabase::class.java,
                    "habitra.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Pre-populate initial default identities from design specs
                        CoroutineScope(Dispatchers.IO).launch {
                            val identityDao = getInstance(context).identityDao()
                            identityDao.insertIdentity(IdentityEntity("id_pembaca", "Pembaca Rutin", "#76D6A0", 0))
                            identityDao.insertIdentity(IdentityEntity("id_disiplin", "Pribadi Disiplin", "#76D6A0", 0))
                            identityDao.insertIdentity(IdentityEntity("id_sehat", "Pribadi Sehat", "#76D6A0", 0))
                            identityDao.insertIdentity(IdentityEntity("id_ibadah", "Taat Ibadah", "#76D6A0", 0))
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
