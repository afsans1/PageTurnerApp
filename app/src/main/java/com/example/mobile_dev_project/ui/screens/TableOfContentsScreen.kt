package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.ui.theme.primaryLight

@Composable @Preview
fun TableOfContentsScreen() {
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
            Column(horizontalAlignment = Alignment.End){
                Icon(
                    painter = painterResource(R.drawable.outline_x_circle_24),
                    contentDescription = "exit icon", modifier = Modifier.size(30.dp),
                )
            }
            chapters.forEach {

                Row(horizontalArrangement = Arrangement.SpaceBetween){
                    Text(text = it)
                    Icon(
                        painter = painterResource(R.drawable.outline_arrow_right_24),
                        contentDescription = "go to arrow", modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}
