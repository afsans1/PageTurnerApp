package com.example.mobile_dev_project.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Unit tests for ChapterDao using in-memory database.
 *
 * References:
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-update-data-room
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-coroutines-android-studio
 */
@RunWith(RobolectricTestRunner::class)
class ChapterDaoTest {

    private lateinit var database: BookRoomDatabase
    private lateinit var chapterDao: ChapterDao

    @Before
    fun setup() {
        // Create an in-memory database for testing
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BookRoomDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        chapterDao = database.chapterDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    /**
     * Helper function to create a test chapter
     */
    private fun createTestChapter(
        chapterId: Int = 0,
        bookId: Int = 1,
        title: String = "Chapter 1",
        order: Int = 1,
        url: String = "/path/to/chapter1.html",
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

    @Test
    fun insertChapter_storesChapterInDatabase() = runBlocking {
        // Inserting a chapter
        val chapter = createTestChapter(
            title = "Introduction",
            bookId = 1,
            order = 1
        )

        chapterDao.insertChapter(chapter)

        // The chapter should be retrievable from the database
        val chapters = chapterDao.getChaptersForBook(1)
        assertEquals("Should return 1 chapter", 1, chapters.size)
        assertEquals("Title should match", "Introduction", chapters[0].title)
        assertEquals("Book ID should match", 1, chapters[0].bookId)
        assertEquals("Order should match", 1, chapters[0].order)
    }
}
