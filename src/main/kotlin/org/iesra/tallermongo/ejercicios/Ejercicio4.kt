package org.iesra.tallermongo.ejercicios

import org.iesra.tallermongo.config.MongoConfig
import org.iesra.tallermongo.connection.MongoConnection
import org.iesra.tallermongo.model.Product
import org.iesra.tallermongo.repository.MongoProductRepository
import org.iesra.tallermongo.service.ProductService

/**
 * Solución del ejercicio 4: actualizar inventario de productos.
 *
 * La solución prepara datos de partida para que el ejercicio pueda ejecutarse de
 * forma independiente, sin depender de haber lanzado antes el ejercicio 3.
 */
fun main() {
    MongoConnection(MongoConfig.fromEnvironment()).use { connection ->
        val productos = connection.database().getCollection<Product>("productos")
        val productService = ProductService(MongoProductRepository(productos))

        productos.drop()
        productService.registerMany(productosIniciales())

        println("Precio actualizado: ${productService.updatePrice("Libro Kotlin", 29.95)}")
        println("Descuentos aplicados: ${productService.applyDiscountByCategory("electronica", 10)}")
        println("Stocks incrementados: ${productService.increaseStockByCategory("libros", 50)}")

        productService.upsert(
            Product(nombre = "Auriculares", precio = 89.99, stock = 60, categoria = "electronica"),
        )

        println("Descuentos eliminados: ${productService.removeDiscounts()}")
        println("Inventario final:")
        productService.findAll().forEach(::println)
    }
}

private fun productosIniciales(): List<Product> = listOf(
    Product(nombre = "Libro Kotlin", precio = 34.95, stock = 20, categoria = "libros"),
    Product(nombre = "Smartphone", precio = 499.0, stock = 30, categoria = "electronica"),
    Product(nombre = "Camiseta", precio = 19.99, stock = 150, categoria = "ropa"),
    Product(nombre = "Tablet", precio = 299.0, stock = 45, categoria = "electronica"),
    Product(nombre = "Zapatillas", precio = 65.0, stock = 80, categoria = "ropa"),
)
