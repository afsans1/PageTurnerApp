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
import androidx.compose.ui.platform.testTag

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: BookViewModel = viewModel(),
    widthSizeClass: WindowWidthSizeClass
) {
    val books = viewModel.books

    val columns = when (widthSizeClass) {
        WindowWidthSizeClass.Expanded -> 2
        WindowWidthSizeClass.Medium -> 2
        else -> 1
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
                    .heightIn(min = 56.dp, max = 100.dp)
                    .background(primaryLight)
                    .padding(top = 24.dp, bottom = 16.dp),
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
                        .padding(end = 16.dp)
                        .testTag("LogoImage")
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Responsive Bookshelf Grid
            Surface (
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .weight(1f)
                    .testTag("BookshelfGrid"),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(25.dp),
                tonalElevation = 2.dp
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(books) { book ->
                        BookRow(book = book) {
                            onNavigate(AppScreen.Search.route)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { onNavigate(AppScreen.DownloadBook.route) },
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .testTag("AddBookButton")
            ) {
                Text(stringResource(R.string.add_book))
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun BookRow(book: Book, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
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
                Spacer(modifier = Modifier.height(8.dp))
                Image(
                    painter = painterResource(R.drawable.bookplaceholder),
                    contentDescription = "Book Cover",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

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