package com.example.mobile_dev_project.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ChapterDao {
    @Insert
    suspend fun insertChapter(chapter: Chapter)

    @Query("SELECT * FROM chapter WHERE title = :title")
    suspend fun getChaptersForBook(title: String): List<Chapter>
}
