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
import org.robolectric.annotation.Config

/**
 * Unit tests for BookDao using in-memory database.
 *
 * References:
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-update-data-room
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-coroutines-android-studio
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class BookDaoTest {

    private lateinit var database: BookRoomDatabase
    private lateinit var bookDao: BookDao

    @Before
    fun setup() {
        // Create an in-memory database for testing
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            BookRoomDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        bookDao = database.bookDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    /**
     * Helper function to create a test book
     */
    private fun createTestBook(
        id: Int = 0,
        title: String = "Test Book",
        author: String = "Test Author",
        url: String = "https://example.com/book.zip",
        coverUrl: String = "/path/to/cover.jpg",
        localDirectoryPath: String = "/path/to/book",
        dateCreated: String = "2024-01-01",
        lastAccessed: String = "2024-01-01"
    ): Book {
        return Book(
            id = id,
            title = title,
            author = author,
            url = url,
            coverUrl = coverUrl,
            localDirectoryPath = localDirectoryPath,
            dateCreated = dateCreated,
            lastAccessed = lastAccessed
        )
    }

    @Test
    fun insertBook_returnsGeneratedId() = runBlocking {
        // Given: A new book
        val book = createTestBook(id = 0) // id = 0 for auto-generate

        // When: Inserting the book
        val insertedId = bookDao.insertBook(book)

        // Then: The returned ID should be greater than 0 (auto-generated)
        assertTrue("Inserted ID should be greater than 0", insertedId > 0)
    }
}