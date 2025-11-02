package com.example.mobile_dev_project.ui

import android.app.Application
import com.example.mobile_dev_project.data.AppDatabase
import com.example.mobile_dev_project.data.BookRepository
import com.example.mobile_dev_project.data.repository.FileRepository

// Application container class used for manual DI
class AppContainer(app: Application) {
    val fileRepository = FileRepository(app.applicationContext)
    private val bookDao = AppDatabase.getInstance(app).bookDao()
    val bookRepository = BookRepository(bookDao)
}
class MobileDevProjectApp : Application() {
    // Application container
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
