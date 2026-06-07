package org.iesra.tallermongo.ejercicios

import com.mongodb.client.model.Projections.excludeId
import com.mongodb.client.model.Projections.fields
import com.mongodb.client.model.Projections.include
import com.mongodb.client.model.Sorts.ascending
import org.bson.Document
import org.iesra.tallermongo.config.MongoConfig
import org.iesra.tallermongo.connection.MongoConnection
import org.iesra.tallermongo.model.Product
import org.iesra.tallermongo.repository.MongoProductRepository
import org.iesra.tallermongo.service.ProductService

/**
 * Solución del ejercicio 3: insertar y consultar productos.
 *
 * Se usa una colección tipada para las operaciones principales y una colección
 * `Document` para la proyección parcial, porque el resultado ya no contiene todos
 * los campos necesarios para reconstruir un [Product] completo.
 */
fun main() {
    MongoConnection(MongoConfig.fromEnvironment()).use { connection ->
        val database = connection.database()
        val productos = database.getCollection<Product>("productos")
        val productService = ProductService(MongoProductRepository(productos))

        productos.drop()

        productService.register(
            Product(nombre = "Libro Kotlin", precio = 34.95, stock = 20, categoria = "libros"),
        )

        productService.registerMany(
            listOf(
                Product(nombre = "Smartphone", precio = 499.0, stock = 30, categoria = "electronica"),
                Product(nombre = "Camiseta", precio = 19.99, stock = 150, categoria = "ropa"),
                Product(nombre = "Tablet", precio = 299.0, stock = 45, categoria = "electronica"),
                Product(nombre = "Zapatillas", precio = 65.0, stock = 80, categoria = "ropa"),
            ),
        )

        println("Todos los productos:")
        productService.findAll().forEach(::println)

        println("Productos con precio superior a 50 euros:")
        productService.findExpensiveProducts(50.0).forEach(::println)

        val resumen = database.getCollection<Document>("productos")
            .find()
            .projection(fields(include(Product::nombre.name, Product::precio.name), excludeId()))
            .sort(ascending(Product::precio.name))
            .toList()

        println("Resumen ordenado por precio:")
        resumen.forEach(::println)
    }
}
