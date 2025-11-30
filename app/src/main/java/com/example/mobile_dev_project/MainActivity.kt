package com.example.mobile_dev_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.data.DownloadViewModel
import com.example.mobile_dev_project.ui.navigation.AppNavHost
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import com.example.mobile_dev_project.ui.MobileDevProjectApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileDevProjectTheme {
                val windowSizeClass = calculateWindowSizeClass(this).widthSizeClass
                val navController = rememberNavController()

                val downloadViewModel: DownloadViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MobileDevProjectApp
                            // Get repository object from application container
                            val repository = app.container.fileRepository
                            DownloadViewModel(repository)
                        }
                    }
                )

                AppNavHost(
                    navController = navController,
                    downloadViewModel = downloadViewModel,
                    modifier = Modifier.fillMaxSize(),
                    widthSizeClass = windowSizeClass
                )
            }
        }
    }


}
