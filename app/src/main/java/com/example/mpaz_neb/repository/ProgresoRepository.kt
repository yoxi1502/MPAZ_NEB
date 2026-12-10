package com.example.mpaz_neb.repository

import android.content.Context
import com.example.mpaz_neb.data.local.MpazDatabase
import com.example.mpaz_neb.data.local.ResultadoLocalDao
import com.example.mpaz_neb.data.local.ResultadoLocalEntity
import com.example.mpaz_neb.model.ModuloActividad
import com.example.mpaz_neb.model.ProgresoUiState
import com.example.mpaz_neb.model.ResultadoActividad
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Resultados guardados en ESTE dispositivo con Room (persistencia local).
 * El historial completo de las sesiones se guarda en el microservicio ms-sesiones
 * (persistencia externa): así queda claro qué vive en el celular y qué en el servidor.
 *
 * Recibe el DAO por constructor para poder reemplazarlo en las pruebas unitarias.
 */
class ProgresoRepository(
    private val dao: ResultadoLocalDao,
    private val reloj: () -> Long = System::currentTimeMillis
) {

    /** Constructor que usa la app: obtiene el DAO de la base de datos Room. */
    constructor(context: Context) : this(MpazDatabase.obtener(context).resultadoLocalDao())

    /** Último resultado de cada módulo y cuántos intentos hay guardados; se actualiza solo. */
    val progreso: Flow<ProgresoUiState> = combine(
        dao.ultimoDelModulo(ModuloActividad.LECTURA.name),
        dao.ultimoDelModulo(ModuloActividad.MATEMATICA.name),
        dao.contar()
    ) { lectura, matematica, cantidad ->
        ProgresoUiState(
            lectura = lectura?.aResultado(),
            matematica = matematica?.aResultado(),
            intentosLocales = cantidad,
            cargando = false
        )
    }

    suspend fun guardarLectura(aciertos: Int, total: Int) =
        guardar(ModuloActividad.LECTURA, aciertos, total)

    suspend fun guardarMatematica(aciertos: Int, total: Int) =
        guardar(ModuloActividad.MATEMATICA, aciertos, total)

    /** Borra los resultados de este dispositivo; devuelve cuántos se eliminaron. */
    suspend fun borrarResultadosLocales(): Int = dao.borrarTodo()

    private suspend fun guardar(modulo: ModuloActividad, aciertos: Int, total: Int) {
        require(total > 0 && aciertos in 0..total) { "Resultado fuera de rango: $aciertos de $total" }
        dao.insertar(
            ResultadoLocalEntity(modulo = modulo.name, aciertos = aciertos, total = total, fecha = reloj())
        )
    }

    private fun ResultadoLocalEntity.aResultado() =
        ResultadoActividad(aciertos = aciertos, total = total, fecha = fecha)
}
