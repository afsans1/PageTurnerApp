package com.example.mobile_dev_project.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ChapterRepository @Inject constructor(
    private val chapterDao: ChapterDao
) {

    suspend fun insertChapter(chapter: Chapter) {
        chapterDao.insertChapter(chapter)
    }

    fun getChaptersForBook(bookId: Int): Flow<List<Chapter>> {
        return chapterDao.getChaptersForBook(bookId)
    }

    fun getChapterById(id: Int): Flow<Chapter?> {
        return chapterDao.getChapterById(id)
    }

}