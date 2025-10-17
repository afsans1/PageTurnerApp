package com.example.mobile_dev_project.data

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mobile_dev_project.R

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

    init {
        books.addAll(
            listOf(
                Book(1, "Moby Dick", R.drawable.bookplaceholder, "<html>...</html>"),
                Book(2, "Frankenstein", R.drawable.bookplaceholder, "<html>...</html>"),
                Book(3, "Dracula", R.drawable.bookplaceholder, "<html>...</html>"),
                Book(4, "Pride and Prejudice", R.drawable.bookplaceholder, "<html>...</html>"),
                Book(5, "Sherlock Holmes", R.drawable.bookplaceholder, "<html>...</html>"),
                Book(6, "War and Peace", R.drawable.bookplaceholder, "<html>...</html>"),
                Book(7, "The Odyssey", R.drawable.bookplaceholder, "<html>...</html>"),
                Book(8, "Jane Eyre", R.drawable.bookplaceholder, "<html>...</html>")
            )
        )
    }
}