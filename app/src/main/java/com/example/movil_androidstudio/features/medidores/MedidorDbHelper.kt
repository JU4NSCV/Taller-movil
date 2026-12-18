package com.example.movil_androidstudio.features.medidores

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MedidorDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_MEDIDORES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CODIGO TEXT NOT NULL,
                $COL_CONSUMO REAL NOT NULL,
                $COL_BARRIO TEXT NOT NULL,
                $COL_LATITUD REAL NOT NULL,
                $COL_LONGITUD REAL NOT NULL,
                $COL_FECHA TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MEDIDORES")
        onCreate(db)
    }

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

    fun obtenerTodos(): List<Medidor> {
        val lista = mutableListOf<Medidor>()
        val cursor = readableDatabase.query(
            TABLE_MEDIDORES,
            null,
            null,
            null,
            null,
            null,
            "$COL_ID DESC",
        )
        cursor.use { c ->
            val idxId = c.getColumnIndexOrThrow(COL_ID)
            val idxCodigo = c.getColumnIndexOrThrow(COL_CODIGO)
            val idxConsumo = c.getColumnIndexOrThrow(COL_CONSUMO)
            val idxBarrio = c.getColumnIndexOrThrow(COL_BARRIO)
            val idxLatitud = c.getColumnIndexOrThrow(COL_LATITUD)
            val idxLongitud = c.getColumnIndexOrThrow(COL_LONGITUD)
            val idxFecha = c.getColumnIndexOrThrow(COL_FECHA)

            while (c.moveToNext()) {
                lista.add(
                    Medidor(
                        id = c.getLong(idxId),
                        codigo = c.getString(idxCodigo),
                        consumo = c.getDouble(idxConsumo),
                        barrio = c.getString(idxBarrio),
                        latitud = c.getDouble(idxLatitud),
                        longitud = c.getDouble(idxLongitud),
                        fecha = c.getString(idxFecha),
                    ),
                )
            }
        }
        return lista
    }

    fun eliminarPorId(id: Long): Int {
        return writableDatabase.delete(
            TABLE_MEDIDORES,
            "$COL_ID = ?",
            arrayOf(id.toString()),
        )
    }

    companion object {
        private const val DATABASE_NAME = "medidores_agua.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_MEDIDORES = "medidores"
        private const val COL_ID = "id"
        private const val COL_CODIGO = "codigo"
        private const val COL_CONSUMO = "consumo"
        private const val COL_BARRIO = "barrio"
        private const val COL_LATITUD = "latitud"
        private const val COL_LONGITUD = "longitud"
        private const val COL_FECHA = "fecha"
    }
}
