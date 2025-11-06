package com.example.mobile_dev_project.data

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.data.utils.ParseUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import com.example.mobile_dev_project.data.utils.UnzipUtils

sealed class DownloadStatus {
    object Idle : DownloadStatus()
    data class Downloading(val message: String) : DownloadStatus()
    data class Unzipping(val message: String) : DownloadStatus()
    data class Parsing(val message: String) : DownloadStatus()
    data class Saving(val message: String) : DownloadStatus()
    data class Success(val message: String) : DownloadStatus()
    data class Error(val message: String) : DownloadStatus()
}

class DownloadViewModel(
    private val repository: FileRepository
    ) : ViewModel() {

    // Using StateFlow instead of LiveData
    private val _directoryContents = MutableStateFlow<List<String>>(emptyList())
    val directoryContents: StateFlow<List<String>> = _directoryContents

    private val _downloadedBook = MutableStateFlow<Book?>(null)
    val downloadedBook = _downloadedBook

    private val _downloadedChapters = MutableStateFlow<List<Chapter>>(emptyList())
    val downloadedChapters = _downloadedChapters

    private val _downloadStatus = MutableStateFlow<DownloadStatus>(DownloadStatus.Idle)
    val downloadStatus: StateFlow<DownloadStatus> = _downloadStatus.asStateFlow()

    // Function to set up file download
    fun download(url: String, bookTitle: String? = null) {
        var title = bookTitle

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val fileName = url.substringAfterLast("/")

                if (title === null) {
                    title = fileName.removeSuffix(".zip")
                }

                // Check if file already exists
                if (File("${repository.getLocalStorageBooks()}/DownloadedFiles/$title").exists()){
                    _downloadStatus.value = DownloadStatus.Error("Book '$title' already exists in storage")
                    Log.d("DownloadViewModel", "$title download skipped - already in storage")
                    return@launch
                }

                val file = repository.createFile("DownloadedFiles", fileName)

                // Start downloading
                _downloadStatus.value = DownloadStatus.Downloading("Downloading $fileName...")
                Log.i("DownloadViewModel", "Starting download: $url")

                if (repository.downloadFile(url, file)) {
                    updateDirectoryContents("DownloadedFiles")
                    Log.i("DownloadViewModel", "Downloaded $url")

                    // Create output directory using title (extracted from filename if bookTitle was null)
                    var outputDir = File("${repository.getLocalStorageBooks()}/DownloadedFiles", title!!)
                    outputDir.mkdirs()

                    unzipFolders(file, outputDir, title, url)

                } else {
                    _downloadStatus.value = DownloadStatus.Error("Failed to download file: $fileName")
                    Log.e("DownloadViewModel", "Failed to download file: ${url} - ${title}")
                }
            } catch (e: Exception) {
                _downloadStatus.value = DownloadStatus.Error("Error: ${e.message}")
                Log.e("DownloadViewModel", "Download error", e)
            }
        }
    }

    private fun updateDirectoryContents(directoryName: String) {
        val contents = repository.listDirectoryContents(directoryName)
        _directoryContents.value = contents
    }

    fun clearDownload(){
        // reset downloadedBook and downloadChapter
        downloadedBook.value = null
        downloadedChapters.value = emptyList()
        _downloadStatus.value = DownloadStatus.Idle
    }

    fun setStatus(status: DownloadStatus) {
        _downloadStatus.value = status
    }

    private fun unzipFolders(file: File, outputDir: File, title: String, downloadUrl: String){
        try {
            // Unzip the file to the output Directory
            _downloadStatus.value = DownloadStatus.Unzipping("Unzipping $title...")
            Log.i("DownloadViewModel", "Unzipping to ${outputDir.absolutePath}")
            UnzipUtils.unzip(file, outputDir.absolutePath)


            // delete the zip file
            file.delete()

            // Parse the file
            _downloadStatus.value = DownloadStatus.Parsing("Parsing book content...")
            val allChapters = mutableListOf<Chapter>()
            outputDir.listFiles()?.forEach { outputFile ->
                if (outputFile.extension == "html") {
                    val chapters = ParseUtils.parseFile(outputFile, outputDir.absolutePath)
                    allChapters.addAll(chapters)
                    if (downloadedBook.value == null) {
                        downloadedBook.value = ParseUtils.getBookInfo(outputFile, outputDir.absolutePath, downloadUrl)
                    }
                }

            }
            downloadedChapters.value = allChapters


            // Indicate that parsing is complete and saving will happen in the UI
            _downloadStatus.value = DownloadStatus.Saving("Saving to database...")
            Log.i("DownloadViewModel", "Parsing complete for $title")
        } catch (e: Exception) {
            _downloadStatus.value = DownloadStatus.Error("Error processing file: ${e.message}")
            Log.e("DownloadViewModel", "Unzip/Parse error", e)
        }
    }

    fun confirmDeletion(directoryName: String) {
        repository.deleteDirectoryContents(directoryName)
        updateDirectoryContents(directoryName)
    }
}