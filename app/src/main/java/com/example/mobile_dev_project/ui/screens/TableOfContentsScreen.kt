package com.example.mobile_dev_project.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.data.ChapterRepository
import com.example.mobile_dev_project.ui.navigation.AppScreen
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import com.example.mobile_dev_project.ui.theme.inversePrimaryLight
import com.example.mobile_dev_project.ui.theme.onPrimaryContainerLight
import com.example.mobile_dev_project.ui.theme.primaryLight
import com.example.mobile_dev_project.data.Chapter



import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.collectAsState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun TableOfContentsScreen(
    bookId: Int,
    viewModel: BookViewModel = hiltViewModel(),
    onNavigate: (String) -> Unit
) {
    val chaptersState = viewModel.getChaptersForBook(bookId).collectAsState(initial = emptyList())
    val chapters = chaptersState.value
    Log.d("TableOfContents", "Loaded ${chapters.size} chapters for bookId $bookId")
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(primaryLight),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(id = R.dimen.padding_20)),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    painter = painterResource(R.drawable.baseline_home_24),
                    contentDescription = "home icon",
                    modifier = Modifier
                        .size(dimensionResource(id = R.dimen.padding_40))
                        .clickable { onNavigate(AppScreen.Home.route) }
                        .testTag("homeButton")
                )
                Icon(
                    painter = painterResource(R.drawable.outline_x_circle_24),
                    contentDescription = "exit icon",
                    modifier = Modifier
                        .size(dimensionResource(id = R.dimen.padding_40))
                        .clickable { onNavigate(AppScreen.Search.route) }
                        .testTag("exitButton")
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = dimensionResource(id = R.dimen.padding_20)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_16))
            ) {
                itemsIndexed(chapters) { index, chapter ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onNavigate(AppScreen.Reading.createRoute(chapter.chapterId))
                            }
                            .testTag("chapterRow$index")
                            .background(onPrimaryContainerLight, RoundedCornerShape(dimensionResource(id = R.dimen.padding_16))),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            modifier = Modifier
                                .testTag("Chapter$index")
                                .padding(dimensionResource(id = R.dimen.padding_20)),
                            text = chapter.title,
                            fontSize = 20.sp,
                            color = Color.White
                        )
                        Icon(
                            painter = painterResource(R.drawable.outline_arrow_right_24),
                            contentDescription = "go to arrow",
                            modifier = Modifier
                                .size(dimensionResource(id = R.dimen.padding_40))
                                .testTag("goToButton$index")
                                .background(inversePrimaryLight, RoundedCornerShape(dimensionResource(id = R.dimen.padding_16)))
                        )
                    }
                }
            }
        }
    }
}

//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun TableOfContentsScreenPreview() {
//    MobileDevProjectTheme {
//        TableOfContentsScreen(onNavigate = {})
//    }
//}