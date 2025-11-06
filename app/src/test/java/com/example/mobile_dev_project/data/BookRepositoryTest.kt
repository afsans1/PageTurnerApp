package com.example.mobile_dev_project.data

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for BookRepository using fake/mocked BookDao.
 *
 * References:
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-test-viewmodel
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-coroutines-android-studio
 */
class BookRepositoryTest {

    private lateinit var fakeBookDao: BookDao
    private lateinit var bookRepository: BookRepository

    @Before
    fun setup() {
        // Create a fake/mocked BookDao
        fakeBookDao = mockk<BookDao>(relaxed = true)
        bookRepository = BookRepository(fakeBookDao)
    }

    /**
     * Helper function to create a test book
     */
    private fun createTestBook(
        id: Int = 1,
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
    fun insertBook_delegatesToDao() = runBlocking {
        // A book to insert and fake DAO returns an ID
        val book = createTestBook()
        val expectedId = 1L
        // Mockk Testing
        coEvery { fakeBookDao.insertBook(book) } returns expectedId

        // Inserting the book through repository
        val result = bookRepository.insertBook(book)

        // Repository should delegate to DAO and return the ID
        assertEquals("Should return the ID from DAO", expectedId, result)
        // Mockk testing
        coVerify(exactly = 1) { fakeBookDao.insertBook(book) }
    }
}