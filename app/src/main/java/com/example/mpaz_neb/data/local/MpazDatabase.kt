package com.example.mpaz_neb.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de datos local de la app (Room sobre SQLite), archivo "mpaz_neb.db".
 * Se crea una sola vez (patrón Singleton) y se comparte en toda la app.
 */
@Database(
    entities = [ResultadoLocalEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MpazDatabase : RoomDatabase() {

    abstract fun resultadoLocalDao(): ResultadoLocalDao

    companion object {
        @Volatile
        private var instancia: MpazDatabase? = null

        fun obtener(context: Context): MpazDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    MpazDatabase::class.java,
                    "mpaz_neb.db"
                ).build().also { instancia = it }
            }
    }
}
