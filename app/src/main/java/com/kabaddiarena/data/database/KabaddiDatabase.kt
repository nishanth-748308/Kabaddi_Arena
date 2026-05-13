package com.kabaddiarena.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kabaddiarena.data.dao.MatchDao
import com.kabaddiarena.data.dao.MatchStatsDao
import com.kabaddiarena.data.dao.UserDao
import com.kabaddiarena.data.entities.Match
import com.kabaddiarena.data.entities.MatchStats
import com.kabaddiarena.data.entities.User

@Database(
    entities = [User::class, Match::class, MatchStats::class],
    version = 3,
    exportSchema = false
)
abstract class KabaddiDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun matchDao(): MatchDao
    abstract fun matchStatsDao(): MatchStatsDao

    companion object {
        @Volatile
        private var INSTANCE: KabaddiDatabase? = null

        // Migration from v1 (no role column) to v2 (with role column)
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE users ADD COLUMN role TEXT NOT NULL DEFAULT 'player'"
                )
            }
        }

        // Migration from v2 to v3: add userId to matches for per-user history scoping
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE matches ADD COLUMN userId INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        fun getDatabase(context: Context): KabaddiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KabaddiDatabase::class.java,
                    "kabaddi_arena_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration() // Safety net for dev/fresh installs
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
