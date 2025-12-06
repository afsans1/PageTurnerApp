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

    /**
     * Test: Repository should delegate insertBook to DAO
     */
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

    /**
     * Test: Repository should return ID from DAO when inserting book
     */
    @Test
    fun insertBook_returnsIdFromDao() = runBlocking {
        // A book and DAO returns a specific ID
        val book = createTestBook(title = "1984")
        val expectedId = 42L
        coEvery { fakeBookDao.insertBook(any()) } returns expectedId

        // Inserting through repository
        val result = bookRepository.insertBook(book)

        // Should return the ID from DAO
        assertEquals("Should return ID from DAO", expectedId, result)
    }

    /**
     * Test: Repository should delegate getAllBooks to DAO
     */
    @Test
    fun getAllBooks_delegatesToDao() = runBlocking {
        val books = listOf(
            createTestBook(id = 1, title = "Book 1"),
            createTestBook(id = 2, title = "Book 2")
        )
        every { fakeBookDao.getAllBooks() } returns flowOf(books)

        // Getting all books through repository
        val result = bookRepository.getAllBooks().first()

        // Repository should return the Flow from DAO
        assertEquals("Should return 2 books", 2, result.size)
        assertEquals("First book title should match", "Book 1", result[0].title)
        assertEquals("Second book title should match", "Book 2", result[1].title)
    }

    /**
     * Test: Repository should return empty list when DAO returns empty
     */
    @Test
    fun getAllBooks_returnsEmptyListWhenDaoReturnsEmpty() = runBlocking {
        every { fakeBookDao.getAllBooks() } returns flowOf(emptyList())

        // When: Getting all books through repository
        val result = bookRepository.getAllBooks().first()

        // Then: Should return empty list
        assertTrue("Should return empty list", result.isEmpty())
    }

    /**
     * Test: Repository should delegate getBookById to DAO
     */
    @Test
    fun getBookById_delegatesToDao() = runBlocking {
        val bookId = 1
        val book = createTestBook(id = bookId, title = "1984")
        every { fakeBookDao.getBookById(bookId) } returns flowOf(book)

        // Getting book by ID through repository
        val result = bookRepository.getBookById(bookId).first()

        // Repository should return the book from DAO
        assertNotNull("Book should be found", result)
        assertEquals("Book ID should match", bookId, result?.id)
        assertEquals("Book title should match", "1984", result?.title)
    }

    /**
     * Test: Repository should return null when DAO returns null
     */
    @Test
    fun getBookById_returnsNullWhenDaoReturnsNull() = runBlocking {
        val bookId = 999
        every { fakeBookDao.getBookById(bookId) } returns flowOf(null)

        // Getting book by ID through repository
        val result = bookRepository.getBookById(bookId).first()

        // Should return null
        assertNull("Should return null for non-existent book", result)
    }

    /**
     * Test: Repository should delegate updateLastAccessed to DAO
     */
    @Test
    fun updateLastAccessed_delegatesToDao() = runBlocking {
        val bookId = 1
        val timestamp = "2024-12-31"
        coEvery { fakeBookDao.updateLastAccessed(bookId, timestamp) } returns Unit

        // Updating lastAccessed through repository
        bookRepository.updateLastAccessed(bookId, timestamp)

        // Repository should delegate to DAO
        coVerify(exactly = 1) { fakeBookDao.updateLastAccessed(bookId, timestamp) }
    }

    /**
     * Test: Repository should call DAO with correct parameters for updateLastAccessed
     */
    @Test
    fun updateLastAccessed_callsDaoWithCorrectParameters() = runBlocking {
        val bookId = 42
        val timestamp = "2024-06-15"
        coEvery { fakeBookDao.updateLastAccessed(any(), any()) } returns Unit

        // Updating through repository
        bookRepository.updateLastAccessed(bookId, timestamp)

        // DAO should be called with correct parameters
        coVerify { fakeBookDao.updateLastAccessed(bookId, timestamp) }
    }
}