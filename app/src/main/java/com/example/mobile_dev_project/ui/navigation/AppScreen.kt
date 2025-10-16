package com.example.mobile_dev_project.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.List
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AppScreen(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Home : AppScreen("home", "Home", Icons.Default.Home)
    object DownloadBook : AppScreen("download_book", "Download", Icons.Default.FileDownload)
    object Reading : AppScreen("reading", "Read", Icons.Default.Book)
    object Search : AppScreen("search", "Search", Icons.Default.Search)
    object TableOfContents : AppScreen("table_of_contents", "Contents",
        Icons.AutoMirrored.Filled.List
    )
}