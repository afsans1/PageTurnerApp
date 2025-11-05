package com.example.mobile_dev_project.data

import javax.inject.Inject

class ChapterRepository @Inject constructor(
    private val chapterDao: ChapterDao
) {

    suspend fun insertChapter(chapter: Chapter) {
        chapterDao.insertChapter(chapter)
    }

    suspend fun getChaptersForBook(bookId: Int): List<Chapter> {
        return chapterDao.getChaptersForBook(bookId)
    }
}