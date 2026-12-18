# Informe – Taller práctico: Registro y consulta de medidores de agua

**Proyecto:** Taller-movil / Movil_AndroidStudio (`com.example.movil_androidstudio`)
**Carrera:** Computación – UTPL

## Objetivo

Implementar un módulo para registrar y consultar medidores de agua utilizando persistencia local con **SQLite**, integración de ubicación con **GPS** y visualización de los registros en un `ListView`.

El módulo permite ingresar el código, el consumo, el barrio y las coordenadas de cada medidor. Las coordenadas pueden obtenerse mediante el proveedor de ubicación de Google o ingresarse manualmente. Los registros pueden consultarse y eliminarse, y se actualizan automáticamente al volver a la pantalla de detalle.

## Arquitectura del módulo

| Archivo | Función |
|---|---|
| `features/medidores/Medidor.kt` | Define el modelo de datos `Medidor`. |
| `features/medidores/MedidorDbHelper.kt` | Administra la creación y las operaciones de SQLite. |
| `features/medidores/RegistrarMedidorActivity.kt` | Gestiona el formulario, el GPS, la validación y el guardado. |
| `activity_registrar_medidor.xml` | Contiene la interfaz de registro. |
| `features/medidores/DetalleMedidoresActivity.kt` | Muestra, consulta y elimina los registros. |
| `activity_detalle_medidores.xml` | Contiene la interfaz de consulta. |
| `AndroidManifest.xml` | Declara permisos y actividades del módulo. |

## Capturas de pantalla

### Pantalla principal

<p align="center">
  <img src="capturas/Screenshot_20261218_164209.png" alt="Pantalla principal con los botones Registrar medidor y Detalle de medidores" width="280">
</p>

Desde la pantalla principal se deben mostrar los botones:

- **Registrar medidor**
- **Detalle de medidores**

La navegación se realiza mediante `Intent` hacia `RegistrarMedidorActivity` y `DetalleMedidoresActivity`.

```kotlin
Button(onClick = {
    context.startActivity(
        Intent(context, RegistrarMedidorActivity::class.java)
    )
}) {
    Text(text = "Registrar medidor")
}

Button(onClick = {
    context.startActivity(
        Intent(context, DetalleMedidoresActivity::class.java)
    )
}) {
    Text(text = "Detalle de medidores")
}
```

## Modelo de datos

El archivo `Medidor.kt` utiliza una clase de datos con los campos que se almacenan en la aplicación:

```kotlin
data class Medidor(
    val id: Long = 0L,
    val codigo: String,
    val consumo: Double,
    val barrio: String,
    val latitud: Double,
    val longitud: Double,
    val fecha: String,
)
```

El identificador `id` se genera automáticamente mediante `AUTOINCREMENT`. Los demás campos corresponden a la información registrada por el usuario.

## Base de datos SQLite

La aplicación crea una base de datos local llamada `medidores_agua.db` con una tabla denominada `medidores`.

**Ruta interna en el dispositivo:**

```text
/data/data/com.example.movil_androidstudio/databases/medidores_agua.db
```

| Columna | Tipo SQLite | Restricción | Descripción |
|---|---|---|---|
| `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` | Identificador único del registro. |
| `codigo` | `TEXT` | `NOT NULL` | Código del medidor. |
| `consumo` | `REAL` | `NOT NULL` | Número de consumo registrado. |
| `barrio` | `TEXT` | `NOT NULL` | Barrio donde se encuentra el medidor. |
| `latitud` | `REAL` | `NOT NULL` | Coordenada de latitud. |
| `longitud` | `REAL` | `NOT NULL` | Coordenada de longitud. |
| `fecha` | `TEXT` | `NOT NULL` | Fecha de registro. |

### Creación de la tabla

```kotlin
override fun onCreate(db: SQLiteDatabase) {
    val createTable = """
        CREATE TABLE medidores (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            codigo TEXT NOT NULL,
            consumo REAL NOT NULL,
            barrio TEXT NOT NULL,
            latitud REAL NOT NULL,
            longitud REAL NOT NULL,
            fecha TEXT NOT NULL
        )
    """.trimIndent()
    db.execSQL(createTable)
}
```

`SQLiteOpenHelper` administra la creación y actualización de la base de datos. La implementación de `onUpgrade()` elimina y recrea la tabla cuando cambia la versión de la base.

### Inserción de registros

Se utiliza `ContentValues` para asociar cada campo con su respectiva columna y evitar que el contenido del usuario sea interpretado directamente como parte de una instrucción SQL.

```kotlin
fun insertarMedidor(medidor: Medidor): Long {
    val values = ContentValues().apply {
        put(COL_CODIGO, medidor.codigo)
        put(COL_CONSUMO, medidor.consumo)
        put(COL_BARRIO, medidor.barrio)
        put(COL_LATITUD, medidor.latitud)
        put(COL_LONGITUD, medidor.longitud)
        put(COL_FECHA, medidor.fecha)
    }
    return writableDatabase.insert(TABLE_MEDIDORES, null, values)
}
```

## Registro de medidores

### Captura de la pantalla de registro

<p align="center">
  <img src="capturas/Screenshot_20261218_164247.png" alt="Pantalla de registro de medidor" width="280">
</p>

La pantalla `RegistrarMedidorActivity` contiene un `ScrollView` con un `LinearLayout` vertical. Permite acceder a los campos mediante su identificador y facilita el desplazamiento en pantallas pequeñas.

La interfaz incluye:

- Campo de código.
- Campo de consumo.
- Campo de barrio.
- Campos de latitud y longitud.
- Botón para obtener ubicación GPS.
- Botón para guardar.
- Botón para consultar los registros.
- Botón para volver.

### Interfaz de registro

**Código relevante del layout:**

```xml
<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="24dp">

    <EditText
        android:id="@+id/etCodigo"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Código Medidor (ej. 007)"
        android:inputType="text" />

    <EditText
        android:id="@+id/etConsumo"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Número de consumo del medidor"
        android:inputType="numberDecimal" />
</LinearLayout>
```

Los campos de latitud y longitud se ubican horizontalmente usando dos elementos con `layout_weight="1"`:

```xml
<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal">

    <EditText
        android:id="@+id/etLatitud"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:hint="Latitud"
        android:inputType="numberDecimal|numberSigned" />

    <EditText
        android:id="@+id/etLongitud"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:hint="Longitud"
        android:inputType="numberDecimal|numberSigned" />
</LinearLayout>
```

Al definir `layout_width="0dp"` y `layout_weight="1"`, ambos campos reciben la mitad del espacio disponible.

### Validación y guardado

Antes de guardar un registro, la actividad valida que los campos obligatorios tengan datos y que el consumo, la latitud y la longitud sean números válidos.

```kotlin
val consumo = consumoTexto.toDoubleOrNull()
if (consumo == null) {
    etConsumo.error = "Ingresa un número de consumo válido"
    etConsumo.requestFocus()
    return
}

val latitud = latTexto.toDoubleOrNull()
if (latitud == null) {
    etLatitud.error = "Latitud inválida"
    etLatitud.requestFocus()
    return
}
```

Después se genera automáticamente la fecha actual:

```kotlin
val fechaActual =
    SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date())
```

Si la inserción SQL retorna un identificador distinto de `-1`, se considera que el registro fue guardado. La aplicación muestra un `Toast`, limpia los campos y coloca nuevamente el foco en el código del medidor.

<p align="center">
  <img src="capturas/Screenshot_20261218_164309.png" alt="Mensaje de confirmación Medidor 001 guardado" width="280">
</p>

## Integración GPS

### Captura con ubicación GPS

<p align="center">
  <img src="capturas/Screenshot_20261218_164112.png" alt="Formulario de registro con el teclado y el botón para obtener ubicación GPS" width="280">
</p>

La aplicación solicita los permisos de ubicación fina y aproximada mediante `ActivityResultContracts.RequestMultiplePermissions`.

```kotlin
solicitarPermisosUbicacion.launch(
    arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ),
)
```

Cuando el permiso está concedido, se utiliza `FusedLocationProviderClient` para obtener la última ubicación disponible:

```kotlin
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
```

El código solicita:

- `ACCESS_FINE_LOCATION`
- `ACCESS_COARSE_LOCATION`

Si no existe una ubicación previa o el servicio GPS no está disponible, el usuario puede ingresar las coordenadas manualmente.

## Consulta de medidores

### Captura de la lista

<p align="center">
  <img src="capturas/Screenshot_20261218_164332.png" alt="Lista de medidores registrados con código y fecha" width="280">
</p>

La actividad `DetalleMedidoresActivity` utiliza un `ListView` y un `ArrayAdapter`. Cada elemento se muestra con el formato:

```text
Código - Fecha
```

Por ejemplo:

```text
007 - 18/12/26
001 - 18/12/26
```

### Consulta desde SQLite

```kotlin
private fun cargarRegistros() {
    medidores = dbHelper.obtenerTodos()
    val items = medidores.map { "${it.codigo} - ${it.fecha}" }
    lvMedidores.adapter = ArrayAdapter(
        this,
        android.R.layout.simple_list_item_1,
        items,
    )
}
```

La consulta se realiza con `obtenerTodos()` y los registros se ordenan por `id DESC`, mostrando primero los medidores creados recientemente.

```kotlin
val cursor = readableDatabase.query(
    TABLE_MEDIDORES,
    null,
    null,
    null,
    null,
    null,
    "$COL_ID DESC",
)
```

El método `onResume()` vuelve a cargar los registros cada vez que la actividad vuelve a primer plano. De esta manera, el listado se actualiza después de registrar o eliminar un medidor.

### Estado sin registros

Si no existen registros, el `ListView` utiliza como vista vacía un `TextView` con el mensaje:

```text
No hay medidores registrados todavía.
```

## Detalle y eliminación

### Captura del diálogo

<p align="center">
  <img src="capturas/Screenshot_20261218_164359.png" alt="Diálogo con el detalle completo y opciones Eliminar y Cerrar" width="280">
</p>

Al pulsar un elemento de la lista se abre un `AlertDialog` con toda la información almacenada:

- Código.
- Consumo.
- Barrio.
- Latitud.
- Longitud.
- Fecha.

```kotlin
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
```

La eliminación usa el identificador como parámetro seguro:

```kotlin
fun eliminarPorId(id: Long): Int {
    return writableDatabase.delete(
        TABLE_MEDIDORES,
        "$COL_ID = ?",
        arrayOf(id.toString()),
    )
}
```

## Verificación en Android Studio

Para comprobar la persistencia, se recomienda ejecutar la aplicación y abrir:

```text
View → Tool Windows → App Inspection → Database Inspector
```

Después se selecciona el proceso de la aplicación y la base `medidores_agua.db`. En la tabla `medidores` deben aparecer las columnas `id`, `codigo`, `consumo`, `barrio`, `latitud`, `longitud` y `fecha`, junto con los registros creados.

## Permisos y configuración

En `AndroidManifest.xml` se agregaron los permisos de ubicación:

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

También se declararon las dos actividades del módulo:

```xml
<activity
    android:name=".features.medidores.RegistrarMedidorActivity"
    android:exported="false"
    android:label="Registrar medidor" />

<activity
    android:name=".features.medidores.DetalleMedidoresActivity"
    android:exported="false"
    android:label="Detalle de medidores" />
```

## Pruebas realizadas

| Caso de prueba | Acción | Resultado esperado |
|---|---|---|
| Registro completo | Ingresar código, consumo, barrio y coordenadas | Se almacena y aparece el mensaje de confirmación. |
| Campo vacío | Dejar uno o varios campos obligatorios sin completar | Se solicita el dato y se muestra el error en el campo correspondiente. |
| Consumo inválido | Ingresar texto en el campo de consumo | Se indica que el consumo debe ser numérico. |
| Obtener GPS | Pulsar el botón con permisos concedidos | Se cargan latitud y longitud automáticamente. |
| Permiso denegado | Rechazar el permiso de ubicación | Se muestra el mensaje de permiso denegado. |
| Consulta | Abrir Detalle de medidores | Se muestran los registros como `Código - Fecha`. |
| Registro vacío | No haber registros almacenados | Se muestra el mensaje de estado vacío. |
| Ver detalle | Pulsar un medidor de la lista | Se muestra el diálogo con todos los datos. |
| Eliminar | Pulsar Eliminar en el diálogo | El registro desaparece de SQLite y de la lista. |

## Conclusiones

1. `SQLiteOpenHelper` permitió implementar una persistencia local sencilla y mantener los registros aun después de cerrar la aplicación.
2. `ContentValues` y las consultas parametrizadas facilitaron la inserción y eliminación segura de datos.
3. El `ListView` permitió presentar los registros de manera resumida como `Código - Fecha`, mientras que el `AlertDialog` mostró la información completa al seleccionar un elemento.
4. `FusedLocationProviderClient` permitió obtener automáticamente las coordenadas y agilizó el registro de medidores en campo.
5. La validación antes del guardado evitó almacenar datos vacíos o coordenadas con formatos incorrectos.
6. El uso de `onResume()` permitió mantener sincronizada la lista con los cambios realizados en la pantalla de registro y en la eliminación.

## Recomendaciones

1. Mostrar los mensajes y etiquetas mediante `strings.xml` para facilitar el mantenimiento y la traducción de la aplicación.
2. Migrar a **Room** en una aplicación de mayor escala para simplificar el acceso a datos y manejar de mejor manera las relaciones y cambios de esquema.
3. Reemplazar el `ListView` por `RecyclerView` si la cantidad de registros crece considerablemente.
4. Obtener una ubicación actualizada con `getCurrentLocation()` cuando `lastLocation` sea nulo o esté desactualizada.
5. Agregar confirmación antes de eliminar un registro para evitar borrados accidentales.
6. Incorporar opciones de búsqueda y filtros por código, barrio o fecha.