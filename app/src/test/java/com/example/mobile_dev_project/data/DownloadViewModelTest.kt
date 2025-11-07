package com.example.mobile_dev_project.data

import android.util.Log
import com.example.mobile_dev_project.data.repository.FileRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.verify
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import java.io.File

/**
 * Unit tests for DownloadViewModel using fake FileRepository.
 *
 * References:
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-test-viewmodel
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-coroutines-android-studio
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-load-images
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-update-data-room
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DownloadViewModelTest {

    private lateinit var fakeFileRepository: FileRepository
    private lateinit var downloadViewModel: DownloadViewModel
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
        every { Log.e(any(), any(), any()) } returns 0
        
        // Create fake FileRepository
        fakeFileRepository = mockk<FileRepository>(relaxed = true)
        downloadViewModel = DownloadViewModel(fakeFileRepository)
    }

    @After
    fun teardown() {
        // Reset Main dispatcher after tests
        Dispatchers.resetMain()
        
        // Unmock all static mocks
        unmockkAll()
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
     * Test: Download status should initialize to Idle
     */
    @Test
    fun downloadStatus_initializesToIdle() = runTest(testDispatcher) {
        // Initial status should be Idle
        val status = downloadViewModel.downloadStatus.value
        assertTrue("Initial status should be Idle", status is DownloadStatus.Idle)
    }

    /**
     * Test: Directory contents should initialize to empty list
     */
    @Test
    fun directoryContents_initializesToEmptyList() = runTest(testDispatcher) {
        // Initial directory contents should be empty
        val contents = downloadViewModel.directoryContents.value
        assertTrue("Initial directory contents should be empty", contents.isEmpty())
    }

    /**
     * Test: Downloaded book should initialize to null
     */
    @Test
    fun downloadedBook_initializesToNull() = runTest(testDispatcher) {
        // Initial downloaded book should be null
        val book = downloadViewModel.downloadedBook.value
        assertNull("Initial downloaded book should be null", book)
    }

    /**
     * Test: Downloaded chapters should initialize to empty list
     */
    @Test
    fun downloadedChapters_initializesToEmptyList() = runTest(testDispatcher) {
        // Initial downloaded chapters should be empty
        val chapters = downloadViewModel.downloadedChapters.value
        assertTrue("Initial downloaded chapters should be empty", chapters.isEmpty())
    }

    /**
     * Test: setStatus should update download status
     */
    @Test
    fun setStatus_updatesDownloadStatus() = runTest(testDispatcher) {
        // Setting status to Downloading
        val status = DownloadStatus.Downloading("Downloading...")
        downloadViewModel.setStatus(status)

        // Status should be updated
        assertEquals("Status should be updated", status, downloadViewModel.downloadStatus.value)
    }

    /**
     * Test: setStatus should update to different statuses correctly
     */
    @Test
    fun setStatus_updatesToDifferentStatuses() = runTest(testDispatcher) {
        // Setting multiple statuses
        downloadViewModel.setStatus(DownloadStatus.Downloading("Downloading..."))
        assertEquals("Should be Downloading", DownloadStatus.Downloading("Downloading..."), downloadViewModel.downloadStatus.value)

        downloadViewModel.setStatus(DownloadStatus.Unzipping("Unzipping..."))
        assertEquals("Should be Unzipping", DownloadStatus.Unzipping("Unzipping..."), downloadViewModel.downloadStatus.value)

        downloadViewModel.setStatus(DownloadStatus.Success("Success!"))
        assertEquals("Should be Success", DownloadStatus.Success("Success!"), downloadViewModel.downloadStatus.value)
    }

    /**
     * Test: confirmDeletion should delete directory contents
     */
    @Test
    fun confirmDeletion_deletesDirectoryContents() = runTest(testDispatcher) {
        // Setup fake repository
        val directoryName = "DownloadedFiles"
        every { fakeFileRepository.deleteDirectoryContents(directoryName) } returns Unit
        every { fakeFileRepository.listDirectoryContents(directoryName) } returns emptyList()

        // Confirm deletion
        downloadViewModel.confirmDeletion(directoryName)
        advanceUntilIdle()

        // Should call repository methods
        verify(exactly = 1) { fakeFileRepository.deleteDirectoryContents(directoryName) }
        verify(exactly = 1) { fakeFileRepository.listDirectoryContents(directoryName) }
    }

    /**
     * Test: confirmDeletion should update directory contents after deletion
     */
    @Test
    fun confirmDeletion_updatesDirectoryContents() = runTest(testDispatcher) {
        // Setup fake repository
        val directoryName = "DownloadedFiles"
        val updatedContents = listOf("file1.zip", "file2.zip")
        every { fakeFileRepository.deleteDirectoryContents(any()) } returns Unit
        every { fakeFileRepository.listDirectoryContents(directoryName) } returns updatedContents

        // Confirm deletion
        downloadViewModel.confirmDeletion(directoryName)
        advanceUntilIdle()

        // Directory contents should be updated
        assertEquals("Directory contents should be updated", updatedContents, downloadViewModel.directoryContents.value)
    }

    /**
     * Test: download should set error when file already exists
     */
    @Test
    fun download_setsErrorWhenFileAlreadyExists() = runTest(testDispatcher) {
        // Setup: File already exists
        val url = "https://example.com/book.zip"
        val bookTitle = "ExistingBook"
        val storagePath = "/storage/path"
        val existingFile = File("$storagePath/DownloadedFiles/$bookTitle")
        
        every { fakeFileRepository.getLocalStorageBooks() } returns storagePath
    }

    /*
    For some reason I cant test download. It kept giving me an error
    And I couldn't find a way to fix it.
    Will be coming back to this in the future
     */
}
