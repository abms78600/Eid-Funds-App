package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [EidEntity::class, RecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class EidFundDatabase : RoomDatabase() {
    abstract fun eidFundDao(): EidFundDao

    companion object {
        @Volatile
        private var instance: EidFundDatabase? = null

        fun getInstance(context: Context): EidFundDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    EidFundDatabase::class.java,
                    "eid_fund_manager.db"
                ).build().also { instance = it }
            }
    }
}
