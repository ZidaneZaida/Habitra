package com.habitra.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.habitra.app.data.local.dao.HabitDao
import com.habitra.app.data.local.dao.HabitLogDao
import com.habitra.app.data.local.dao.IdentityDao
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
        HabitLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HabitraDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun identityDao(): IdentityDao
    abstract fun habitLogDao(): HabitLogDao

    companion object {
        @Volatile
        private var INSTANCE: HabitraDatabase? = null

        /**
         * Obtains the singleton HabitraDatabase instance.
         */
        fun getInstance(context: Context): HabitraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HabitraDatabase::class.java,
                    "habitra.db"
                ).addCallback(object : Callback() {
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
