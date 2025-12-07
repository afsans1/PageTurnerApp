package com.example.mobile_dev_project.ui.navigation

sealed class AppScreen(val route: String) {
    object Home : AppScreen("home")
    object DownloadBook : AppScreen("download_book")
    object Reading : AppScreen("reading/{chapterId}") {
        fun createRoute(chapterId: Int) = "reading/$chapterId"
    }
    object Search : AppScreen("search/{chapterId}") {
        fun createRoute(chapterId: Int) = "search/$chapterId"
    }
    object TableOfContents : AppScreen("table_of_contents/{bookId}") {
        fun createRoute(bookId: Int) = "table_of_contents/$bookId"
    }
    object ReadingSearch : AppScreen("reading_search/{chapterId}/{matchIndex}") {
        fun createRoute(chapterId: Int, matchIndex: Int) = "reading_search/$chapterId/$matchIndex"
    }


}