package org.iesra.tallermongo.ejercicios

import org.iesra.tallermongo.config.MongoConfig
import org.iesra.tallermongo.connection.MongoConnection
import org.iesra.tallermongo.model.Autor
import org.iesra.tallermongo.model.Libro
import org.iesra.tallermongo.model.Prestamo
import org.iesra.tallermongo.repository.MongoLibraryRepository
import org.iesra.tallermongo.service.BibliotecaService

/**
 * Solución del ejercicio 5: biblioteca digital completa.
 *
 * El ejercicio usa el servicio del taller para que las validaciones queden en la
 * capa de aplicación y el código principal muestre la secuencia de trabajo.
 */
fun main() {
    MongoConnection(MongoConfig.fromEnvironment()).use { connection ->
        val database = connection.database()
        val autores = database.getCollection<Autor>("autores")
        val libros = database.getCollection<Libro>("libros")
        val prestamos = database.getCollection<Prestamo>("prestamos")

        autores.drop()
        libros.drop()
        prestamos.drop()

        val bibliotecaService = BibliotecaService(
            MongoLibraryRepository(autores = autores, libros = libros, prestamos = prestamos),
        )

        val autoresIniciales = listOf(
            Autor(nombre = "Miguel de Cervantes", nacionalidad = "Española", anioNacimiento = 1547),
            Autor(nombre = "Mary Shelley", nacionalidad = "Británica", anioNacimiento = 1797),
            Autor(nombre = "Frank Herbert", nacionalidad = "Estadounidense", anioNacimiento = 1920),
        )

        val librosIniciales = listOf(
            Libro(titulo = "El Quijote", autorNombre = "Miguel de Cervantes", anio = 1605, genero = "Novela", copias = 3),
            Libro(titulo = "Frankenstein", autorNombre = "Mary Shelley", anio = 1818, genero = "Ciencia ficción", copias = 2),
            Libro(titulo = "Dune", autorNombre = "Frank Herbert", anio = 1965, genero = "Ciencia ficción", copias = 4),
            Libro(titulo = "Novelas ejemplares", autorNombre = "Miguel de Cervantes", anio = 1613, genero = "Novela", copias = 1),
            Libro(titulo = "El último hombre", autorNombre = "Mary Shelley", anio = 1826, genero = "Ciencia ficción", copias = 1),
            Libro(titulo = "Mesías de Dune", autorNombre = "Frank Herbert", anio = 1969, genero = "Ciencia ficción", copias = 2),
        )

        val prestamosIniciales = listOf(
            Prestamo(usuario = "Ana García", libroTitulo = "El Quijote", fechaPrestamo = "2026-05-08"),
            Prestamo(usuario = "Luis Martín", libroTitulo = "Dune", fechaPrestamo = "2026-05-08"),
            Prestamo(usuario = "María López", libroTitulo = "Frankenstein", fechaPrestamo = "2026-05-08"),
        )

        bibliotecaService.registerAutores(autoresIniciales)
        bibliotecaService.registerLibros(librosIniciales)
        bibliotecaService.registerPrestamos(prestamosIniciales)

        println("Libros disponibles:")
        bibliotecaService.availableBooks().forEach(::println)

        println("Préstamos pendientes:")
        bibliotecaService.pendingLoans().forEach(::println)

        bibliotecaService.returnLoan(prestamosIniciales.first())
        bibliotecaService.updateAvailabilityWithoutCopies()
        bibliotecaService.deleteReturnedLoans()

        println("Recuento final: ${bibliotecaService.counts()}")
    }
}
