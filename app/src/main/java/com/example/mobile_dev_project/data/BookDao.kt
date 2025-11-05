package com.example.mobile_dev_project.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Insert
    suspend fun insertBook(book: Book): Long // Returns the inserted row ID (Room uses Long for row IDs)

    @Query("SELECT * FROM book")
    fun getAllBooks(): Flow<List<Book>>

    @Query("SELECT * FROM book where id = :id")
    suspend fun getBookById(id :Int): Book?
}
