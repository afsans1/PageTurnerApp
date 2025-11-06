package com.example.mobile_dev_project.data

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for ChapterRepository using fake/mocked ChapterDao.
 *
 * References:
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-test-viewmodel
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-coroutines-android-studio
 */
class ChapterRepositoryTest {

    private lateinit var fakeChapterDao: ChapterDao
    private lateinit var chapterRepository: ChapterRepository

    @Before
    fun setup() {
        // Create a fake/mocked ChapterDao
        fakeChapterDao = mockk<ChapterDao>(relaxed = true)
        chapterRepository = ChapterRepository(fakeChapterDao)
    }

    /**
     * Helper function to create a test chapter
     */
    private fun createTestChapter(
        chapterId: Int = 1,
        bookId: Int = 1,
        title: String = "Test Chapter",
        order: Int = 1,
        url: String = "/path/to/chapter.html",
        lastReadingPosition: String = "0"
    ): Chapter {
        return Chapter(
            chapterId = chapterId,
            bookId = bookId,
            title = title,
            order = order,
            url = url,
            lastReadingPosition = lastReadingPosition
        )
    }

}
