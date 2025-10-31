package com.example.mobile_dev_project.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "page")
data class Page(
    @PrimaryKey(autoGenerate = true) val pageId: Int = 0,
    val chapterId: Int, // FK referencing Chapter.chapterId
    val text: String,
    val images: String
)