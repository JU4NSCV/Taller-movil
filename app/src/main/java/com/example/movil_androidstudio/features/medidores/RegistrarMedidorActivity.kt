package com.example.movil_androidstudio.features.medidores

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.movil_androidstudio.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RegistrarMedidorActivity : AppCompatActivity() {

    private lateinit var dbHelper: MedidorDbHelper
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var etCodigo: EditText
    private lateinit var etConsumo: EditText
    private lateinit var etBarrio: EditText
    private lateinit var etLatitud: EditText
    private lateinit var etLongitud: EditText

    private val solicitarPermisosUbicacion = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permisos ->
        val concedido = (permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
        if (concedido) {
            cargarUbicacionGps()
        } else {
            Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registrar_medidor)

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
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        etCodigo = findViewById(R.id.etCodigo)
        etConsumo = findViewById(R.id.etConsumo)
        etBarrio = findViewById(R.id.etBarrio)
        etLatitud = findViewById(R.id.etLatitud)
        etLongitud = findViewById(R.id.etLongitud)

        findViewById<Button>(R.id.btnObtenerGps).setOnClickListener {
            verificarPermisoYObtenerGps()
        }

        findViewById<Button>(R.id.btnGuardar).setOnClickListener {
            guardarMedidor()
        }

        findViewById<Button>(R.id.btnVerRegistros).setOnClickListener {
            startActivity(Intent(this, DetalleMedidoresActivity::class.java))
        }

        findViewById<Button>(R.id.btnVolver).setOnClickListener {
            finish()
        }
    }

    private fun guardarMedidor() {
        val codigo = etCodigo.text.toString().trim()
        val consumoTexto = etConsumo.text.toString().trim()
        val barrio = etBarrio.text.toString().trim()
        val latTexto = etLatitud.text.toString().trim()
        val lonTexto = etLongitud.text.toString().trim()

        if (codigo.isEmpty()) {
            etCodigo.error = "Ingresa el código del medidor"
            etCodigo.requestFocus()
            return
        }

        val consumo = consumoTexto.toDoubleOrNull()
        if (consumo == null) {
            etConsumo.error = "Ingresa un número de consumo válido"
            etConsumo.requestFocus()
            return
        }

        if (barrio.isEmpty()) {
            etBarrio.error = "Ingresa el barrio"
            etBarrio.requestFocus()
            return
        }

        val latitud = latTexto.toDoubleOrNull()
        if (latitud == null) {
            etLatitud.error = "Latitud inválida"
            etLatitud.requestFocus()
            return
        }

        val longitud = lonTexto.toDoubleOrNull()
        if (longitud == null) {
            etLongitud.error = "Longitud inválida"
            etLongitud.requestFocus()
            return
        }

        val fechaActual = SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date())

        val medidor = Medidor(
            codigo = codigo,
            consumo = consumo,
            barrio = barrio,
            latitud = latitud,
            longitud = longitud,
            fecha = fechaActual,
        )

        val id = dbHelper.insertarMedidor(medidor)
        if (id != -1L) {
            Toast.makeText(this, "Medidor $codigo guardado", Toast.LENGTH_SHORT).show()
            limpiarCampos()
        } else {
            Toast.makeText(this, "Error al guardar el registro", Toast.LENGTH_SHORT).show()
        }
    }

    private fun limpiarCampos() {
        etCodigo.text.clear()
        etConsumo.text.clear()
        etBarrio.text.clear()
        etLatitud.text.clear()
        etLongitud.text.clear()
        etCodigo.requestFocus()
    }

    private fun verificarPermisoYObtenerGps() {
        val tieneFine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val tieneCoarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        if (tieneFine || tieneCoarse) {
            cargarUbicacionGps()
        } else {
            solicitarPermisosUbicacion.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    private fun cargarUbicacionGps() {
        val tieneFine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val tieneCoarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        if (!tieneFine && !tieneCoarse) return

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    etLatitud.setText(location.latitude.toString())
                    etLongitud.setText(location.longitude.toString())
                } else {
                    Toast.makeText(
                        this,
                        "No hay última ubicación GPS guardada",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
            .addOnFailureListener { error ->
                Toast.makeText(
                    this,
                    "Error GPS: ${error.localizedMessage}",
                    Toast.LENGTH_SHORT,
                ).show()
            }
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}
