package me.dio.minhasreceitasapp.data

import android.content.Context
import androidx.room.Room

private var INSTANCE: AppDatabase? = null

val Context.db: AppDatabase
    get() {
        synchronized(this) {
            var instance = INSTANCE
            if (instance == null) {
                instance = Room.databaseBuilder(
                    applicationContext,
                    AppDatabase::class.java,
                    "database-recipe"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
            }
            return instance
        }
    }
