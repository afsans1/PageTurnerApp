package com.example.mobile_dev_project.ui

import android.app.Application
import androidx.room.Room
import com.example.mobile_dev_project.data.AppDatabase
import com.example.mobile_dev_project.data.repository.FileRepository
import dagger.hilt.android.HiltAndroidApp

// Application container class used for manual DI
class AppContainer(app: Application) {
    val fileRepository = FileRepository(app.applicationContext)
}

@HiltAndroidApp
class MobileDevProjectApp : Application() {
    // Application container
    lateinit var container: AppContainer
    lateinit var database: AppDatabase
        private set
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "book_database"
        ).build()
    }
}

