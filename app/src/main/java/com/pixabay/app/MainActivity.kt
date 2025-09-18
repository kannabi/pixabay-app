package com.pixabay.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pixabay.app.main.domain.entity.PixabayResponseItemEntity
import com.pixabay.app.main.ui.FullscreenImageScreen
import com.pixabay.app.main.ui.ImageSearchScreen
import com.pixabay.app.ui.theme.RevolutPrepareTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RevolutPrepareTheme {
                val navController = rememberNavController()
                var selectedItem: PixabayResponseItemEntity? = null

                NavHost(
                    navController = navController,
                    startDestination = "image_search"
                ) {
                    composable("image_search") {
                        ImageSearchScreen(
                            onImageClick = { item ->
                                selectedItem = item
                                navController.navigate("fullscreen_image")
                            }
                        )
                    }
                    composable("fullscreen_image") {
                        selectedItem?.let { item ->
                            FullscreenImageScreen(
                                item = item,
                                onClose = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

