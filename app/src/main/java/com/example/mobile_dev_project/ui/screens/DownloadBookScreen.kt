package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R

@Composable
fun DownloadBookScreen() {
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
            HeaderSection()

            HorizontalDivider(modifier = Modifier.height(32.dp))

            BookUrlInput()

            OutputLog()

            Button (
                onClick = { /** use view model to download book **/ }
            ){
                Text(
                    text= "Download Book",
                    fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Composable that displays app name and logo
 */
@Composable
fun HeaderSection(){
    Row (
        modifier = Modifier.fillMaxWidth(0.9f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween

    ) {
        Text(
            text = "Page Turner App",
            style = MaterialTheme.typography.headlineSmall
        )
        Image(
            painter = painterResource(R.drawable.page_turner_logo),
            contentDescription = "Logo for Page Turner App"
        )

    }
}

/**
 * Composable that displays a text label as well as a text field for the user to input a book url.
 */
@Composable
fun BookUrlInput(){
    Text(
        text = "Enter a url for a HTML-formatted book:",
        fontWeight = FontWeight.Bold)

    // This state variable should be moved to the View Model
    var bookUrl by rememberSaveable { mutableStateOf("") }
    val onBookUrlChange = { newUrl :String -> bookUrl = newUrl}

    OutlinedTextField(
        value = bookUrl,
        onValueChange = onBookUrlChange,
        shape = RoundedCornerShape(15.dp),
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(0.9f)
    )
}

/**
 * Composable that displays an output log displaying information about the url's download process
 */
@Composable
fun OutputLog(){
    Surface (
        modifier = Modifier
            .padding(15.dp)
            .fillMaxWidth(0.9f)
            .height(120.dp)
            .verticalScroll(rememberScrollState()),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(15.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Text(
            modifier = Modifier.padding(15.dp),
            text="Error/Output Log",
            fontWeight = FontWeight.Bold
        )
    }
}