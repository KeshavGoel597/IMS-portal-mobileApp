package com.ims.app

import android.app.Application
import com.ims.app.data.db.AppDatabase

class IMSApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate() {
        super.onCreate()
        // Trigger database creation and seeding
        database
    }
}
