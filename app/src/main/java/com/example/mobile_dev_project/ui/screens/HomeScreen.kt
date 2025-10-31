package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.Book
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.ui.navigation.AppScreen
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import com.example.mobile_dev_project.ui.theme.primaryLight
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringArrayResource
import com.example.mobile_dev_project.data.DownloadViewModel
import com.example.mobile_dev_project.data.Parsing.JaneEyreParsing
import com.example.mobile_dev_project.data.Parsing.JaneEyreParsing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.util.Log



@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    downloadViewModel: DownloadViewModel = viewModel(),
    viewModel: BookViewModel = viewModel(),
    widthSizeClass: WindowWidthSizeClass
) {
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(Unit){
        coroutineScope.launch(Dispatchers.IO) {
            val janeEyreParser = JaneEyreParsing()
            janeEyreParser.seperateChapters();
            janeEyreParser.chapterList.forEach { chapter ->
                Log.d("JaneEyreParser","Title: ${chapter.title}")
                Log.d("JaneEyreParser","Content Preview: ${chapter.content.take(200)}")
                Log.d("JaneEyreParser", "------")
            }
        }
    }


    val books = viewModel.books

    val bookUrls = stringArrayResource(com.example.mobile_dev_project.R.array.books)
    bookUrls.forEach { url ->
        downloadViewModel.setupDownload(url)
    }

    val columns = when (widthSizeClass) {
        WindowWidthSizeClass.Compact -> 1
        else -> 2
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(
                        min = dimensionResource(id = R.dimen.height_header_min),
                        max = dimensionResource(id = R.dimen.height_header_max))
                    .background(primaryLight)
                    .padding(
                        top = dimensionResource(id = R.dimen.padding_24),
                        bottom = dimensionResource(id = R.dimen.padding_16)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.title),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("AppTitle")
                    )
                }
                Image(
                    painter = painterResource(R.drawable.page_turner_logo),
                    contentDescription = stringResource(R.string.logo_desc),
                    modifier = Modifier
                        .padding(end = dimensionResource(id = R.dimen.padding_16))
                        .testTag("LogoImage")
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_32)))

            // Responsive Bookshelf Grid
            Surface (
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .weight(1f)
                    .testTag("BookshelfGrid"),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_25)),
                tonalElevation = 2.dp
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(id = R.dimen.spacer_12)),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(id = R.dimen.spacer_12)
                    ),
                    horizontalArrangement = Arrangement.spacedBy(
                        dimensionResource(id = R.dimen.spacer_12)
                    )
                ) {
                    items(books) { book ->
                        BookRow(book = book) {
                            onNavigate(AppScreen.Search.route)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_32)))

            Button(
                onClick = { onNavigate(AppScreen.DownloadBook.route) },
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .testTag("AddBookButton")
            ) {
                Text(stringResource(R.string.add_book))
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacer_32)))
        }
    }
}

@Composable
fun BookRow(book: Book, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_25)),
        color = MaterialTheme.colorScheme.secondaryContainer,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(id = R.dimen.padding_12)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_8)))
                Image(
                    painter = painterResource(R.drawable.bookplaceholder),
                    contentDescription = "Book Cover",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(id = R.dimen.image_height_200))
                )
            }

            Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.spacer_12)))

            Box(
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    // TODO: Add real field when it is properly implemented
                    text = "Last Accessed: N/A",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    MobileDevProjectTheme {
        HomeScreen(
            onNavigate = {},
            widthSizeClass = WindowWidthSizeClass.Compact)
    }
}