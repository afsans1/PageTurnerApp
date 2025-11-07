package com.example.mobile_dev_project.data

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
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
     * Test: Repository should delegate insertChapter to DAO
     */
    @Test
    fun insertChapter_delegatesToDao() = runBlocking {
        // A chapter to insert
        val chapter = createTestChapter()
        coEvery { fakeChapterDao.insertChapter(chapter) } returns Unit

        // Inserting the chapter through repository
        chapterRepository.insertChapter(chapter)

        // Repository should delegate to DAO
        coVerify(exactly = 1) { fakeChapterDao.insertChapter(chapter) }
    }

    /**
     * Test: Repository should call DAO with correct chapter when inserting
     */
    @Test
    fun insertChapter_callsDaoWithCorrectChapter() = runBlocking {
        // A chapter with specific data
        val chapter = createTestChapter(
            bookId = 1,
            title = "Introduction",
            order = 1
        )
        coEvery { fakeChapterDao.insertChapter(any()) } returns Unit

        // Inserting through repository
        chapterRepository.insertChapter(chapter)

        // DAO should be called with the correct chapter
        coVerify { fakeChapterDao.insertChapter(chapter) }
    }

    /**
     * Test: Repository should delegate getChaptersForBook to DAO
     */
    @Test
    fun getChaptersForBook_delegatesToDao() = runBlocking {
        // Fake DAO returns a Flow of chapters
        val chapters = listOf(
            createTestChapter(chapterId = 1, bookId = 1, title = "Chapter 1", order = 1),
            createTestChapter(chapterId = 2, bookId = 1, title = "Chapter 2", order = 2)
        )
        val bookId = 1
        coEvery { fakeChapterDao.getChaptersForBook(bookId) } returns flowOf(chapters)

        // Getting chapters through repository (returns Flow)
        val result = chapterRepository.getChaptersForBook(bookId).first()

        // Repository should return the list from DAO
        assertEquals("Should return 2 chapters", 2, result.size)
        assertEquals("First chapter title should match", "Chapter 1", result[0].title)
        assertEquals("Second chapter title should match", "Chapter 2", result[1].title)
        coVerify(exactly = 1) { fakeChapterDao.getChaptersForBook(bookId) }
    }

    /**
     * Test: Repository should return empty list when DAO returns empty
     */
    @Test
    fun getChaptersForBook_returnsEmptyListWhenDaoReturnsEmpty() = runBlocking {
        // Fake DAO returns empty Flow
        val bookId = 999
        coEvery { fakeChapterDao.getChaptersForBook(bookId) } returns flowOf(emptyList())

        // Getting chapters through repository (returns Flow)
        val result = chapterRepository.getChaptersForBook(bookId).first()

        // Should return empty list
        assertTrue("Should return empty list", result.isEmpty())
        coVerify { fakeChapterDao.getChaptersForBook(bookId) }
    }

    /**
     * Test: Repository should call DAO with correct book ID
     */
    @Test
    fun getChaptersForBook_callsDaoWithCorrectBookId() = runBlocking {
        // Specific book ID
        val bookId = 42
        val chapters = listOf(createTestChapter(bookId = bookId))
        coEvery { fakeChapterDao.getChaptersForBook(any()) } returns flowOf(chapters)

        // Getting chapters through repository (returns Flow)
        val result = chapterRepository.getChaptersForBook(bookId).first()

        // DAO should be called with correct book ID
        coVerify { fakeChapterDao.getChaptersForBook(bookId) }
        assertEquals("Should return chapters for correct book", bookId, result[0].bookId)
    }

    /**
     * Test: Repository should return chapters in correct order
     */
    @Test
    fun getChaptersForBook_returnsChaptersInCorrectOrder() = runBlocking {
        // Fake DAO returns chapters (should be ordered by DAO)
        val chapters = listOf(
            createTestChapter(chapterId = 1, bookId = 1, title = "Chapter 1", order = 1),
            createTestChapter(chapterId = 2, bookId = 1, title = "Chapter 2", order = 2),
            createTestChapter(chapterId = 3, bookId = 1, title = "Chapter 3", order = 3)
        )
        val bookId = 1
        coEvery { fakeChapterDao.getChaptersForBook(bookId) } returns flowOf(chapters)

        // Getting chapters through repository (returns Flow)
        val result = chapterRepository.getChaptersForBook(bookId).first()

        // Should return chapters in order
        assertEquals("Should return 3 chapters", 3, result.size)
        assertEquals("First chapter order should be 1", 1, result[0].order)
        assertEquals("Second chapter order should be 2", 2, result[1].order)
        assertEquals("Third chapter order should be 3", 3, result[2].order)
    }

    /**
     * Test: Repository methods should use correct DAO methods
     */
    @Test
    fun repository_methods_useCorrectDaoMethods() = runBlocking {
        // Various test data
        val chapter = createTestChapter()
        val bookId = 1
        val chapters = listOf(chapter)
        val chapterId = 1

        // Setup fake DAO responses
        coEvery { fakeChapterDao.insertChapter(any()) } returns Unit
        coEvery { fakeChapterDao.getChaptersForBook(any()) } returns flowOf(chapters)
        coEvery { fakeChapterDao.getChapterById(any()) } returns flowOf(chapter)
        coEvery { fakeChapterDao.updateLastReadingPosition(any(), any(), any()) } returns Unit
        coEvery { fakeChapterDao.getChapterByIdOnce(any()) } returns chapter

        // Calling all repository methods
        chapterRepository.insertChapter(chapter)
        chapterRepository.getChaptersForBook(bookId).first()
        chapterRepository.getChapterById(chapterId).first()
        chapterRepository.saveChapterScrollPosition(chapterId, 100f, 200f)
        chapterRepository.getChapterByIdOnce(chapterId)

        // All DAO methods should be called
        coVerify { fakeChapterDao.insertChapter(chapter) }
        coVerify { fakeChapterDao.getChaptersForBook(bookId) }
        coVerify { fakeChapterDao.getChapterById(chapterId) }
        coVerify { fakeChapterDao.updateLastReadingPosition(chapterId, 100f, 200f) }
        coVerify { fakeChapterDao.getChapterByIdOnce(chapterId) }
    }

    /**
     * Test: Repository should preserve all chapter fields when inserting
     */
    @Test
    fun insertChapter_preservesAllChapterFields() = runBlocking {
        // A chapter with all fields specified
        val chapter = createTestChapter(
            bookId = 1,
            title = "Test Chapter",
            order = 5,
            url = "/storage/books/test/chapter5.html",
            lastReadingPositionX = 150f,
            lastReadingPositionY = 200f
        )
        coEvery { fakeChapterDao.insertChapter(any()) } returns Unit

        // Inserting through repository
        chapterRepository.insertChapter(chapter)

        // DAO should receive chapter with all fields
        coVerify {
            fakeChapterDao.insertChapter(
                match {
                    it.bookId == 1 &&
                            it.title == "Test Chapter" &&
                            it.order == 5 &&
                            it.url == "/storage/books/test/chapter5.html" &&
                            it.lastReadingPositionX == 150f &&
                            it.lastReadingPositionY == 200f
                }
            )
        }
    }

    /**
     * Test: Repository should delegate getChapterById to DAO
     */
    @Test
    fun getChapterById_delegatesToDao() = runBlocking {
        // A chapter and chapter ID
        val chapterId = 1
        val chapter = createTestChapter(chapterId = chapterId, title = "Test Chapter")
        coEvery { fakeChapterDao.getChapterById(chapterId) } returns flowOf(chapter)

        // Getting chapter by ID through repository
        val result = chapterRepository.getChapterById(chapterId).first()

        // Should return chapter from DAO
        assertNotNull("Chapter should be found", result)
        assertEquals("Chapter ID should match", chapterId, result?.chapterId)
        assertEquals("Title should match", "Test Chapter", result?.title)
        coVerify(exactly = 1) { fakeChapterDao.getChapterById(chapterId) }
    }

    /**
     * Test: Repository should return null when DAO returns null
     */
    @Test
    fun getChapterById_returnsNullWhenDaoReturnsNull() = runBlocking {
        // Non-existent chapter ID
        val chapterId = 999
        coEvery { fakeChapterDao.getChapterById(chapterId) } returns flowOf(null)

        // Getting chapter by ID through repository
        val result = chapterRepository.getChapterById(chapterId).first()

        // Should return null
        assertNull("Should return null for non-existent chapter", result)
        coVerify(exactly = 1) { fakeChapterDao.getChapterById(chapterId) }
    }

    /**
     * Test: Repository should delegate saveChapterScrollPosition to DAO
     */
    @Test
    fun saveChapterScrollPosition_delegatesToDao() = runBlocking {
        // Chapter ID and position
        val chapterId = 1
        val x = 150f
        val y = 200f
        coEvery { fakeChapterDao.updateLastReadingPosition(chapterId, x, y) } returns Unit

        // Saving scroll position through repository
        chapterRepository.saveChapterScrollPosition(chapterId, x, y)

        // Should call DAO with correct parameters
        coVerify(exactly = 1) { fakeChapterDao.updateLastReadingPosition(chapterId, x, y) }
    }

    /**
     * Test: Repository should delegate getChapterByIdOnce to DAO
     */
    @Test
    fun getChapterByIdOnce_delegatesToDao() = runBlocking {
        // A chapter and chapter ID
        val chapterId = 1
        val chapter = createTestChapter(chapterId = chapterId, title = "Test Chapter")
        coEvery { fakeChapterDao.getChapterByIdOnce(chapterId) } returns chapter

        // Getting chapter by ID once through repository
        val result = chapterRepository.getChapterByIdOnce(chapterId)

        // Should return chapter from DAO
        assertNotNull("Chapter should be found", result)
        assertEquals("Chapter ID should match", chapterId, result?.chapterId)
        assertEquals("Title should match", "Test Chapter", result?.title)
        coVerify(exactly = 1) { fakeChapterDao.getChapterByIdOnce(chapterId) }
    }

    /**
     * Test: Repository should return null when DAO returns null for getChapterByIdOnce
     */
    @Test
    fun getChapterByIdOnce_returnsNullWhenDaoReturnsNull() = runBlocking {
        // Non-existent chapter ID
        val chapterId = 999
        coEvery { fakeChapterDao.getChapterByIdOnce(chapterId) } returns null

        // Getting chapter by ID once through repository
        val result = chapterRepository.getChapterByIdOnce(chapterId)

        // Should return null
        assertNull("Should return null for non-existent chapter", result)
        coVerify(exactly = 1) { fakeChapterDao.getChapterByIdOnce(chapterId) }
    }
}
