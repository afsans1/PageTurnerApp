package com.example.mobile_dev_project.ui.navigation

sealed class AppScreen(val route: String) {
    object Home : AppScreen("home")
    object DownloadBook : AppScreen("download_book")
    object Reading : AppScreen("reading")
    object Search : AppScreen("search")
    object TableOfContents : AppScreen("table_of_contents")
}