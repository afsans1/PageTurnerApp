package com.example.mobile_dev_project.data

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_dev_project.data.repository.FileRepository
import com.example.mobile_dev_project.data.utils.ParseUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import com.example.mobile_dev_project.data.utils.UnzipUtils

class DownloadViewModel(
    private val repository: FileRepository,
//    private val bookRepository: BookRepository
    ) : ViewModel() {

    // Using StateFlow instead of LiveData
    private val _directoryContents = MutableStateFlow<List<String>>(emptyList())
    val directoryContents: StateFlow<List<String>> = _directoryContents

    private val _downloadedBook = MutableStateFlow<Book?>(null)
    val downloadedBook = _downloadedBook

    private val _downloadedChapters = MutableStateFlow<List<Chapter>>(emptyList())
    val downloadedChapters = _downloadedChapters

    // Function to set up file download
    fun download(url: String, bookTitle: String? = null) {
        var title = bookTitle

        viewModelScope.launch(Dispatchers.IO) {
            val fileName = url.substringAfterLast("/")

            if (title === null) {
                title = fileName.removeSuffix(".zip")
            }

            val file = repository.createFile("DownloadedFiles", fileName)

            // Return if the file already exists
            if (File("${repository.getLocalStorageBooks()}/DownloadedFiles/$title").exists()){
                Log.d("DownloadViewModel", "$title download skipped - already in storage")
                return@launch
            }

            if (repository.downloadFile(url, file)) {
                updateDirectoryContents("DownloadedFiles")
                Log.i("DownloadViewModel", "Downloaded $url")

                // Create output directory using title (extracted from filename if bookTitle was null)
                var outputDir = File("${repository.getLocalStorageBooks()}/DownloadedFiles", title!!)
                outputDir.mkdirs()

                unzipFolders(file, outputDir)


            } else {
                Log.e("DownloadViewModel", "Failed to download file: ${url} - ${title}")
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
    }

    fun unzipFolders(file: File, outputDir: File){
        // Unzip the file to the output Directory
        Log.i("DownloadViewModel", "Unzipping to ${outputDir.absolutePath}")
        UnzipUtils.unzip(file, outputDir.absolutePath)

        // delete the zip file
        file.delete()

        // parse the file
        outputDir.listFiles()?.forEach { outputFile ->
            if (outputFile.extension == "html"){
                // Set the value of the mutable state flow vars
                downloadedChapters.value = ParseUtils.parseFile(outputFile, outputDir.absolutePath)
                downloadedBook.value = ParseUtils.getBookInfo(outputFile, outputDir.absolutePath)
            }
        }


    }

    fun confirmDeletion(directoryName: String) {
        repository.deleteDirectoryContents(directoryName)
        updateDirectoryContents(directoryName)
    }
}