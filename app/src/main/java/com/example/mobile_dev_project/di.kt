package com.example.mobile_dev_project

import android.content.Context
import androidx.room.Room
import com.example.mobile_dev_project.data.BookRoomDatabase
import com.example.mobile_dev_project.data.BookDao
import com.example.mobile_dev_project.data.BookRepository
import com.example.mobile_dev_project.data.ChapterDao
import com.example.mobile_dev_project.data.ChapterRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

//    @Provides
//    @Singleton
//    fun provideDatabase(appContext: Context): AppDatabase {
//        return Room.databaseBuilder(
//            appContext,
//            AppDatabase::class.java,
//            "book_database"
//        ).build()
//    }
    @Provides
    @Singleton
    fun provideBookRoomDatabase(@ApplicationContext context: Context):
            BookRoomDatabase {
        return BookRoomDatabase.getInstance(context)
    }

    @Provides
    fun provideBookDao(database: BookRoomDatabase): BookDao = database.bookDao()

    @Provides
    fun provideBookRepository(bookDao: BookDao): BookRepository = BookRepository(bookDao)

    @Provides
    fun provideChapterDao(database: BookRoomDatabase): ChapterDao = database.chapterDao()

    @Provides
    fun provideChapterRepository(chapterDao: ChapterDao): ChapterRepository = ChapterRepository(chapterDao)
}
