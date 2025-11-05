package com.example.mobile_dev_project.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    @Insert
    suspend fun insertChapter(chapter: Chapter)

    @Query("SELECT * FROM chapter WHERE bookId = :bookId ORDER BY `order` ASC")
    fun getChaptersForBook(bookId: Int): Flow<List<Chapter>>

    @Query("SELECT * FROM chapter WHERE chapterId = :id")
    fun getChapterById(id: Int): Flow<Chapter?>
}

