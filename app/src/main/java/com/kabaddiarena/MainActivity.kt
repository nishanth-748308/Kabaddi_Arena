package com.kabaddiarena

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.kabaddiarena.ui.KabaddiArenaTheme
import com.kabaddiarena.ui.navigation.KabaddiBottomBar
import com.kabaddiarena.ui.navigation.KabaddiNavGraph
import com.kabaddiarena.ui.navigation.shouldShowBottomBar
import com.kabaddiarena.viewmodel.KabaddiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KabaddiArenaTheme {
                val navController = rememberNavController()
                val viewModel: KabaddiViewModel = viewModel()
                val showBottomBar = shouldShowBottomBar(navController)

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            KabaddiBottomBar(navController = navController)
                        }
                    }
                ) { innerPadding ->
                    // ✅ Pass innerPadding so every screen can respect bottom nav height
                    KabaddiNavGraph(
                        navController = navController,
                        viewModel = viewModel,
                        innerPadding = innerPadding
                    )
                }
            }
        }
    }
}
