package com.example.mobile_dev_project.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BookRepository @Inject constructor(
    private val bookDao: BookDao
) {
    val allBooks: Flow<List<Book>> = bookDao.getAllBooks()

    suspend fun insertBook(book: Book): Long {
        return bookDao.insertBook(book)
    }

    suspend fun getAllBooks(): Flow<List<Book>> {
        return bookDao.getAllBooks()
    }

    fun getBookById(id: Int): Flow<Book?> {
        return bookDao.getBookById(id)
    }

    suspend fun updateLastAccessed(bookId: Int, lastAccessed: String) {
        bookDao.updateLastAccessed(bookId, lastAccessed)
    }

    suspend fun setLastChapterViewed(bookId: Int, chapterId: Int) {
        bookDao.updateLastChapterViewed(bookId, chapterId)
    }

    suspend fun getBookByIdOnce(id: Int): Book? {
        return bookDao.getBookByIdOnce(id)
    }

}