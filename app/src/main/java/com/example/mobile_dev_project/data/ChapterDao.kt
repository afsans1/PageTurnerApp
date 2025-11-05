package com.example.mobile_dev_project.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ChapterDao {
    @Insert
    suspend fun insertChapter(chapter: Chapter)

    @Query("SELECT * FROM chapter WHERE bookId = :bookId ORDER BY `order` ASC")
    suspend fun getChaptersForBook(bookId: Int): List<Chapter>
}
