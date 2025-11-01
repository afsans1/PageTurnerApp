package com.example.mobile_dev_project.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PageDao {
    @Insert
    suspend fun insertPage(page: Page)

    @Query("SELECT * FROM page WHERE chapterId = :chapterId")
    suspend fun getPagesForChapter(chapterId: Int): List<Page>
}
