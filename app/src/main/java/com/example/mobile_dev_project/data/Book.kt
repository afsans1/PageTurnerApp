package com.example.mobile_dev_project.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book")
data class Book(
    @PrimaryKey(autoGenerate = true) val uniqueId: Int = 0,
    val title: String,
    val author: String,
    val bookChapters: String, // FK to chapters
    val url: String,
    val lastAccessed: String
    // Still unsure what to do with the cover image
    // val coverImage: String
)
