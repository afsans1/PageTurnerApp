package com.example.mobile_dev_project.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController

@Composable
fun DrawerNavigationContent(navController: NavHostController) {
    Column {
        TextButton(onClick = { navController.navigate("home") }) {
            Text("Home")
        }
        // Add more navigation destinations later
    }
}
