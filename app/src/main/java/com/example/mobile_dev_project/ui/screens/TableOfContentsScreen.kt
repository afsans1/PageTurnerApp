package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.theme.primaryLight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.example.mobile_dev_project.ui.navigation.AppScreen
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme

@Composable
fun TableOfContentsScreen(onNavigate: (String) -> Unit) {
    val chapters: List<String> = listOf("Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5", "Chapter 6", "Chapter 7")
    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(primaryLight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.End
            ){
                Icon(
                    painter = painterResource(R.drawable.outline_x_circle_24),
                    contentDescription = "exit icon",
                    modifier = Modifier
                        .size(40.dp)
                        .clickable{onNavigate(AppScreen.Search.route)}
                        .testTag("exitButton")
                )
            }
            chapters.forEachIndexed { index, chapter ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable{onNavigate(AppScreen.Reading.route)}
                        .testTag("chapterRow$index"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        modifier = Modifier.testTag("Chapter$index"),
                        text = chapter,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Icon(
                        painter = painterResource(R.drawable.outline_arrow_right_24),
                        contentDescription = "go to arrow",
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("goToButton$index")
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TableOfContentsScreenPreview() {
    MobileDevProjectTheme {
        TableOfContentsScreen(onNavigate = {})
    }
}