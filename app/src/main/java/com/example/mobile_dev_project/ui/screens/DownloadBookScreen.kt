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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import com.example.mobile_dev_project.data.Chapter
import com.example.mobile_dev_project.data.DownloadViewModel
import com.example.mobile_dev_project.data.DownloadStatus
import com.example.mobile_dev_project.ui.navigation.AppScreen
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DownloadBookScreen(bookViewModel: BookViewModel, onNavigate: (String) -> Unit, downloadViewModel: DownloadViewModel) {
    val downloadStatus by downloadViewModel.downloadStatus.collectAsState()
    
    // Track the last saved book URL to prevent duplicate saves
    var lastSavedBookUrl by remember { mutableStateOf<String?>(null) }
    
    // Observe downloaded book and chapters, then save to database
    LaunchedEffect(Unit) {
        downloadViewModel.downloadedBook.collectLatest { downloadedBook ->
            downloadedBook?.let { book ->
                // Only save if this is a different book than the last one we saved
                if (book.url != lastSavedBookUrl) {
                    val chapters = downloadViewModel.downloadedChapters.value
                    if (chapters.isNotEmpty()) {
                        // Mark this book as saved to prevent duplicate saves
                        lastSavedBookUrl = book.url
                        
                        // Save book to database first to get the book ID
                        Log.i("DownloadBookScreen", "Adding book to database: ${book.title} - ${book.author} - ${book.url}")
                        val bookId = bookViewModel.addBook(book)

                    // Update chapters with the book ID and save to database
                    // Convert Long to Int for bookId (Room row IDs are Long, but we store as Int)
                    val bookIdInt = bookId.toInt()
                    Log.i("DownloadBookScreen", "Adding ${chapters.size} chapters to database for book ID: $bookIdInt")
                    val chaptersWithBookId = chapters.map { chapter ->
                        Chapter(
                            chapterId = chapter.chapterId,
                            bookId = bookIdInt,
                            title = chapter.title,
                            order = chapter.order,
                            url = chapter.url,
                            lastReadingPositionX = chapter.lastReadingPositionX,
                            lastReadingPositionY = chapter.lastReadingPositionY
                        )
                    }
                    bookViewModel.addChapters(chaptersWithBookId)

                    // Update status to success
                    downloadViewModel.setStatus(DownloadStatus.Success("Book '${book.title}' downloaded successfully!"))

                    // Clear after a delay so user can see success message
                    kotlinx.coroutines.delay(5000)
                    downloadViewModel.clearDownload()
                    }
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

            OutputLog(downloadStatus)

            val isDownloading = downloadStatus !is DownloadStatus.Idle && 
                                 downloadStatus !is DownloadStatus.Success && 
                                 downloadStatus !is DownloadStatus.Error

            Button (
                onClick = {
                    val url = bookViewModel.bookUrl
                    if (url.isNotBlank()) {
                        // Reset saved book tracking when starting a new download
                        lastSavedBookUrl = null
                        // Pass null for bookTitle - it will be extracted from the parsed HTML content
                        // The folder name will be extracted from the filename (without .zip extension)
                        downloadViewModel.download(url, null)
                    }
                },
                enabled = !isDownloading && bookViewModel.bookUrl.isNotBlank()
            ){
                if (isDownloading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(dimensionResource(R.dimen.padding_16)),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_8)))
                }
                Text(
                    text= if (isDownloading) stringResource(R.string.downloading) else stringResource(
                        R.string.download_book
                    ),
                    fontWeight = FontWeight.Bold)
            }
            Icon(
                painter = painterResource(R.drawable.outline_x_circle_24),
                contentDescription = "exit icon",
                modifier = Modifier
                    .size(dimensionResource(R.dimen.padding_40))
                    .clickable { onNavigate(AppScreen.Home.route) }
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
fun OutputLog(downloadStatus: DownloadStatus){
    val statusMessage = when (downloadStatus) {
        is DownloadStatus.Idle -> stringResource(R.string.output_log)
        is DownloadStatus.Downloading -> downloadStatus.message
        is DownloadStatus.Unzipping -> downloadStatus.message
        is DownloadStatus.Parsing -> downloadStatus.message
        is DownloadStatus.Saving -> downloadStatus.message
        is DownloadStatus.Success -> downloadStatus.message
        is DownloadStatus.Error -> downloadStatus.message
    }

    val showLoading = downloadStatus is DownloadStatus.Downloading || 
                     downloadStatus is DownloadStatus.Unzipping || 
                     downloadStatus is DownloadStatus.Parsing ||
                     downloadStatus is DownloadStatus.Saving

    val isError = downloadStatus is DownloadStatus.Error
    val isSuccess = downloadStatus is DownloadStatus.Success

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(R.dimen.padding_16)),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (showLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.padding_40))
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_8)))
            }
            
            Text(
                text = statusMessage,
                fontWeight = FontWeight.Bold,
                color = when {
                    isError -> MaterialTheme.colorScheme.error
                    isSuccess -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}