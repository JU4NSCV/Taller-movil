package com.example.movil_androidstudio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.movil_androidstudio.features.home.HOME2
import com.example.movil_androidstudio.ui.screens.HomeScreen
import com.example.movil_androidstudio.ui.screens.SplashScreen
import com.example.movil_androidstudio.ui.theme.Movil_AndroidStudioTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_Movil_AndroidStudio)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Movil_AndroidStudioTheme {
                var mostrarSplash by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    delay(2.seconds)
                    mostrarSplash = false
                }

                if (mostrarSplash) {
                    SplashScreen()
                } else {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        HomeScreen(modifier = Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }
}

fun saludar(context: Context) {
    val intent = Intent(context, HOME2::class.java)
    context.startActivity(intent)
}