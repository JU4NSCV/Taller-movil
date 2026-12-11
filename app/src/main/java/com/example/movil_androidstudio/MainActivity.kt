package com.example.movil_androidstudio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.movil_androidstudio.ui.theme.Movil_AndroidStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Movil_AndroidStudioTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "ANDROID APP",
            style = MaterialTheme.typography.headlineMedium
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIcon(iconRes = R.drawable.ic_home, contentDescription = "Inicio")
            CircleIcon(iconRes = R.drawable.ic_person, contentDescription = "Perfil")
            CircleIcon(iconRes = R.drawable.ic_settings, contentDescription = "Ajustes")
        }

        Button(
            onClick = { saludar(context) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "manager ventana")
        }

        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "button 2")
        }

        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "button 3")
        }

        // Botonera del taller de layouts: una ventana por ejercicio
        Button(
            onClick = { context.startActivity(Intent(context, Ejercicio1Activity::class.java)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Ejercicio 1 · LinearLayout")
        }

        Button(
            onClick = { context.startActivity(Intent(context, Ejercicio2Activity::class.java)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Ejercicio 2 · RelativeLayout")
        }

        Button(
            onClick = { context.startActivity(Intent(context, Ejercicio3Activity::class.java)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Ejercicio 3 · ConstraintLayout")
        }

        Button(
            onClick = { context.startActivity(Intent(context, Ejercicio4Activity::class.java)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Ejercicio 4 · FrameLayout")
        }

        Button(
            onClick = { context.startActivity(Intent(context, Ejercicio5Activity::class.java)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Ejercicio 5 · GridLayout")
        }
    }
}

@Composable
fun CircleIcon(iconRes: Int, contentDescription: String) {
    Surface(
        modifier = Modifier.size(64.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Movil_AndroidStudioTheme {
        Greeting("Android")
    }
}

fun saludar(context: Context) {
    val intent = Intent(context, HOME2::class.java)
    context.startActivity(intent)
}