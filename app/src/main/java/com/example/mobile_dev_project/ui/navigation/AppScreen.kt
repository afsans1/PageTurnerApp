package com.example.mobile_dev_project.ui.navigation

sealed class AppScreen(val route: String) {
    object Home : AppScreen("home")
    object DownloadBook : AppScreen("download_book")
    //how to navigate with arguments
    object Reading : AppScreen("reading/{bookTitle}") {
        fun createRoute(bookTitle: String): String = "reading/$bookTitle"
    }
    object Search : AppScreen("search")
    object TableOfContents : AppScreen("table_of_contents")
}