package com.example.mobile_dev_project.ui.screens

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Dialog shown when navigation occurs without a required book/chapters selection.
 */
@Composable
fun MissingSelectionDialog(
    message: String,
    onNavigateHome: () -> Unit,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text("Need a book") },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onNavigateHome) {
                Text("Go to Home")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

