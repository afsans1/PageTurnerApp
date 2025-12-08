package com.example.mobile_dev_project.data

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


/** A basic view model to store books
 * It has no parameters for simplicity, but some may be added later. **/
@HiltViewModel
class BookViewModel @Inject constructor(
    private val repository: BookRepository,
    private val chapterRepository: ChapterRepository
    ) : ViewModel() {
        private val _allBooks = MutableStateFlow<List<Book>>(emptyList())
        val allBooks: StateFlow<List<Book>> = _allBooks.asStateFlow()

        // Track currently selected book for navigation purposes
        private val _selectedBookId = MutableStateFlow<Int?>(null)
        val selectedBookId: StateFlow<Int?> = _selectedBookId.asStateFlow()
        //added to use them in reading screen
        val bookRepositoryPublic: BookRepository
            get() = repository

        val chapterRepositoryPublic: ChapterRepository
            get() = chapterRepository

    init {
        viewModelScope.launch {
            repository.allBooks.collect { allBooks ->
                _allBooks.value = allBooks
            }
        }
    }

    suspend fun addBook(newBook: Book): Long {
        return repository.insertBook(newBook)
    }

    fun addChapters(chapters: List<Chapter>) {
        viewModelScope.launch {
            chapters.forEach { chapter ->
                Log.d("InsertChapters", "Inserting chapter '${chapter.title}' for bookId: ${chapter.bookId}")
                chapterRepository.insertChapter(chapter)
            }
        }
    }

    fun updateLastAccessed(bookId: Int) {
        viewModelScope.launch {
            val currentTime = java.util.Date().toString()
            repository.updateLastAccessed(bookId, currentTime)
        }
        selectBook(bookId)
    }

    var bookUrl by mutableStateOf("")
    fun changeBookUrl(newUrl: String){
        bookUrl = newUrl
    }

    fun getBookById(id: Int): Flow<Book?> {
        return repository.getBookById(id)
    }

    fun getChaptersForBook(bookId: Int): Flow<List<Chapter>> {
        return chapterRepository.getChaptersForBook(bookId)
    }

    fun getChapterById(id: Int): Flow<Chapter?> {
        return chapterRepository.getChapterById(id)
    }

    fun selectBook(bookId: Int) {
        _selectedBookId.value = bookId
    }

    fun clearSelectedBook() {
        _selectedBookId.value = null
    }
}