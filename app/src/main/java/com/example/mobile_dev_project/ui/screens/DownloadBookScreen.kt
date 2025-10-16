package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.ui.navigation.AppScreen

@Composable
fun DownloadBookScreen(bookViewModel: BookViewModel, onNavigate: (String) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("DownloadSurface"),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .testTag("DownloadColumn"),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HeaderSection()

            HorizontalDivider(modifier = Modifier.height(32.dp))

            BookUrlInput(bookViewModel)

            OutputLog()

            Button (
                onClick = { /** use view model to download book **/ }
            ){
                Text(
                    text= "Download Book",
                    fontWeight = FontWeight.Bold)
            }
            Icon(
                painter = painterResource(R.drawable.outline_x_circle_24),
                contentDescription = "exit icon",
                modifier = Modifier
                    .size(40.dp)
                    .clickable{onNavigate(AppScreen.Home.route)}
                    .testTag("exitButton")
            )
        }
    }
}

/**
 * Composable that displays app name and logo
 */
@Composable
fun HeaderSection(){
    Row (
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .testTag("DownloadHeaderRow"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween

    ) {
        Text(
            modifier = Modifier.testTag("DownloadHeaderText"),
            text = stringResource(R.string.title),
            style = MaterialTheme.typography.headlineSmall
        )
        Image(
            modifier = Modifier.testTag("DownloadHeaderImage"),
            painter = painterResource(R.drawable.page_turner_logo),
            contentDescription = stringResource(R.string.title)
        )

    }
}

/**
 * Composable that displays a text label as well as a text field for the user to input a book url.
 */
@Composable
fun BookUrlInput(bookViewModel: BookViewModel){
    Text(
        text = stringResource(R.string.download_text),
        fontWeight = FontWeight.Bold)


    val onBookUrlChange = { newUrl :String -> bookViewModel.changeBookUrl(newUrl)}

    OutlinedTextField(
        value = bookViewModel.bookUrl,
        onValueChange = onBookUrlChange,
        shape = RoundedCornerShape(15.dp),
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(0.9f)
            .testTag("UrlTextField")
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
            .testTag("OutputLogSurface")
            .verticalScroll(rememberScrollState()),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(15.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Text(
            modifier = Modifier
                .padding(15.dp),
            text= stringResource(R.string.output_log),
            fontWeight = FontWeight.Bold
        )
    }
}