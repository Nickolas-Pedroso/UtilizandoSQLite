package com.example.crud_roupas
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

import android.content.ContentValues

data class Roupa(
    val id: Long = 0,
    val descricao: String,
    val tamanho: String,
    val preco: Double,
    val estoque: Int
)

class DBHelper(ctx: Context) : SQLiteOpenHelper(ctx, "loja.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE roupas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                descricao TEXT NOT NULL,
                tamanho TEXT NOT NULL,
                preco REAL NOT NULL,
                estoque INTEGER NOT NULL
            )
        """.trimIndent()
        )

        // Dados  iniciais para visualizar rápido
        db.execSQL("INSERT INTO roupas(descricao, tamanho, preco, estoque) VALUES ('Camiseta Básica', 'M', 39.90, 10)")
        db.execSQL("INSERT INTO roupas(descricao, tamanho, preco, estoque) VALUES ('Calça Jeans', '42',129.90,5)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldV: Int, newV: Int) {
        db.execSQL("DROP TABLE IF EXISTS roupas")
        onCreate(db)
    }

    fun listar(): MutableList<Roupa> {
        val lista = mutableListOf<Roupa>()
        val c = readableDatabase.rawQuery("SELECT * FROM roupas ORDER BY descricao", null)
        while (c.moveToNext()) {
            lista.add(
                Roupa(
                    id = c.getLong(0),
                    descricao = c.getString(1),
                    tamanho = c.getString(2),
                    preco = c.getDouble(3),
                    estoque = c.getInt(4)
                )
            )
        }
        c.close()
        return lista
    }

    fun inserir(r: Roupa) {
        val cv = ContentValues().apply {
            put("descricao", r.descricao)
            put("tamanho", r.tamanho)
            put("preco", r.preco)
            put("estoque", r.estoque)
        }
        writableDatabase.insert("roupas", null, cv)
    }

    fun atualizar(r: Roupa) {
        val cv = ContentValues().apply {
            put("descricao", r.descricao)
            put("tamanho", r.tamanho)
            put("preco", r.preco)
            put("estoque", r.estoque)
        }
        writableDatabase.update("roupas", cv, "id = ?", arrayOf(r.id.toString()))
    }

    fun deletar(id: Long) {
        writableDatabase.delete("roupas", "id = ?", arrayOf(id.toString()))
    }
}
