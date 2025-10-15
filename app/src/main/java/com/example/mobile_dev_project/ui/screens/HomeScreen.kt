package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.ui.navigation.AppScreen

data class Book(
    val title: String,
    val lastAccessed: String
)

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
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
            Text(
                text = "Home Screen",
                style = MaterialTheme.typography.headlineLarge
            )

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