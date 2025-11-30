package com.example.mobile_dev_project.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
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
        lastReadingPositionX: Float = 0f,
        lastReadingPositionY: Float = 0f
    ): Chapter {
        return Chapter(
            chapterId = chapterId,
            bookId = bookId,
            title = title,
            order = order,
            url = url,
            lastReadingPositionX = lastReadingPositionX,
            lastReadingPositionY = lastReadingPositionY
        )
    }

    /**
     * Test: Inserting a chapter should store it in the database
     */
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
        val chapters = chapterDao.getChaptersForBook(1).first()
        assertEquals("Should return 1 chapter", 1, chapters.size)
        assertEquals("Title should match", "Introduction", chapters[0].title)
        assertEquals("Book ID should match", 1, chapters[0].bookId)
        assertEquals("Order should match", 1, chapters[0].order)
    }

    /**
     * Test: getChaptersForBook should return chapters for specific book
     */
    @Test
    fun getChaptersForBook_returnsChaptersForSpecificBook() = runBlocking {
        // Inserting chapters for different books
        val chapter1 = createTestChapter(bookId = 1, title = "Book 1 Chapter 1", order = 1)
        val chapter2 = createTestChapter(bookId = 1, title = "Book 1 Chapter 2", order = 2)
        val chapter3 = createTestChapter(bookId = 2, title = "Book 2 Chapter 1", order = 1)

        chapterDao.insertChapter(chapter1)
        chapterDao.insertChapter(chapter2)
        chapterDao.insertChapter(chapter3)

        // Getting chapters for book 1
        val book1Chapters = chapterDao.getChaptersForBook(1).first()

        // Should return only chapters for book 1
        assertEquals("Should return 2 chapters for book 1", 2, book1Chapters.size)
        assertTrue("Should contain Book 1 Chapter 1", book1Chapters.any { it.title == "Book 1 Chapter 1" })
        assertTrue("Should contain Book 1 Chapter 2", book1Chapters.any { it.title == "Book 1 Chapter 2" })
        assertFalse("Should not contain Book 2 chapters", book1Chapters.any { it.title == "Book 2 Chapter 1" })
    }

    /**
     * Test: getChaptersForBook should return empty list when no chapters exist
     */
    @Test
    fun getChaptersForBook_returnsEmptyListWhenNoChapters() = runBlocking {
        // Getting chapters for a book with no chapters
        val chapters = chapterDao.getChaptersForBook(999).first()

        // Should return empty list
        assertTrue("Should return empty list", chapters.isEmpty())
    }

    /**
     * Test: getChaptersForBook should return chapters in order
     */
    @Test
    fun getChaptersForBook_returnsChaptersInOrder() = runBlocking {
        // Inserting chapters in non-sequential order
        val chapter3 = createTestChapter(bookId = 1, title = "Chapter 3", order = 3)
        val chapter1 = createTestChapter(bookId = 1, title = "Chapter 1", order = 1)
        val chapter2 = createTestChapter(bookId = 1, title = "Chapter 2", order = 2)

        chapterDao.insertChapter(chapter3)
        chapterDao.insertChapter(chapter1)
        chapterDao.insertChapter(chapter2)

        // Getting chapters for book 1
        val chapters = chapterDao.getChaptersForBook(1).first()

        // Should return chapters in ascending order by 'order' field
        assertEquals("Should return 3 chapters", 3, chapters.size)
        assertEquals("First chapter should be Chapter 1", "Chapter 1", chapters[0].title)
        assertEquals("Second chapter should be Chapter 2", "Chapter 2", chapters[1].title)
        assertEquals("Third chapter should be Chapter 3", "Chapter 3", chapters[2].title)
        assertEquals("First chapter order should be 1", 1, chapters[0].order)
        assertEquals("Second chapter order should be 2", 2, chapters[1].order)
        assertEquals("Third chapter order should be 3", 3, chapters[2].order)
    }

    /**
     * Test: Inserting multiple chapters should assign unique IDs
     */
    @Test
    fun insertMultipleChapters_assignsUniqueIds() = runBlocking {
        // Inserting multiple chapters
        val chapter1 = createTestChapter(title = "Chapter 1", order = 1)
        val chapter2 = createTestChapter(title = "Chapter 2", order = 2)
        val chapter3 = createTestChapter(title = "Chapter 3", order = 3)

        chapterDao.insertChapter(chapter1)
        chapterDao.insertChapter(chapter2)
        chapterDao.insertChapter(chapter3)

        // Getting all chapters
        val chapters = chapterDao.getChaptersForBook(1).first()

        // Each chapter should have a unique ID
        assertEquals("Should have 3 chapters", 3, chapters.size)
        val chapterIds = chapters.map { it.chapterId }
        assertEquals("Should have 3 unique IDs", 3, chapterIds.distinct().size)
        assertNotEquals("Chapter 1 and Chapter 2 should have different IDs",
            chapters[0].chapterId, chapters[1].chapterId)
        assertNotEquals("Chapter 1 and Chapter 3 should have different IDs",
            chapters[0].chapterId, chapters[2].chapterId)
    }

    /**
     * Test: getChaptersForBook should separate chapters by book ID
     */
    @Test
    fun getChaptersForBook_separatesChaptersByBookId() = runBlocking {
        // Inserting chapters for multiple books
        val book1Chapter1 = createTestChapter(bookId = 1, title = "Book 1 - Chapter 1", order = 1)
        val book1Chapter2 = createTestChapter(bookId = 1, title = "Book 1 - Chapter 2", order = 2)
        val book2Chapter1 = createTestChapter(bookId = 2, title = "Book 2 - Chapter 1", order = 1)
        val book2Chapter2 = createTestChapter(bookId = 2, title = "Book 2 - Chapter 2", order = 2)
        val book3Chapter1 = createTestChapter(bookId = 3, title = "Book 3 - Chapter 1", order = 1)

        chapterDao.insertChapter(book1Chapter1)
        chapterDao.insertChapter(book1Chapter2)
        chapterDao.insertChapter(book2Chapter1)
        chapterDao.insertChapter(book2Chapter2)
        chapterDao.insertChapter(book3Chapter1)

        // Getting chapters for each book
        val book1Chapters = chapterDao.getChaptersForBook(1).first()
        val book2Chapters = chapterDao.getChaptersForBook(2).first()
        val book3Chapters = chapterDao.getChaptersForBook(3).first()

        // Each book should only get its own chapters
        assertEquals("Book 1 should have 2 chapters", 2, book1Chapters.size)
        assertEquals("Book 2 should have 2 chapters", 2, book2Chapters.size)
        assertEquals("Book 3 should have 1 chapter", 1, book3Chapters.size)

        assertTrue("Book 1 should contain its chapters",
            book1Chapters.all { it.bookId == 1 })
        assertTrue("Book 2 should contain its chapters",
            book2Chapters.all { it.bookId == 2 })
        assertTrue("Book 3 should contain its chapters",
            book3Chapters.all { it.bookId == 3 })
    }

    /**
     * Test: Inserting a chapter should store all chapter fields
     */
    @Test
    fun insertChapter_storesAllChapterFields() = runBlocking {
        // Inserting a chapter with all fields specified
        val chapter = createTestChapter(
            bookId = 1,
            title = "Test Chapter",
            order = 5,
            url = "/storage/books/test/chapter5.html",
            lastReadingPositionX = 150f,
            lastReadingPositionY = 200f
        )

        chapterDao.insertChapter(chapter)

        // All fields should be stored correctly
        val chapters = chapterDao.getChaptersForBook(1).first()
        assertEquals("Should return 1 chapter", 1, chapters.size)

        val retrievedChapter = chapters[0]
        assertEquals("Book ID should match", 1, retrievedChapter.bookId)
        assertEquals("Title should match", "Test Chapter", retrievedChapter.title)
        assertEquals("Order should match", 5, retrievedChapter.order)
        assertEquals("URL should match", "/storage/books/test/chapter5.html", retrievedChapter.url)
        assertEquals("Last reading position X should match", 150f, retrievedChapter.lastReadingPositionX)
        assertEquals("Last reading position Y should match", 200f, retrievedChapter.lastReadingPositionY)
    }

    /**
     * Test: getChaptersForBook should maintain order with multiple books
     */
    @Test
    fun getChaptersForBook_maintainsOrderWithMultipleBooks() = runBlocking {
        // Inserting chapters for multiple books in mixed order
        val book1Chapter3 = createTestChapter(bookId = 1, title = "Book 1 - Ch 3", order = 3)
        val book2Chapter1 = createTestChapter(bookId = 2, title = "Book 2 - Ch 1", order = 1)
        val book1Chapter1 = createTestChapter(bookId = 1, title = "Book 1 - Ch 1", order = 1)
        val book1Chapter2 = createTestChapter(bookId = 1, title = "Book 1 - Ch 2", order = 2)
        val book2Chapter2 = createTestChapter(bookId = 2, title = "Book 2 - Ch 2", order = 2)

        chapterDao.insertChapter(book1Chapter3)
        chapterDao.insertChapter(book2Chapter1)
        chapterDao.insertChapter(book1Chapter1)
        chapterDao.insertChapter(book1Chapter2)
        chapterDao.insertChapter(book2Chapter2)

        // Getting chapters for book 1
        val book1Chapters = chapterDao.getChaptersForBook(1).first()

        // Should return chapters in correct order
        assertEquals("Should return 3 chapters for book 1", 3, book1Chapters.size)
        assertEquals("First chapter should be Ch 1", "Book 1 - Ch 1", book1Chapters[0].title)
        assertEquals("Second chapter should be Ch 2", "Book 1 - Ch 2", book1Chapters[1].title)
        assertEquals("Third chapter should be Ch 3", "Book 1 - Ch 3", book1Chapters[2].title)
    }

    /**
     * Test: updateLastReadingPosition should update reading position
     */
    @Test
    fun updateLastReadingPosition_updatesPosition() = runBlocking {
        // Insert a chapter
        val chapter = createTestChapter(
            chapterId = 0,
            bookId = 1,
            title = "Test Chapter",
            lastReadingPositionX = 0f,
            lastReadingPositionY = 0f
        )
        chapterDao.insertChapter(chapter)

        // Get the chapter ID (auto-generated)
        val insertedChapters = chapterDao.getChaptersForBook(1).first()
        val chapterId = insertedChapters[0].chapterId

        // Update reading position
        chapterDao.updateLastReadingPosition(chapterId, 150f, 200f)

        // Verify the position was updated
        val updatedChapter = chapterDao.getChapterById(chapterId).first()
        assertNotNull("Chapter should exist", updatedChapter)
        assertEquals("X position should be updated", 150f, updatedChapter?.lastReadingPositionX)
        assertEquals("Y position should be updated", 200f, updatedChapter?.lastReadingPositionY)
    }

    /**
     * Test: getChapterById should return chapter when found
     */
    @Test
    fun getChapterById_returnsChapter() = runBlocking {
        // Insert a chapter
        val chapter = createTestChapter(
            chapterId = 0,
            bookId = 1,
            title = "Test Chapter",
            order = 1
        )
        chapterDao.insertChapter(chapter)

        // Get the chapter ID (auto-generated)
        val insertedChapters = chapterDao.getChaptersForBook(1).first()
        val chapterId = insertedChapters[0].chapterId

        // Get chapter by ID
        val retrievedChapter = chapterDao.getChapterById(chapterId).first()

        // Should return the chapter
        assertNotNull("Chapter should be found", retrievedChapter)
        assertEquals("Chapter ID should match", chapterId, retrievedChapter?.chapterId)
        assertEquals("Title should match", "Test Chapter", retrievedChapter?.title)
    }

    /**
     * Test: getChapterById should return null when chapter not found
     */
    @Test
    fun getChapterById_returnsNullWhenNotFound() = runBlocking {
        // Get chapter with non-existent ID
        val retrievedChapter = chapterDao.getChapterById(999).first()

        // Should return null
        assertNull("Should return null for non-existent chapter", retrievedChapter)
    }

    /**
     * Test: getChapterByIdOnce should return chapter when found
     */
    @Test
    fun getChapterByIdOnce_returnsChapter() = runBlocking {
        // Insert a chapter
        val chapter = createTestChapter(
            chapterId = 0,
            bookId = 1,
            title = "Test Chapter",
            order = 1
        )
        chapterDao.insertChapter(chapter)

        // Get the chapter ID (auto-generated)
        val insertedChapters = chapterDao.getChaptersForBook(1).first()
        val chapterId = insertedChapters[0].chapterId

        // Get chapter by ID once
        val retrievedChapter = chapterDao.getChapterByIdOnce(chapterId)

        // Should return the chapter
        assertNotNull("Chapter should be found", retrievedChapter)
        assertEquals("Chapter ID should match", chapterId, retrievedChapter?.chapterId)
        assertEquals("Title should match", "Test Chapter", retrievedChapter?.title)
    }

    /**
     * Test: getChapterByIdOnce should return null when chapter not found
     */
    @Test
    fun getChapterByIdOnce_returnsNullWhenNotFound() = runBlocking {
        // Get chapter with non-existent ID
        val retrievedChapter = chapterDao.getChapterByIdOnce(999)

        // Should return null
        assertNull("Should return null for non-existent chapter", retrievedChapter)
    }
}
