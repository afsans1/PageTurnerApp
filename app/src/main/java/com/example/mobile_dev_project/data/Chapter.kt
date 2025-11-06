package com.example.mobile_dev_project.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapter")
data class Chapter (
    @PrimaryKey(autoGenerate = true) val chapterId: Int,
    val bookId: Int, // Foreign key to book table
    val title: String,
    val order: Int, // Maybe the order of chapter of the book? so Chapter No.?
    val url: String, // Url to Local Storage for the chapter
    val lastReadingPositionX: Float = 0f, // X position of last reading position
    val lastReadingPositionY: Float = 0f // Y position of last reading position
)