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

    @Test
    fun getChaptersForBook_delegatesToDao() = runBlocking {
        // Fake DAO returns a list of chapters
        val chapters = listOf(
            createTestChapter(chapterId = 1, bookId = 1, title = "Chapter 1", order = 1),
            createTestChapter(chapterId = 2, bookId = 1, title = "Chapter 2", order = 2)
        )
        val bookId = 1
        coEvery { fakeChapterDao.getChaptersForBook(bookId) } returns chapters

        // Getting chapters through repository
        val result = chapterRepository.getChaptersForBook(bookId)

        // Repository should return the list from DAO
        assertEquals("Should return 2 chapters", 2, result.size)
        assertEquals("First chapter title should match", "Chapter 1", result[0].title)
        assertEquals("Second chapter title should match", "Chapter 2", result[1].title)
        coVerify(exactly = 1) { fakeChapterDao.getChaptersForBook(bookId) }
    }

    @Test
    fun getChaptersForBook_returnsEmptyListWhenDaoReturnsEmpty() = runBlocking {
        // Fake DAO returns empty list
        val bookId = 999
        coEvery { fakeChapterDao.getChaptersForBook(bookId) } returns emptyList()

        // Getting chapters through repository
        val result = chapterRepository.getChaptersForBook(bookId)

        // Should return empty list
        assertTrue("Should return empty list", result.isEmpty())
        coVerify { fakeChapterDao.getChaptersForBook(bookId) }
    }

    @Test
    fun getChaptersForBook_callsDaoWithCorrectBookId() = runBlocking {
        // Specific book ID
        val bookId = 42
        val chapters = listOf(createTestChapter(bookId = bookId))
        coEvery { fakeChapterDao.getChaptersForBook(any()) } returns chapters

        // Getting chapters through repository
        val result = chapterRepository.getChaptersForBook(bookId)

        // DAO should be called with correct book ID
        coVerify { fakeChapterDao.getChaptersForBook(bookId) }
        assertEquals("Should return chapters for correct book", bookId, result[0].bookId)
    }

    @Test
    fun getChaptersForBook_returnsChaptersInCorrectOrder() = runBlocking {
        // Fake DAO returns chapters (should be ordered by DAO)
        val chapters = listOf(
            createTestChapter(chapterId = 1, bookId = 1, title = "Chapter 1", order = 1),
            createTestChapter(chapterId = 2, bookId = 1, title = "Chapter 2", order = 2),
            createTestChapter(chapterId = 3, bookId = 1, title = "Chapter 3", order = 3)
        )
        val bookId = 1
        coEvery { fakeChapterDao.getChaptersForBook(bookId) } returns chapters

        // Getting chapters through repository
        val result = chapterRepository.getChaptersForBook(bookId)

        // Should return chapters in order
        assertEquals("Should return 3 chapters", 3, result.size)
        assertEquals("First chapter order should be 1", 1, result[0].order)
        assertEquals("Second chapter order should be 2", 2, result[1].order)
        assertEquals("Third chapter order should be 3", 3, result[2].order)
    }

    // For 100% coverage
    @Test
    fun repository_methods_useCorrectDaoMethods() = runBlocking {
        // Various test data
        val chapter = createTestChapter()
        val bookId = 1
        val chapters = listOf(chapter)

        // Setup fake DAO responses
        coEvery { fakeChapterDao.insertChapter(any()) } returns Unit
        coEvery { fakeChapterDao.getChaptersForBook(any()) } returns chapters

        // Calling all repository methods
        chapterRepository.insertChapter(chapter)
        chapterRepository.getChaptersForBook(bookId)

        // All DAO methods should be called
        coVerify { fakeChapterDao.insertChapter(chapter) }
        coVerify { fakeChapterDao.getChaptersForBook(bookId) }
    }

    @Test
    fun insertChapter_preservesAllChapterFields() = runBlocking {
        // A chapter with all fields specified
        val chapter = createTestChapter(
            bookId = 1,
            title = "Test Chapter",
            order = 5,
            url = "/storage/books/test/chapter5.html",
            lastReadingPosition = "150"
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
                            it.lastReadingPosition == "150"
                }
            )
        }
    }
}
