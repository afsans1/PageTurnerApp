package com.example.mobile_dev_project.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapters")
data class Chapter (
    @PrimaryKey(autoGenerate = true) val chapterId: Int = 0,
    val bookId: Int, // FK referencing Book.id
    val chapterTitle: String,
    // TODO: change later to the Page object or something
    val lastReadingPosition: String
)