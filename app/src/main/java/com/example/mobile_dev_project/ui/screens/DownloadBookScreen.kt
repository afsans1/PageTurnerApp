package com.example.mobile_dev_project.ui.screens

import android.util.Log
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.data.DownloadViewModel
import com.example.mobile_dev_project.ui.navigation.AppScreen
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DownloadBookScreen(bookViewModel: BookViewModel, onNavigate: (String) -> Unit, downloadViewModel: DownloadViewModel) {
    // Observe downloaded book and chapters, then save to database
    LaunchedEffect(Unit) {
        downloadViewModel.downloadedBook.collectLatest { downloadedBook ->
            downloadedBook?.let { book ->
                val chapters = downloadViewModel.downloadedChapters.value
                if (chapters.isNotEmpty()) {
                    // Save book to database
                    Log.i("DownloadBookScreen", "Adding book to database: ${book.title} - ${book.author} - ${book.url}")
                    bookViewModel.addBook(book)

                    // Save chapters to database
                    Log.i("DownloadBookScreen", "Adding ${chapters.size} chapters to database")
                    bookViewModel.addChapters(chapters)

                    // Clear so that there are no duplicates added
                    downloadViewModel.clearDownload()
                }
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("DownloadSurface"),
        tonalElevation = dimensionResource(R.dimen.padding_4)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(R.dimen.padding_20))
                .testTag("DownloadColumn"),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HeaderSection()

            HorizontalDivider(modifier = Modifier.height(dimensionResource(R.dimen.padding_32)))

            BookUrlInput(bookViewModel)

            OutputLog()

            Button (
                onClick = {
                    val url = bookViewModel.bookUrl
                    if (url.isNotBlank()) {
                        // Pass null for bookTitle - it will be extracted from the parsed HTML content
                        // The folder name will be extracted from the filename (without .zip extension)
                        downloadViewModel.download(url, null)
                    }
                }
            ){
                Text(
                    text= "Download Book",
                    fontWeight = FontWeight.Bold)
            }
            Icon(
                painter = painterResource(R.drawable.outline_x_circle_24),
                contentDescription = "exit icon",
                modifier = Modifier
                    .size(dimensionResource(R.dimen.padding_40))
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
        shape = RoundedCornerShape(dimensionResource(R.dimen.padding_16)),
        modifier = Modifier
            .padding(dimensionResource(R.dimen.padding_16))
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
            .padding(dimensionResource(R.dimen.padding_16))
            .fillMaxWidth(0.9f)
            .height(dimensionResource(R.dimen.padding_100))
            .testTag("OutputLogSurface")
            .verticalScroll(rememberScrollState()),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(dimensionResource(R.dimen.padding_16)),
        border = BorderStroke(dimensionResource(R.dimen.padding_1), MaterialTheme.colorScheme.outline)
    ) {
        Text(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_16)),
            text= stringResource(R.string.output_log),
            fontWeight = FontWeight.Bold
        )
    }
}