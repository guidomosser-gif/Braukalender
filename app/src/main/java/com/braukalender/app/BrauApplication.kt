package com.braukalender.app

import android.app.Application
import androidx.room.Room
import com.braukalender.app.data.AppDatabase

class BrauApplication : Application() {
    val database: AppDatabase by lazy {
        Room.databaseBuilder(applicationContext, AppDatabase::class.java, "braukalender.db").build()
    }
}
