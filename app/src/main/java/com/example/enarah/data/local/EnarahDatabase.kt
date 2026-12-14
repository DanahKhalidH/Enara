package com.example.enarah.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Note: gradle.properties runs Gradle with an English locale (-Duser.language=en),
// so the Room code generator writes normal digits (0-9) even on an Arabic Windows.
@Database(
    entities = [
        SchoolEntity::class,
        FavoriteEntity::class,
        ReviewEntity::class,
        UserProfileEntity::class,
        AutismLevelEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class EnarahDatabase : RoomDatabase() {
    abstract fun schoolDao(): SchoolDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun reviewDao(): ReviewDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun autismLevelDao(): AutismLevelDao

    companion object {
        // Version 1 -> 2: adds the map coordinates to the schools table,
        // and separates the old review author names from the star rating.
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE schools ADD COLUMN latitude REAL")
                db.execSQL("ALTER TABLE schools ADD COLUMN longitude REAL")
                db.execSQL("UPDATE schools SET latitude = 26.4207, longitude = 50.0888 WHERE id = 'al_noor'")
                db.execSQL("UPDATE schools SET latitude = 26.4335, longitude = 50.1050 WHERE id = 'al_amal'")
                db.execSQL("UPDATE schools SET latitude = 26.3980, longitude = 50.0720 WHERE id = 'dammam_academy'")
                db.execSQL("UPDATE schools SET latitude = 26.4090, longitude = 50.1180 WHERE id = 'bright_future'")
                db.execSQL("UPDATE reviews SET authorName = 'Parent' WHERE authorName LIKE 'Verified Parent%'")
            }
        }

        @Volatile
        private var instance: EnarahDatabase? = null

        fun getDatabase(context: Context): EnarahDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    EnarahDatabase::class.java,
                    "enarah.db"
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
