package com.example.mobile_dev_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.ui.navigation.AppNavHost
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import com.example.mobile_dev_project.ui.navigation.AdaptiveAppScaffold

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileDevProjectTheme {
                val windowSizeClass = calculateWindowSizeClass(this).widthSizeClass
                val navController = rememberNavController()

                AppNavHost(
                    navController = navController,
                    modifier = Modifier.fillMaxSize(),
                    widthSizeClass = windowSizeClass
                )
            }
        }
    }
}