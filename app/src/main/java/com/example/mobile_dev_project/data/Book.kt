package com.example.mobile_dev_project.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book")
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Int,
    val title: String,
    val author: String,
    val url: String, // Download URL (e.g., https://gutenberg.org/cache/epub/49211/pg49211-h.zip)
    val coverUrl: String, // Local path to cover image (e.g., /storage/.../DownloadedFiles/BookName/images/cover.jpg)
    val localDirectoryPath: String, // Local path to book directory (e.g., /storage/.../DownloadedFiles/BookName)
    val dateCreated: String,
    val lastAccessed: String,
    val lastChapterViewedId: Int? = null // ID of the last chapter viewed (nullable if no chapter has been viewed yet)
)
