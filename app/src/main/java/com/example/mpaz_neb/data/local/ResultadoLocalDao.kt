package com.example.mpaz_neb.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) de Room: define las operaciones sobre la tabla
 * "resultados_locales". Room genera la implementación al compilar (KSP).
 * Las consultas que devuelven Flow avisan a la pantalla cada vez que la tabla cambia.
 */
@Dao
interface ResultadoLocalDao {

    /** INSERT: guarda un intento terminado y devuelve su id. */
    @Insert
    suspend fun insertar(resultado: ResultadoLocalEntity): Long

    /** SELECT: último intento de un módulo (null si todavía no hay). */
    @Query("SELECT * FROM resultados_locales WHERE modulo = :modulo ORDER BY fecha DESC LIMIT 1")
    fun ultimoDelModulo(modulo: String): Flow<ResultadoLocalEntity?>

    /** SELECT: todos los intentos guardados, del más reciente al más antiguo. */
    @Query("SELECT * FROM resultados_locales ORDER BY fecha DESC")
    fun todos(): Flow<List<ResultadoLocalEntity>>

    /** SELECT COUNT: cuántos intentos hay guardados en el dispositivo. */
    @Query("SELECT COUNT(*) FROM resultados_locales")
    fun contar(): Flow<Int>

    /** DELETE: borra el historial local (no toca el historial del servidor). */
    @Query("DELETE FROM resultados_locales")
    suspend fun borrarTodo(): Int
}
