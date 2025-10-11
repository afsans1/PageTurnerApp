package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
            Row (
                verticalAlignment = Alignment.CenterVertically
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

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Enter a url for an HTML-formatted book:",
                fontWeight = FontWeight.Bold)
            TextField(value = "", onValueChange = {}, modifier = Modifier.padding(16.dp))

            Surface (
                modifier = Modifier
                    .padding(15.dp)
                    .fillMaxWidth()
                    .height(120.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(text="Error/Output Log")
            }



        }
    }
}