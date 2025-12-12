package com.denisijcu.nemesismobile

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// 1. DEFINIMOS LA ESTRUCTURA DEL DATO (Modelo)
data class AttackLog(
    val id: Int = 0,
    val timestamp: String,
    val payload: String,
    val attackType: String,
    val threatLevel: String,
    val evidenceHash: String,
    val aiReport: String?
)

// 2. EL GESTOR DE LA BASE DE DATOS (SQLITE PURO)
class NemesisDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "nemesis_vault.db"
        private const val DATABASE_VERSION = 1

        // Nombres de la Tabla y Columnas
        const val TABLE_LOGS = "attack_logs"
        const val COL_ID = "id"
        const val COL_TIME = "timestamp"
        const val COL_PAYLOAD = "payload"
        const val COL_TYPE = "attack_type"
        const val COL_THREAT = "threat_level"
        const val COL_HASH = "evidence_hash"
        const val COL_AI = "ai_report"
    }

    // Se ejecuta la primera vez para crear la tabla
    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_LOGS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TIME TEXT,
                $COL_PAYLOAD TEXT,
                $COL_TYPE TEXT,
                $COL_THREAT TEXT,
                $COL_HASH TEXT,
                $COL_AI TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LOGS")
        onCreate(db)
    }

    // --- FUNCIÓN: INSERTAR UN CRIMEN ---
    fun insertLog(log: AttackLog) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_TIME, log.timestamp)
            put(COL_PAYLOAD, log.payload)
            put(COL_TYPE, log.attackType)
            put(COL_THREAT, log.threatLevel)
            put(COL_HASH, log.evidenceHash)
            put(COL_AI, log.aiReport)
        }
        db.insert(TABLE_LOGS, null, values)
        db.close()
    }

    // --- FUNCIÓN: LEER EL EXPEDIENTE COMPLETO ---
    fun getAllLogs(): List<AttackLog> {
        val logs = mutableListOf<AttackLog>()
        val db = this.readableDatabase
        // Leemos de atrás hacia adelante (DESC) para ver lo más reciente primero
        val cursor = db.rawQuery("SELECT * FROM $TABLE_LOGS ORDER BY $COL_ID DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val log = AttackLog(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    timestamp = cursor.getString(cursor.getColumnIndexOrThrow(COL_TIME)),
                    payload = cursor.getString(cursor.getColumnIndexOrThrow(COL_PAYLOAD)),
                    attackType = cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                    threatLevel = cursor.getString(cursor.getColumnIndexOrThrow(COL_THREAT)),
                    evidenceHash = cursor.getString(cursor.getColumnIndexOrThrow(COL_HASH)),
                    aiReport = if (cursor.isNull(cursor.getColumnIndexOrThrow(COL_AI))) null else cursor.getString(cursor.getColumnIndexOrThrow(COL_AI))
                )
                logs.add(log)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return logs
    }
    // --- FUNCIÓN: PURGAR BÓVEDA (BORRAR TODO) ---
    fun clearAllLogs() {
        val db = this.writableDatabase
        db.delete(TABLE_LOGS, null, null)
        db.close()
    }
}