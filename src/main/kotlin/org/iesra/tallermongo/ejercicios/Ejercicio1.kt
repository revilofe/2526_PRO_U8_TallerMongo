package org.iesra.tallermongo.ejercicios

import org.iesra.tallermongo.DatabaseManager
import org.iesra.tallermongo.config.MongoConfig
import org.iesra.tallermongo.connection.MongoConnection

/**
 * Solución del ejercicio 1: explorar cómo MongoDB crea bases de datos.
 *
 * MongoDB no muestra una base de datos vacía. Primero se selecciona `academia`,
 * después se inserta un documento temporal para materializarla y finalmente se elimina.
 */
fun main() {
    MongoConnection(MongoConfig.fromEnvironment()).use { connection ->
        val databaseManager = DatabaseManager(connection.client())

        println("Bases de datos iniciales: ${databaseManager.listDatabaseNames()}")

        databaseManager.selectDatabase("academia")
        println("¿Aparece academia antes de insertar datos? ${"academia" in databaseManager.listDatabaseNames()}")

        databaseManager.materializeDatabase("academia")
        println("¿Aparece academia después de materializarla? ${"academia" in databaseManager.listDatabaseNames()}")

        databaseManager.dropDatabase("academia")
        println("¿Aparece academia después de eliminarla? ${"academia" in databaseManager.listDatabaseNames()}")
    }
}
