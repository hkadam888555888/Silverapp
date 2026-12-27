package com.chandilab.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CustomerEntity::class,
        SampleEntity::class,
        SampleImageEntity::class,
        ExpenseEntity::class,
        DaybookEntity::class,
        SavedViewEntity::class
    ],
    version = 1,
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

        fun getInstance(context: Context): ChandiLabDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChandiLabDatabase::class.java,
                    "chandilab.db"
                ).build().also { INSTANCE = it }
            }
    }
}
