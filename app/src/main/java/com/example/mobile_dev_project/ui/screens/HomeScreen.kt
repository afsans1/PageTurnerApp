package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.navigation.AppScreen

data class Book(
    val title: String,
    val lastAccessed: String
)

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    val books = listOf(
        Book("Moby Dick", "Last Accessed: 2025/10/04"),
        Book("Frankenstein", "Last Accessed: 2025/09/30"),
        Book("Dracula", "Last Accessed: 2025/09/25")
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
//            Logo & Title
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
//                    TODO: Replace with string values later
                    text = "Page Turner App",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Image(
                    painter = painterResource(R.drawable.page_turner_logo),
                    contentDescription = "Logo for Page Turner App"
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .weight(1f),
                color = Color(0xFFEDE7F6),
                shape = RoundedCornerShape(15.dp),
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    books.forEach { book ->
                        BookRow(book = book, onClick = {
                            onNavigate(AppScreen.Search.route)
                        })
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Temporary Navigation Buttons
            Button(
                onClick = { onNavigate(AppScreen.DownloadBook.route) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Go to Download Book Screen")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onNavigate(AppScreen.Reading.route) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Go to Reading Screen")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onNavigate(AppScreen.Search.route) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Go to Search Screen")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onNavigate(AppScreen.TableOfContents.route) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Go to Table of Contents")
            }
        }
    }
}

@Composable
fun BookRow(book: Book, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = RoundedCornerShape(10.dp),
        color = Color.LightGray,
        onClick = onClick,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
//            TODO:Replace with book image later
            Text(text = book.title, style = MaterialTheme.typography.titleMedium)
            Text(text = book.lastAccessed, style = MaterialTheme.typography.labelSmall)
        }
    }
}
