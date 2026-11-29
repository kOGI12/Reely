package com.example.reely

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Database(
    entities = [SavedReel::class],
    version = 1,
    exportSchema = false
)
abstract class ReelyDatabase : RoomDatabase() {

    abstract fun savedReelDao(): SavedReelDao

    companion object {
        @Volatile
        private var instance: ReelyDatabase? = null

        val databaseExecutor: ExecutorService = Executors.newSingleThreadExecutor()

        fun getInstance(context: Context): ReelyDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ReelyDatabase::class.java,
                    "reely_database"
                ).build().also { instance = it }
            }
        }
    }
}