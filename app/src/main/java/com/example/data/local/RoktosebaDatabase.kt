package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [DonorEntity::class, BloodRequestEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class RoktosebaDatabase : RoomDatabase() {
  abstract fun donorDao(): DonorDao

  abstract fun bloodRequestDao(): BloodRequestDao

  companion object {
    @Volatile private var INSTANCE: RoktosebaDatabase? = null

    fun getInstance(context: Context): RoktosebaDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                RoktosebaDatabase::class.java,
                "roktoseba_madhupur.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
