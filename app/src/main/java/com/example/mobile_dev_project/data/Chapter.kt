package com.example.mobile_dev_project.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapters")
data class Chapter (
    @PrimaryKey val bookChapters: String,
    val chapter: String,
    // TODO: change later to the Page object or something
    val lastReadingPosition: String
)