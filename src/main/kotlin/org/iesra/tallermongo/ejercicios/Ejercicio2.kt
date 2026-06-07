package org.iesra.tallermongo.ejercicios

import org.iesra.tallermongo.CollectionManager
import org.iesra.tallermongo.DatabaseManager
import org.iesra.tallermongo.config.MongoConfig
import org.iesra.tallermongo.connection.MongoConnection

/**
 * Solución del ejercicio 2: gestionar colecciones de una biblioteca.
 *
 * La solución crea tres colecciones, renombra `socios` a `usuarios`, elimina
 * `autores` y muestra el estado final de la base de datos `biblioteca`.
 */
fun main() {
    MongoConnection(MongoConfig.fromEnvironment()).use { connection ->
        val databaseManager = DatabaseManager(connection.client())
        val database = databaseManager.selectDatabase("biblioteca")
        val collections = CollectionManager(database)

        collections.createCollectionIfMissing("libros")
        collections.createCollectionIfMissing("autores")
        collections.createCollectionIfMissing("socios")

        println("Colecciones iniciales: ${collections.listCollectionNames()}")

        collections.renameCollection("socios", "usuarios")
        collections.dropCollection("autores")

        println("Colecciones finales: ${collections.listCollectionNames()}")
    }
}
