package com.example.mobile_dev_project.data

class BookRepository(private val bookDao: BookDao) {

    suspend fun insertBook(book: Book) {
        bookDao.insertBook(book)
    }

    suspend fun getAllBooks(): List<Book> {
        return bookDao.getAllBooks()
    }

    suspend fun getBookById(id: Int): Book? {
        return bookDao.getBookById(id)
    }
}