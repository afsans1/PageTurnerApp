package com.example.mobile_dev_project.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "page")
data class Page(
    @PrimaryKey val chapter: String,
    val text: String,
    val images: String
)