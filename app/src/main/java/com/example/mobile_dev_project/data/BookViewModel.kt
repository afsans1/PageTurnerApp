package com.example.mobile_dev_project.data

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_dev_project.R
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

/** A basic view model to store books
 * It has no parameters for simplicity, but some may be added later. **/
@HiltViewModel
class BookViewModel @Inject constructor(
    private val repository: BookRepository
    ) : ViewModel() {

    var books by mutableStateOf(listOf<Book>())
        private set

    private fun loadBooks() {
        viewModelScope.launch {
            books = repository.getAllBooks()
        }
    }

    init {
        loadBooks()
    }

    fun addBook(newBook: Book){
        viewModelScope.launch {
            repository.insertBook(newBook)
            loadBooks()
        }
    }

    var bookUrl by mutableStateOf("")
    fun changeBookUrl(newUrl: String){
        bookUrl = newUrl
    }
}