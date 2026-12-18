package com.example.movil_androidstudio.features.ejercicios

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.movil_androidstudio.R

/**
 * Activity base de los ejercicios del taller: infla el layout indicado y
 * respeta las barras del sistema (edge-to-edge) sin perder el padding original.
 */
abstract class EjercicioActivity(@LayoutRes private val layoutRes: Int) : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(layoutRes)
        findViewById<View>(R.id.main).aplicarInsets()
    }
}

private fun View.aplicarInsets() {
    val izq = paddingLeft
    val arr = paddingTop
    val der = paddingRight
    val aba = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(izq + barras.left, arr + barras.top, der + barras.right, aba + barras.bottom)
        insets
    }
}

class Ejercicio1Activity : EjercicioActivity(R.layout.ejercicio1)
class Ejercicio2Activity : EjercicioActivity(R.layout.ejercicio2)
class Ejercicio3Activity : EjercicioActivity(R.layout.ejercicio3)
class Ejercicio4Activity : EjercicioActivity(R.layout.ejercicio4)
class Ejercicio5Activity : EjercicioActivity(R.layout.ejercicio5)
