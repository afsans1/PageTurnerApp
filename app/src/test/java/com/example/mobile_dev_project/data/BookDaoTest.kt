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
 * Unit tests for BookDao using in-memory database.
 *
 * References:
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-update-data-room
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-coroutines-android-studio
 */
@RunWith(RobolectricTestRunner::class)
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

    /**
    *  Test: Inserting a book should return its id
    */
    @Test
    fun insertBook_returnsGeneratedId() = runBlocking {
        val book = createTestBook(id = 0) // id = 0 for auto-generate

        // Inserting the book
        val insertedId = bookDao.insertBook(book)

        // The returned ID should be greater than 0 (auto-generated)
        assertTrue("Inserted ID should be greater than 0", insertedId > 0)
    }

    /**
     * Test: Inserted book should be in the database
     */
    @Test
    fun insertBook_storesBookInDatabase() = runBlocking {
        val book = createTestBook(
            title = "The Great Gatsby",
            author = "F. Scott Fitzgerald"
        )

        // Inserting the book
        val insertedId = bookDao.insertBook(book)

        // The book should be retrievable from the database
        val retrievedBook = bookDao.getBookById(insertedId.toInt()).first()
        assertNotNull("Book should be found in database", retrievedBook)
        assertEquals("Title should match", "The Great Gatsby", retrievedBook?.title)
        assertEquals("Author should match", "F. Scott Fitzgerald", retrievedBook?.author)
    }

    /**
     * Test: GetAllBooks should return all books
     */
    @Test
    fun getAllBooks_returnsAllBooks() = runBlocking {
        val book1 = createTestBook(title = "Book 1", author = "Author 1")
        val book2 = createTestBook(title = "Book 2", author = "Author 2")
        val book3 = createTestBook(title = "Book 3", author = "Author 3")

        bookDao.insertBook(book1)
        bookDao.insertBook(book2)
        bookDao.insertBook(book3)

        // Getting all books
        val allBooks = bookDao.getAllBooks().first()

        // All books should be returned
        assertEquals("Should return 3 books", 3, allBooks.size)
        assertTrue("Should contain Book 1", allBooks.any { it.title == "Book 1" })
        assertTrue("Should contain Book 2", allBooks.any { it.title == "Book 2" })
        assertTrue("Should contain Book 3", allBooks.any { it.title == "Book 3" })
    }

    /**
     * Test: GetAllBooks should return an empty list when theres no books
     */
    @Test
    fun getAllBooks_returnsEmptyListWhenNoBooks() = runBlocking {
        val allBooks = bookDao.getAllBooks().first()

        assertTrue("Should return empty list", allBooks.isEmpty())
    }

    /**
     * Test: GetBookById should return correct book
     */
    @Test
    fun getBookById_returnsCorrectBook() = runBlocking {
        val book = createTestBook(
            title = "1984",
            author = "George Orwell",
            url = "https://example.com/1984.zip"
        )
        val insertedId = bookDao.insertBook(book)

        // Getting book by ID
        val retrievedBook = bookDao.getBookById(insertedId.toInt()).first()

        // The correct book should be returned
        assertNotNull("Book should be found", retrievedBook)
        assertEquals("ID should match", insertedId.toInt(), retrievedBook?.id)
        assertEquals("Title should match", "1984", retrievedBook?.title)
        assertEquals("Author should match", "George Orwell", retrievedBook?.author)
        assertEquals("URL should match", "https://example.com/1984.zip", retrievedBook?.url)
    }

    /**
     * Test: GetBookById should return nothing if the book doesn't exist
     */
    @Test
    fun getBookById_returnsNullForNonExistentBook() = runBlocking {
        val retrievedBook = bookDao.getBookById(999).first()

        // Should return null
        assertNull("Should return null for non-existent book", retrievedBook)
    }

    /**
     * Test: Update book should update the existing book
     */
    @Test
    fun updateBook_updatesExistingBook() = runBlocking {
        val originalBook = createTestBook(
            title = "Original Title",
            author = "Original Author"
        )
        val insertedId = bookDao.insertBook(originalBook)

        // Updating the book
        val updatedBook = createTestBook(
            id = insertedId.toInt(),
            title = "Updated Title",
            author = "Updated Author",
            url = originalBook.url,
            coverUrl = originalBook.coverUrl,
            localDirectoryPath = originalBook.localDirectoryPath,
            dateCreated = originalBook.dateCreated,
            lastAccessed = originalBook.lastAccessed
        )
        bookDao.updateBook(updatedBook)

        // The book should be updated in the database
        val retrievedBook = bookDao.getBookById(insertedId.toInt()).first()
        assertNotNull("Book should still exist", retrievedBook)
        assertEquals("Title should be updated", "Updated Title", retrievedBook?.title)
        assertEquals("Author should be updated", "Updated Author", retrievedBook?.author)
    }

    /**
     * Test: UpdateLastAccessed should update the timestamp
     */
    @Test
    fun updateLastAccessed_updatesTimestamp() = runBlocking {
        val book = createTestBook(
            title = "Test Book",
            lastAccessed = "2024-01-01"
        )
        val insertedId = bookDao.insertBook(book)

        // Updating the lastAccessed timestamp
        val newTimestamp = "2024-12-31"
        bookDao.updateLastAccessed(insertedId.toInt(), newTimestamp)

        // The lastAccessed field should be updated
        val retrievedBook = bookDao.getBookById(insertedId.toInt()).first()
        assertNotNull("Book should exist", retrievedBook)
        assertEquals("lastAccessed should be updated", newTimestamp, retrievedBook?.lastAccessed)
    }

    /**
     * Test: Inserting multiple books should function normally
     */
    @Test
    fun insertMultipleBooks_assignsUniqueIds() = runBlocking {
        val book1 = createTestBook(title = "Book 1")
        val book2 = createTestBook(title = "Book 2")
        val book3 = createTestBook(title = "Book 3")

        // Inserting all books
        val id1 = bookDao.insertBook(book1)
        val id2 = bookDao.insertBook(book2)
        val id3 = bookDao.insertBook(book3)

        // Each book should have a unique ID
        assertNotEquals("Book 1 and Book 2 should have different IDs", id1, id2)
        assertNotEquals("Book 1 and Book 3 should have different IDs", id1, id3)
        assertNotEquals("Book 2 and Book 3 should have different IDs", id2, id3)

        // All books should be retrievable
        val allBooks = bookDao.getAllBooks().first()
        assertEquals("Should have 3 books", 3, allBooks.size)
    }
}