package com.revolut.prepare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.revolut.prepare.main.ui.ImageSearchScreen
import com.revolut.prepare.ui.theme.RevolutPrepareTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RevolutPrepareTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "image_search"
                ) {
                    composable("image_search") {
                        ImageSearchScreen()
                    }
                }
            }
        }
    }
}

