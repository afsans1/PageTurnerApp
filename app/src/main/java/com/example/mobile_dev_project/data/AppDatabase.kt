package com.example.mobile_dev_project.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Book::class, Chapter::class, Page::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun chapterDao(): ChapterDao
    abstract fun pageDao(): PageDao
}
