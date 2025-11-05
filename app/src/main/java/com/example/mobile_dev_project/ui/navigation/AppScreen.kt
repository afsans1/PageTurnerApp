package com.example.mobile_dev_project.ui.navigation

sealed class AppScreen(val route: String) {
    object Home : AppScreen("home")
    object DownloadBook : AppScreen("download_book")
    //how to navigate with arguments
    object Reading : AppScreen("reading/{bookId}") {
        fun createRoute(bookId: Int): String = "reading/$bookId"
    }
    object Search : AppScreen("search")
    object TableOfContents : AppScreen("table_of_contents/{bookId}") {
        fun createRoute(bookId: Int) = "table_of_contents/$bookId"
    }

}