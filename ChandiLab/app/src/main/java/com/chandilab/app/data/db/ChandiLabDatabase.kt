package com.chandilab.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CustomerEntity::class,
        SampleEntity::class,
        SampleImageEntity::class,
        ExpenseEntity::class,
        DaybookEntity::class,
        SavedViewEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class ChandiLabDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun sampleDao(): SampleDao
    abstract fun sampleImageDao(): SampleImageDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun daybookDao(): DaybookDao
    abstract fun savedViewDao(): SavedViewDao

    companion object {
        @Volatile
        private var INSTANCE: ChandiLabDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE samples ADD COLUMN sikaaValue REAL NOT NULL DEFAULT 100.0")
                db.execSQL("ALTER TABLE samples ADD COLUMN chemicalReading REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE samples ADD COLUMN certificateRequested INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE sample_images ADD COLUMN isCertificate INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE samples ADD COLUMN touchAdjustment REAL NOT NULL DEFAULT 0.0")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE samples ADD COLUMN certificateNo INTEGER")
            }
        }

        fun getInstance(context: Context): ChandiLabDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChandiLabDatabase::class.java,
                    "chandilab.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
