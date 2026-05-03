package com.example.mahasiswaapp.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * SQLiteOpenHelper — mengelola database lokal untuk data mahasiswa.
 * Menyediakan operasi CRUD: Create, Read, Update, Delete.
 */
class MahasiswaDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME    = "mahasiswa_db.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_NAME   = "mahasiswa"
        const val COL_ID       = "id"
        const val COL_NIM      = "nim"
        const val COL_NAMA     = "nama"
        const val COL_JURUSAN  = "jurusan"
        const val COL_IPK      = "ipk"
    }

    // ── DDL ──────────────────────────────────────────────────────
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_NAME (
                $COL_ID      INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NIM     TEXT    NOT NULL UNIQUE,
                $COL_NAMA    TEXT    NOT NULL,
                $COL_JURUSAN TEXT    NOT NULL,
                $COL_IPK     REAL    DEFAULT 0.0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // ── CREATE ───────────────────────────────────────────────────
    fun insertMahasiswa(mahasiswa: Mahasiswa): Long {
        val values = ContentValues().apply {
            put(COL_NIM,     mahasiswa.nim)
            put(COL_NAMA,    mahasiswa.nama)
            put(COL_JURUSAN, mahasiswa.jurusan)
            put(COL_IPK,     mahasiswa.ipk)
        }
        return writableDatabase.insert(TABLE_NAME, null, values)
    }

    // ── READ (semua data) ─────────────────────────────────────────
    fun getAllMahasiswa(): List<Mahasiswa> {
        val list = mutableListOf<Mahasiswa>()
        val cursor = readableDatabase.query(
            TABLE_NAME, null, null, null, null, null, "$COL_NAMA ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list += Mahasiswa(
                    id       = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                    nim      = it.getString(it.getColumnIndexOrThrow(COL_NIM)),
                    nama     = it.getString(it.getColumnIndexOrThrow(COL_NAMA)),
                    jurusan  = it.getString(it.getColumnIndexOrThrow(COL_JURUSAN)),
                    ipk      = it.getDouble(it.getColumnIndexOrThrow(COL_IPK))
                )
            }
        }
        return list
    }

    // ── READ (cari berdasarkan nama/nim) ──────────────────────────
    fun searchMahasiswa(query: String): List<Mahasiswa> {
        val list = mutableListOf<Mahasiswa>()
        val cursor = readableDatabase.query(
            TABLE_NAME, null,
            "$COL_NAMA LIKE ? OR $COL_NIM LIKE ?",
            arrayOf("%$query%", "%$query%"),
            null, null, "$COL_NAMA ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list += Mahasiswa(
                    id       = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                    nim      = it.getString(it.getColumnIndexOrThrow(COL_NIM)),
                    nama     = it.getString(it.getColumnIndexOrThrow(COL_NAMA)),
                    jurusan  = it.getString(it.getColumnIndexOrThrow(COL_JURUSAN)),
                    ipk      = it.getDouble(it.getColumnIndexOrThrow(COL_IPK))
                )
            }
        }
        return list
    }

    // ── UPDATE ────────────────────────────────────────────────────
    fun updateMahasiswa(mahasiswa: Mahasiswa): Int {
        val values = ContentValues().apply {
            put(COL_NIM,     mahasiswa.nim)
            put(COL_NAMA,    mahasiswa.nama)
            put(COL_JURUSAN, mahasiswa.jurusan)
            put(COL_IPK,     mahasiswa.ipk)
        }
        return writableDatabase.update(
            TABLE_NAME, values, "$COL_ID = ?", arrayOf(mahasiswa.id.toString())
        )
    }

    // ── DELETE ────────────────────────────────────────────────────
    fun deleteMahasiswa(id: Long): Int =
        writableDatabase.delete(TABLE_NAME, "$COL_ID = ?", arrayOf(id.toString()))
}
