package com.example.mobile_dev_project.data

class PageRepository(private val pageDao: PageDao) {

    suspend fun insertPage(page: Page) {
        pageDao.insertPage(page)
    }

    suspend fun getPagesForChapter(chapterId: Int): List<Page> {
        return pageDao.getPagesForChapter(chapterId)
    }
}