package com.example.mpaz_neb.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad de Room: cada fila es un intento terminado en ESTE dispositivo.
 * Room crea la tabla "resultados_locales" en SQLite a partir de esta clase.
 *
 * Se guarda aunque no haya conexión con los microservicios: el historial
 * completo de las sesiones vive en ms-sesiones (base de datos externa) y
 * esta tabla es la copia local del dispositivo.
 */
@Entity(
    tableName = "resultados_locales",
    indices = [Index(value = ["modulo", "fecha"])]
)
data class ResultadoLocalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // "LECTURA" o "MATEMATICA"
    @ColumnInfo(name = "modulo")
    val modulo: String,

    @ColumnInfo(name = "aciertos")
    val aciertos: Int,

    @ColumnInfo(name = "total")
    val total: Int,

    // Fecha en milisegundos
    @ColumnInfo(name = "fecha")
    val fecha: Long
)
