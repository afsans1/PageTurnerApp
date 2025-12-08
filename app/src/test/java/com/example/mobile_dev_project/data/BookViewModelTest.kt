package com.example.mobile_dev_project.data

import android.util.Log
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.ExperimentalCoroutinesApi

/**
 * Unit tests for BookViewModel using fake repositories.
 *
 * References:
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-test-viewmodel
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-coroutines-android-studio
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-load-images
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-update-data-room
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BookViewModelTest {

    private lateinit var fakeBookRepository: BookRepository
    private lateinit var fakeChapterRepository: ChapterRepository
    private lateinit var bookViewModel: BookViewModel
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        // Set up test dispatcher for Main
        Dispatchers.setMain(testDispatcher)
        
        // Mock Android Log static methods
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.i(any(), any()) } returns 0
        every { Log.e(any(), any()) } returns 0
        
        // Create fake repositories
        fakeBookRepository = mockk<BookRepository>(relaxed = true)
        fakeChapterRepository = mockk<ChapterRepository>(relaxed = true)
        bookViewModel = BookViewModel(fakeBookRepository, fakeChapterRepository)
    }

    @After
    fun teardown() {
        // Reset Main dispatcher after tests
        Dispatchers.resetMain()
        
        // Unmock static Log
        unmockkStatic(Log::class)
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
        lastAccessed: String = "2024-01-01",
        lastChapterViewedId: Int? = null
    ): Book {
        return Book(
            id = id,
            title = title,
            author = author,
            url = url,
            coverUrl = coverUrl,
            localDirectoryPath = localDirectoryPath,
            dateCreated = dateCreated,
            lastAccessed = lastAccessed,
            lastChapterViewedId = lastChapterViewedId
        )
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
     * Test: ViewModel should initialize allBooks from repository
     */
    @Test
    fun allBooks_initializesFromRepository() = runTest(testDispatcher) {
        // Fake repository returns books
        val books = listOf(
            createTestBook(id = 1, title = "Book 1"),
            createTestBook(id = 2, title = "Book 2")
        )
        every { fakeBookRepository.allBooks } returns flowOf(books)

        // Create new ViewModel to trigger init block
        val viewModel = BookViewModel(fakeBookRepository, fakeChapterRepository)
        advanceUntilIdle()

        // allBooks should be initialized from repository
        val result = viewModel.allBooks.value
        assertEquals("Should have 2 books", 2, result.size)
        assertEquals("First book title should match", "Book 1", result[0].title)
        assertEquals("Second book title should match", "Book 2", result[1].title)
    }

    /**
     * Test: ViewModel should update allBooks when repository Flow emits
     */
    @Test
    fun allBooks_updatesWhenRepositoryFlowEmits() = runTest(testDispatcher) {
        // Fake repository with MutableStateFlow
        val booksFlow = MutableStateFlow<List<Book>>(emptyList())
        every { fakeBookRepository.allBooks } returns booksFlow

        // Create new ViewModel
        val viewModel = BookViewModel(fakeBookRepository, fakeChapterRepository)
        advanceUntilIdle()

        // Initially empty
        assertTrue("Should start with empty list", viewModel.allBooks.value.isEmpty())

        // Update repository flow
        val newBooks = listOf(createTestBook(id = 1, title = "New Book"))
        booksFlow.value = newBooks
        advanceUntilIdle()

        // ViewModel should update
        assertEquals("Should have 1 book", 1, viewModel.allBooks.value.size)
        assertEquals("Book title should match", "New Book", viewModel.allBooks.value[0].title)
    }

    /**
     * Test: ViewModel should delegate addBook to repository
     */
    @Test
    fun addBook_delegatesToRepository() = runTest(testDispatcher) {
        // A book to add
        val book = createTestBook(title = "1984")
        val expectedId = 1L
        coEvery { fakeBookRepository.insertBook(book) } returns expectedId

        // Adding book through ViewModel
        val result = bookViewModel.addBook(book)

        // Should delegate to repository and return ID
        assertEquals("Should return ID from repository", expectedId, result)
        coVerify(exactly = 1) { fakeBookRepository.insertBook(book) }
    }

    /**
     * Test: ViewModel should return ID from repository when adding book
     */
    @Test
    fun addBook_returnsIdFromRepository() = runTest(testDispatcher) {
        // A book and repository returns specific ID
        val book = createTestBook(title = "The Great Gatsby")
        val expectedId = 42L
        coEvery { fakeBookRepository.insertBook(any()) } returns expectedId

        // Adding through ViewModel
        val result = bookViewModel.addBook(book)

        // Should return ID from repository
        assertEquals("Should return ID from repository", expectedId, result)
    }

    /**
     * Test: ViewModel should delegate addChapters to chapter repository
     */
    @Test
    fun addChapters_delegatesToChapterRepository() = runTest(testDispatcher) {
        // Chapters to add
        val chapters = listOf(
            createTestChapter(chapterId = 1, title = "Chapter 1"),
            createTestChapter(chapterId = 2, title = "Chapter 2")
        )
        coEvery { fakeChapterRepository.insertChapter(any()) } returns Unit

        // Adding chapters through ViewModel
        bookViewModel.addChapters(chapters)
        advanceUntilIdle()

        // Should call repository for each chapter
        coVerify(exactly = 1) { fakeChapterRepository.insertChapter(chapters[0]) }
        coVerify(exactly = 1) { fakeChapterRepository.insertChapter(chapters[1]) }
    }

    /**
     * Test: ViewModel should insert all chapters when adding multiple chapters
     */
    @Test
    fun addChapters_insertsAllChapters() = runTest(testDispatcher) {
        // Multiple chapters
        val chapters = listOf(
            createTestChapter(chapterId = 1, title = "Chapter 1", order = 1),
            createTestChapter(chapterId = 2, title = "Chapter 2", order = 2),
            createTestChapter(chapterId = 3, title = "Chapter 3", order = 3)
        )
        coEvery { fakeChapterRepository.insertChapter(any()) } returns Unit

        // Adding through ViewModel
        bookViewModel.addChapters(chapters)
        advanceUntilIdle()

        // All chapters should be inserted
        coVerify(exactly = 3) { fakeChapterRepository.insertChapter(any()) }
    }

    /**
     * Test: ViewModel should handle empty list when adding chapters
     */
    @Test
    fun addChapters_handlesEmptyList() = runTest(testDispatcher) {
        // Empty list of chapters
        val chapters = emptyList<Chapter>()
        coEvery { fakeChapterRepository.insertChapter(any()) } returns Unit

        // Adding empty list through ViewModel
        bookViewModel.addChapters(chapters)
        advanceUntilIdle()

        // Should not call repository
        coVerify(exactly = 0) { fakeChapterRepository.insertChapter(any()) }
    }

    /**
     * Test: ViewModel should delegate updateLastAccessed to repository
     */
    @Test
    fun updateLastAccessed_delegatesToRepository() = runTest(testDispatcher) {
        // A book ID
        val bookId = 1
        coEvery { fakeBookRepository.updateLastAccessed(any(), any()) } returns Unit

        // Updating lastAccessed through ViewModel
        bookViewModel.updateLastAccessed(bookId)
        advanceUntilIdle()

        // Should call repository with bookId and timestamp
        coVerify(exactly = 1) { 
            fakeBookRepository.updateLastAccessed(bookId, any()) 
        }
    }

    /**
     * Test: ViewModel should set current timestamp when updating last accessed
     */
    @Test
    fun updateLastAccessed_setsCurrentTimestamp() = runTest(testDispatcher) {
        // A book ID
        val bookId = 42
        coEvery { fakeBookRepository.updateLastAccessed(any(), any()) } returns Unit

        // Updating through ViewModel
        bookViewModel.updateLastAccessed(bookId)
        advanceUntilIdle()

        // Should call with a timestamp string
        coVerify { 
            fakeBookRepository.updateLastAccessed(
                bookId, 
                match { it.isNotEmpty() }
            ) 
        }
    }

    /**
     * Test: ViewModel should update book URL when changed
     */
    @Test
    fun changeBookUrl_updatesBookUrl() = runTest(testDispatcher) {
        // Initial URL should be empty
        assertEquals("Initial URL should be empty", "", bookViewModel.bookUrl)

        // Changing URL
        val newUrl = "https://example.com/new-book.zip"
        bookViewModel.changeBookUrl(newUrl)

        // URL should be updated
        assertEquals("URL should be updated", newUrl, bookViewModel.bookUrl)
    }

    /**
     * Test: ViewModel should update book URL multiple times correctly
     */
    @Test
    fun changeBookUrl_updatesMultipleTimes() = runTest(testDispatcher) {
        // Changing URL multiple times
        bookViewModel.changeBookUrl("url1")
        assertEquals("First URL should match", "url1", bookViewModel.bookUrl)

        bookViewModel.changeBookUrl("url2")
        assertEquals("Second URL should match", "url2", bookViewModel.bookUrl)

        bookViewModel.changeBookUrl("url3")
        assertEquals("Third URL should match", "url3", bookViewModel.bookUrl)
    }

    /**
     * Test: selectBook should update selectedBookId state
     */
    @Test
    fun selectBook_updatesSelectedBookId() = runTest(testDispatcher) {
        assertNull("Should start with no selection", bookViewModel.selectedBookId.value)
        bookViewModel.selectBook(99)
        advanceUntilIdle()
        assertEquals("Selected book should update", 99, bookViewModel.selectedBookId.value)
    }

    /**
     * Test: clearSelectedBook should reset selection to null
     */
    @Test
    fun clearSelectedBook_resetsSelection() = runTest(testDispatcher) {
        bookViewModel.selectBook(5)
        advanceUntilIdle()
        bookViewModel.clearSelectedBook()
        advanceUntilIdle()
        assertNull("Selection should be cleared", bookViewModel.selectedBookId.value)
    }

    /**
     * Test: ViewModel should delegate getBookById to repository
     */
    @Test
    fun getBookById_delegatesToRepository() = runTest(testDispatcher) {
        // A book ID and repository returns a book
        val bookId = 1
        val book = createTestBook(id = bookId, title = "1984")
        every { fakeBookRepository.getBookById(bookId) } returns flowOf(book)

        // Getting book by ID through ViewModel
        val result = bookViewModel.getBookById(bookId).first()

        // Should return book from repository
        assertNotNull("Book should be found", result)
        assertEquals("Book ID should match", bookId, result?.id)
        assertEquals("Book title should match", "1984", result?.title)
    }

    /**
     * Test: ViewModel should return null when repository returns null
     */
    @Test
    fun getBookById_returnsNullWhenRepositoryReturnsNull() = runTest(testDispatcher) {
        // A non-existent book ID
        val bookId = 999
        every { fakeBookRepository.getBookById(bookId) } returns flowOf(null)

        // Getting book by ID through ViewModel
        val result = bookViewModel.getBookById(bookId).first()

        // Should return null
        assertNull("Should return null for non-existent book", result)
    }

    /**
     * Test: ViewModel should return Flow from repository when getting book by ID
     */
    @Test
    fun getBookById_returnsFlowFromRepository() = runTest(testDispatcher) {
        // A book ID
        val bookId = 1
        val book = createTestBook(id = bookId)
        every { fakeBookRepository.getBookById(bookId) } returns flowOf(book)

        // Getting Flow from ViewModel
        val flow = bookViewModel.getBookById(bookId)

        // Should return the Flow from repository
        val result = flow.first()
        assertEquals("Should return book from repository", book, result)
    }
}

