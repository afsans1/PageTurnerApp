package com.example.mobile_dev_project.data

import androidx.lifecycle.ViewModel

/** A basic view model to store books
 * It has no parameters for simplicity, but some may be added later. **/
class BookViewModel : ViewModel() {
    var books = mutableListOf<Book>()

    fun addBook(newBook: Book){
        books.add(newBook)
    }
}