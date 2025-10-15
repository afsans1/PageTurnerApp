package com.example.mobile_dev_project.data

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/** A basic view model to store books
 * It has no parameters for simplicity, but some may be added later. **/
class BookViewModel : ViewModel() {
    var books = mutableListOf<Book>()
    var bookUrl by mutableStateOf("")

    fun addBook(newBook: Book){
        books.add(newBook)
    }

    fun changeBookUrl(newUrl: String){
        bookUrl = newUrl
    }
}