package com.example.mobile_dev_project.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Insert
    suspend fun insertBook(book: Book): Long // Returns the inserted row ID (Room uses Long for row IDs)

    @Update
    suspend fun updateBook(book: Book)

    @Query("UPDATE book SET lastAccessed = :lastAccessed WHERE id = :bookId")
    suspend fun updateLastAccessed(bookId: Int, lastAccessed: String)

    @Query("UPDATE book SET lastChapterViewedId = :chapterId WHERE id = :bookId")
    suspend fun updateLastChapterViewed(bookId: Int, chapterId: Int?)

    @Query("SELECT * FROM book")
    fun getAllBooks(): Flow<List<Book>>

    @Query("SELECT * FROM book WHERE id = :id")
    fun getBookById(id: Int): Flow<Book?>

    @Query("UPDATE book SET lastChapterViewedId = :chapterId WHERE id = :bookId")
    suspend fun updateLastChapterViewed(bookId: Int, chapterId: Int)


}
