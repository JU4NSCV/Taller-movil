# Informe – Taller práctico: Layouts en Android Studio

**Proyecto:** Taller-movil (plantilla Empty Views Activity + botonera principal)
**Carrera:** Computación – UTPL

Cada ejercicio se abre desde un botón de la pantalla principal (`MainActivity`) y tiene su propia Activity (`EjercicioNActivity`) con el layout `res/layout/ejercicioN.xml`.

| Botón | Layout | Archivo |
|---|---|---|
| Ejercicio 1 | LinearLayout – Tarjeta de perfil | `ejercicio1.xml` |
| Ejercicio 2 | RelativeLayout – Tarjeta de noticia | `ejercicio2.xml` |
| Ejercicio 3 | ConstraintLayout – Login | `ejercicio3.xml` (+ `values-land/dimens.xml`) |
| Ejercicio 4 | FrameLayout – Insignia y banner | `ejercicio4.xml` |
| Ejercicio 5 | GridLayout – Calculadora | `ejercicio5.xml` |

## Capturas de pantalla

### Pantalla principal

<p align="center">
  <img src="capturas/Main.png" alt="Pantalla principal con la botonera de ejercicios" width="280">
</p>

La pantalla principal muestra los cinco botones configurados para abrir cada ejercicio. Las actividades se instancian desde `MainActivity` mediante `Intent`.

```kotlin
Button(
    onClick = {
        context.startActivity(
            Intent(context, Ejercicio1Activity::class.java)
        )
    },
    modifier = Modifier.fillMaxWidth()
) {
    Text(text = "Ejercicio 1 · LinearLayout")
}
```

## Respuestas a las tareas

### Ejercicio 1 – LinearLayout

<p align="center">
  <img src="capturas/ejercicio1.png" alt="Ejercicio 1 - LinearLayout" width="280">
</p>

**Código relevante**

```xml
<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal">

    <Button
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:text="Seguir" />

    <Button
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="2"
        android:text="Mensaje" />

    <Button
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:text="Compartir" />
</LinearLayout>
```

1. Con `layout_width="0dp"` y `layout_weight="1"` en ambos botones, el espacio se reparte en partes iguales.
2. Con `layout_weight="2"` en "Mensaje", ese botón ocupa el doble de ancho que "Seguir". El ancho en 0dp significa que no se mide por contenido: todo el espacio sobrante se reparte en proporción a los pesos (1 + 2 = 3 partes; 1/3 y 2/3).
3. "Compartir" tiene peso 1, igual que "Seguir". Así se ve 25 % / 50 % / 25 %.
4. La biografía usa `maxLines="3"` con `ellipsize="end"`; si el texto es más largo se corta con "…". (`maxLines` limita la altura en líneas; el ancho lo limita el `match_parent` del padre.)

### Ejercicio 2 – RelativeLayout

<p align="center">
  <img src="capturas/ejercicio2.png" alt="Ejercicio 2 - RelativeLayout" width="280">
</p>

**Código relevante**

```xml
<TextView
    android:id="@+id/tvAutor"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:layout_below="@id/tvFecha"
    android:layout_toEndOf="@id/imgNoticia"
    android:text="Por: Juan Cueva"
    android:textStyle="italic" />

<Button
    android:id="@+id/btnLeer"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:layout_alignBottom="@id/imgNoticia"
    android:layout_alignParentEnd="true"
    android:text="Leer más" />
```

1. Se añadió `tvAutor` con `layout_below="@id/tvFecha"` y `layout_toEndOf="@id/imgNoticia"`.
2. El botón usa `layout_alignBottom="@id/imgNoticia"` junto con `layout_alignParentEnd="true"`, y se quitó `layout_below` (si se dejaran ambos, se contradecirían).
3. Si se elimina el `id` de la imagen, `tvTitulo`, `tvFecha` y el botón no tienen a qué hacer referencia (`@id/imgNoticia` no existe) y el proyecto ni compila. En RelativeLayout toda la posición se define *en relación con otras vistas por su id*; sin id no hay ancla y las vistas se apilan en la esquina superior izquierda.

### Ejercicio 3 – ConstraintLayout

<div align="center">
  <img src="capturas/ejercicio3.png" alt="Ejercicio 3 en posición vertical" width="280">
  <img src="capturas/ejercicio3-landscape.png" alt="Ejercicio 3 en posición horizontal" width="700">
</div>

**Código relevante**

```xml
<androidx.constraintlayout.widget.Guideline
    android:id="@+id/guideCentro"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    app:layout_constraintGuide_percent="0.5" />

<CheckBox
    android:id="@+id/cbRecordar"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Recordarme"
    app:layout_constraintTop_toBottomOf="@id/etClave"
    app:layout_constraintStart_toStartOf="parent" />

<Button
    android:id="@+id/btnIngresar"
    android:layout_width="0dp"
    android:layout_height="wrap_content"
    android:text="Ingresar"
    app:layout_constraintTop_toBottomOf="@id/cbRecordar"
    app:layout_constraintStart_toStartOf="parent"
    app:layout_constraintEnd_toStartOf="@id/guideCentro" />
```

El contenedor principal usa `ScrollView` para permitir desplazamiento en orientación horizontal. Los márgenes de título y campos se toman de `dimen`, con valores reducidos en `values-land/dimens.xml`.

1. En horizontal el contenido no cabía y los botones quedaban fuera de la pantalla. Se envolvió en un `ScrollView` y los márgenes verticales pasaron a `@dimen` (64dp/32dp en vertical; 8dp/12dp en `values-land`).
2. Se añadió el `CheckBox` "Recordarme" debajo de la contraseña y el botón "Ingresar" ahora se restringe a `@id/cbRecordar` (antes a `etClave`).
3. Guideline vertical al 50 % (`layout_constraintGuide_percent="0.5"`): "Ingresar" termina en la guideline y "Cancelar" empieza en ella, ambos con 0dp de ancho y 8dp de margen.
4. Observación (experimento, no se deja en el código): si a una vista se le quita una restricción horizontal (por ejemplo `layout_constraintEnd_toEndOf`), la vista queda anclada solo a un lado y se pega a ese borde; el editor muestra error "not horizontally constrained" y en tiempo de ejecución se coloca en x = 0 (o con su margen). Una vista en ConstraintLayout necesita al menos una restricción por eje para tener posición definida.

### Ejercicio 4 – FrameLayout

<p align="center">
  <img src="capturas/ejercicio4.png" alt="Ejercicio 4 - FrameLayout" width="280">
</p>

**Código relevante**

```xml
<FrameLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content">

    <ImageView
        android:layout_width="100dp"
        android:layout_height="100dp"
        android:src="@mipmap/ic_launcher" />

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|end"
        android:background="#E53935"
        android:text="3" />
</FrameLayout>
```

En el segundo ejemplo se coloca una imagen como fondo y el texto se centra encima con `layout_gravity="center"`.

1. Insignia con `layout_gravity="bottom|end"`.
2. Si se cambia el orden en el XML, la vista que se declara **al final** se dibuja encima. Si la insignia se declara antes que la imagen, la imagen la tapa, porque FrameLayout apila los hijos en el orden de declaración (el último queda al frente).
3. Se añadió un segundo ejemplo: banner con `ImageView` de fondo (`banner_fondo.xml`, degradado) y un `TextView` con `layout_gravity="center"` encima.

### Ejercicio 5 – GridLayout

<p align="center">
  <img src="capturas/ejercicio5.png" alt="Ejercicio 5 - GridLayout" width="280">
</p>

**Código relevante**

```xml
<GridLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:columnCount="4">

    <Button
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_columnSpan="2"
        android:layout_columnWeight="2"
        android:text="C" />

    <Button
        android:layout_width="0dp"
        android:layout_height="match_parent"
        android:layout_columnWeight="1"
        android:layout_rowSpan="2"
        android:layout_gravity="fill"
        android:text="+" />

    <Button
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_columnSpan="2"
        android:layout_columnWeight="2"
        android:text="=" />
</GridLayout>
```

1. Teclado completo: C, ÷, ×, 7 8 9 -, 4 5 6 +, 1 2 3, 0 y =. El "+" ocupa 2 filas (`layout_rowSpan="2"`).
2. "=" usa `layout_columnSpan="2"` con `layout_columnWeight="2"`.
3. Encima del teclado hay un `TextView` de pantalla con `gravity="end"` y `textSize="40sp"`.

## Preguntas de verificación

1. **¿Ventaja de ConstraintLayout frente a anidar varios LinearLayout?** Permite construir pantallas complejas con una jerarquía plana: cada vista se posiciona con restricciones sin necesidad de contenedores intermedios. Esto reduce el tiempo de medición y dibujo, y facilita el diseño adaptable.
2. **¿Para qué sirve 0dp junto con layout_weight?** Le dice al LinearLayout que ignore el tamaño propio de la vista en ese eje y que le asigne solo la parte proporcional del espacio disponible según su peso. Es más eficiente que mezclar `wrap_content` con pesos.
3. **gravity vs layout_gravity:** `gravity` alinea el *contenido* dentro de la propia vista (p. ej., el texto de un TextView o los hijos de un LinearLayout). `layout_gravity` indica cómo se coloca *esa vista* dentro de su contenedor padre.
4. **¿Por qué dp para medidas y sp para texto?** `dp` es independiente de la densidad de píxeles, así que un elemento mide lo mismo físicamente en distintas pantallas. `sp` hace lo mismo y además respeta el tamaño de fuente que el usuario elige en los ajustes de accesibilidad.
5. **¿Qué problema genera anidar demasiados layouts y cómo evitarlo?** Cada nivel agrega pasadas de medición (a veces exponenciales con pesos), lo que ralentiza la interfaz y consume memoria, además de volver el XML difícil de mantener. Se evita usando ConstraintLayout, aplanando la jerarquía, usando `merge`/`include` y revisando con Layout Inspector.

## Conclusiones

- Cada layout tiene su caso ideal: LinearLayout para filas/columnas simples y repartir espacio con pesos; RelativeLayout para relaciones sencillas entre vistas; ConstraintLayout para pantallas complejas; FrameLayout para superponer; GridLayout para cuadrículas.
- Usar 0dp (match constraint / peso) en lugar de medidas fijas hace que la interfaz se adapte a distintos anchos de pantalla.
- Probar en horizontal reveló que una pantalla que funciona en vertical puede quedar inutilizable; recursos por orientación (`values-land`) y `ScrollView` lo resuelven.

## Recomendaciones

- Preferir ConstraintLayout en pantallas nuevas y mantener la jerarquía lo más plana posible.
- Usar siempre `dp` para dimensiones y `sp` para texto.
- Mover los textos a `strings.xml` y los márgenes repetidos a `dimens.xml` (en este taller los textos se dejaron en el XML para mantener el código base del documento).
- Probar cada pantalla en distintos tamaños, orientaciones y escalas de fuente antes de entregar.
