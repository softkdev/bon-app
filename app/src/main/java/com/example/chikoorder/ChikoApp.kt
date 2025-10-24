package com.example.chikoorder

import android.app.Application
import com.example.chikoorder.data.AppDatabase

class ChikoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // initialize DB if needed
        AppDatabase.getInstance(applicationContext)
    }
}