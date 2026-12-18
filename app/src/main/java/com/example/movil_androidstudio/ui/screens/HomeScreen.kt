package com.example.movil_androidstudio.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.movil_androidstudio.R
import com.example.movil_androidstudio.features.ejercicios.Ejercicio1Activity
import com.example.movil_androidstudio.features.ejercicios.Ejercicio2Activity
import com.example.movil_androidstudio.features.ejercicios.Ejercicio3Activity
import com.example.movil_androidstudio.features.ejercicios.Ejercicio4Activity
import com.example.movil_androidstudio.features.ejercicios.Ejercicio5Activity
import com.example.movil_androidstudio.features.gps.InfoGPS
import com.example.movil_androidstudio.features.medidores.DetalleMedidoresActivity
import com.example.movil_androidstudio.features.medidores.RegistrarMedidorActivity
import com.example.movil_androidstudio.saludar
import com.example.movil_androidstudio.ui.components.CircleIcon
import com.example.movil_androidstudio.ui.theme.Movil_AndroidStudioTheme

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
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
            onClick = { context.startActivity(Intent(context, InfoGPS::class.java)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "GPS")
        }

        Button(
            onClick = { context.startActivity(Intent(context, RegistrarMedidorActivity::class.java)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Registrar medidor")
        }

        Button(
            onClick = { context.startActivity(Intent(context, DetalleMedidoresActivity::class.java)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Detalle de medidores")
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

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    Movil_AndroidStudioTheme {
        HomeScreen()
    }
}
