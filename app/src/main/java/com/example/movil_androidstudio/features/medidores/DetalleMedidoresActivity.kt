package com.example.movil_androidstudio.features.medidores

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.movil_androidstudio.R

class DetalleMedidoresActivity : AppCompatActivity() {

    private lateinit var dbHelper: MedidorDbHelper
    private lateinit var lvMedidores: ListView
    private var medidores: List<Medidor> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle_medidores)

        val root = findViewById<View>(R.id.main)
        val padLeft = root.paddingLeft
        val padTop = root.paddingTop
        val padRight = root.paddingRight
        val padBottom = root.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                padLeft + systemBars.left,
                padTop + systemBars.top,
                padRight + systemBars.right,
                padBottom + systemBars.bottom,
            )
            insets
        }

        dbHelper = MedidorDbHelper(this)
        lvMedidores = findViewById(R.id.lvMedidores)
        lvMedidores.emptyView = findViewById<TextView>(R.id.tvVacio)

        lvMedidores.setOnItemClickListener { _, _, position, _ ->
            mostrarDetalle(medidores[position])
        }

        findViewById<Button>(R.id.btnRegistrar).setOnClickListener {
            startActivity(Intent(this, RegistrarMedidorActivity::class.java))
        }

        findViewById<Button>(R.id.btnVolver).setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        cargarRegistros()
    }

    private fun cargarRegistros() {
        medidores = dbHelper.obtenerTodos()
        val items = medidores.map { "${it.codigo} - ${it.fecha}" }
        lvMedidores.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            items,
        )
    }

    private fun mostrarDetalle(medidor: Medidor) {
        val mensaje = """
            Código: ${medidor.codigo}
            Consumo: ${medidor.consumo}
            Barrio: ${medidor.barrio}
            Latitud: ${medidor.latitud}
            Longitud: ${medidor.longitud}
            Fecha: ${medidor.fecha}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Medidor ${medidor.codigo}")
            .setMessage(mensaje)
            .setPositiveButton("Cerrar", null)
            .setNegativeButton("Eliminar") { _, _ ->
                dbHelper.eliminarPorId(medidor.id)
                Toast.makeText(this, "Registro eliminado", Toast.LENGTH_SHORT).show()
                cargarRegistros()
            }
            .show()
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}
