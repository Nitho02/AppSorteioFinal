package com.example.appsorteio

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "appsorteio.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_SORTEIOS = "sorteios"
        const val COLUMN_ID = "id"
        const val COLUMN_TITULO = "titulo"
        const val COLUMN_TIPO = "tipo"
        const val COLUMN_PARAMETROS = "parametros"
        const val COLUMN_RESULTADO = "resultado"
        const val COLUMN_DATA = "data"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_SORTEIOS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITULO TEXT NOT NULL,
                $COLUMN_TIPO TEXT NOT NULL,
                $COLUMN_PARAMETROS TEXT,
                $COLUMN_RESULTADO TEXT NOT NULL,
                $COLUMN_DATA TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SORTEIOS")
        onCreate(db)
    }

    // CREATE — Salvar sorteio
    fun insertSorteio(sorteio: Sorteio): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITULO, sorteio.titulo)
            put(COLUMN_TIPO, sorteio.tipo)
            put(COLUMN_PARAMETROS, sorteio.parametros)
            put(COLUMN_RESULTADO, sorteio.resultado)
            put(COLUMN_DATA, sorteio.data)
        }
        val id = db.insert(TABLE_SORTEIOS, null, values)
        db.close()
        return id
    }

    // READ — Consultar todos os sorteios (do mais recente para o mais antigo)
    fun getAllSorteios(): List<Sorteio> {
        val lista = mutableListOf<Sorteio>()
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_SORTEIOS ORDER BY $COLUMN_ID DESC", null)

        if (cursor.moveToFirst()) {
            val idIndex = cursor.getColumnIndexOrThrow(COLUMN_ID)
            val tituloIndex = cursor.getColumnIndexOrThrow(COLUMN_TITULO)
            val tipoIndex = cursor.getColumnIndexOrThrow(COLUMN_TIPO)
            val parametrosIndex = cursor.getColumnIndexOrThrow(COLUMN_PARAMETROS)
            val resultadoIndex = cursor.getColumnIndexOrThrow(COLUMN_RESULTADO)
            val dataIndex = cursor.getColumnIndexOrThrow(COLUMN_DATA)

            do {
                val sorteio = Sorteio(
                    id = cursor.getLong(idIndex),
                    titulo = cursor.getString(tituloIndex),
                    tipo = cursor.getString(tipoIndex),
                    parametros = cursor.getString(parametrosIndex) ?: "",
                    resultado = cursor.getString(resultadoIndex),
                    data = cursor.getString(dataIndex)
                )
                lista.add(sorteio)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return lista
    }

    // READ — Consultar sorteio por ID
    fun getSorteioById(id: Long): Sorteio? {
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery(
            "SELECT * FROM $TABLE_SORTEIOS WHERE $COLUMN_ID = ?",
            arrayOf(id.toString())
        )
        var sorteio: Sorteio? = null
        if (cursor.moveToFirst()) {
            val idIndex = cursor.getColumnIndexOrThrow(COLUMN_ID)
            val tituloIndex = cursor.getColumnIndexOrThrow(COLUMN_TITULO)
            val tipoIndex = cursor.getColumnIndexOrThrow(COLUMN_TIPO)
            val parametrosIndex = cursor.getColumnIndexOrThrow(COLUMN_PARAMETROS)
            val resultadoIndex = cursor.getColumnIndexOrThrow(COLUMN_RESULTADO)
            val dataIndex = cursor.getColumnIndexOrThrow(COLUMN_DATA)

            sorteio = Sorteio(
                id = cursor.getLong(idIndex),
                titulo = cursor.getString(tituloIndex),
                tipo = cursor.getString(tipoIndex),
                parametros = cursor.getString(parametrosIndex) ?: "",
                resultado = cursor.getString(resultadoIndex),
                data = cursor.getString(dataIndex)
            )
        }
        cursor.close()
        db.close()
        return sorteio
    }

    // UPDATE — Editar sorteio
    fun updateSorteio(sorteio: Sorteio): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITULO, sorteio.titulo)
            put(COLUMN_TIPO, sorteio.tipo)
            put(COLUMN_PARAMETROS, sorteio.parametros)
            put(COLUMN_RESULTADO, sorteio.resultado)
            put(COLUMN_DATA, sorteio.data)
        }
        val rowsAffected = db.update(
            TABLE_SORTEIOS,
            values,
            "$COLUMN_ID = ?",
            arrayOf(sorteio.id.toString())
        )
        db.close()
        return rowsAffected
    }

    // DELETE — Excluir sorteio
    fun deleteSorteio(id: Long): Int {
        val db = writableDatabase
        val rowsDeleted = db.delete(
            TABLE_SORTEIOS,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
        db.close()
        return rowsDeleted
    }
}
