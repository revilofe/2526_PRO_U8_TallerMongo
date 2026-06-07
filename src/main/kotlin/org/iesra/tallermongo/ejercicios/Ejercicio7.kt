package org.iesra.tallermongo.ejercicios

import com.mongodb.client.model.Filters.and
import com.mongodb.client.model.Filters.eq
import com.mongodb.client.model.Filters.lte
import com.mongodb.client.model.Updates.inc
import com.mongodb.client.model.Updates.set
import org.bson.Document
import org.bson.types.ObjectId
import org.iesra.tallermongo.DatabaseManager
import org.iesra.tallermongo.config.MongoConfig
import org.iesra.tallermongo.connection.MongoConnection

/** Director de la mediateca. */
data class Director(
    val _id: String = ObjectId().toHexString(),
    val nombre: String,
    val pais: String,
)

/** Película relacionada con su director mediante `directorId`. */
data class Pelicula(
    val _id: String = ObjectId().toHexString(),
    val titulo: String,
    val directorId: String,
    val genero: String,
    val anio: Int,
    val copias: Int,
    val disponible: Boolean = true,
)

/** Usuario que puede tomar prestadas películas. */
data class UsuarioMediateca(
    val _id: String = ObjectId().toHexString(),
    val nombre: String,
    val email: String,
)

/** Préstamo relacionado con una película y un usuario mediante sus identificadores. */
data class PrestamoPelicula(
    val _id: String = ObjectId().toHexString(),
    val peliculaId: String,
    val usuarioId: String,
    val fechaPrestamo: String,
    val devuelto: Boolean = false,
)

/**
 * Solución del ejercicio 7: proyecto integrado de mediateca.
 *
 * La solución combina referencias por `_id`, filtros directos, agregaciones con
 * `$lookup`, actualizaciones y borrados. Consulta `solucion-eje7.md` para ver la
 * explicación completa de las decisiones de modelado.
 */
fun main() {
    MongoConnection(MongoConfig.fromEnvironment()).use { connection ->
        val database = DatabaseManager(connection.client()).selectDatabase("mediateca_digital")
        val directores = database.getCollection<Director>("directores")
        val peliculas = database.getCollection<Pelicula>("peliculas")
        val usuarios = database.getCollection<UsuarioMediateca>("usuarios")
        val prestamos = database.getCollection<PrestamoPelicula>("prestamos")

        directores.drop()
        peliculas.drop()
        usuarios.drop()
        prestamos.drop()

        val bong = Director(nombre = "Bong Joon-ho", pais = "Corea del Sur")
        val nolan = Director(nombre = "Christopher Nolan", pais = "Reino Unido")
        val gerwig = Director(nombre = "Greta Gerwig", pais = "Estados Unidos")
        directores.insertMany(listOf(bong, nolan, gerwig))

        val parasitos = Pelicula(titulo = "Parásitos", directorId = bong._id, genero = "Thriller", anio = 2019, copias = 3)
        val laAsistenta = Pelicula(titulo = "La asistenta", directorId = bong._id, genero = "Drama", anio = 2016, copias = 2)
        val origen = Pelicula(titulo = "Origen", directorId = nolan._id, genero = "Ciencia ficción", anio = 2010, copias = 4)
        val dunkerque = Pelicula(titulo = "Dunkerque", directorId = nolan._id, genero = "Bélica", anio = 2017, copias = 1)
        val barbie = Pelicula(titulo = "Barbie", directorId = gerwig._id, genero = "Comedia", anio = 2023, copias = 5)
        peliculas.insertMany(listOf(parasitos, laAsistenta, origen, dunkerque, barbie))

        val ana = UsuarioMediateca(nombre = "Ana García", email = "ana@example.com")
        val luis = UsuarioMediateca(nombre = "Luis Martín", email = "luis@example.com")
        val maria = UsuarioMediateca(nombre = "María López", email = "maria@example.com")
        usuarios.insertMany(listOf(ana, luis, maria))

        val prestamosIniciales = listOf(
            PrestamoPelicula(peliculaId = laAsistenta._id, usuarioId = ana._id, fechaPrestamo = "2026-05-10"),
            PrestamoPelicula(peliculaId = laAsistenta._id, usuarioId = luis._id, fechaPrestamo = "2026-05-11"),
            PrestamoPelicula(peliculaId = origen._id, usuarioId = maria._id, fechaPrestamo = "2026-05-12"),
            PrestamoPelicula(peliculaId = barbie._id, usuarioId = ana._id, fechaPrestamo = "2026-05-13"),
        )
        prestamos.insertMany(prestamosIniciales)

        val peliculasDeBong = peliculas.find(eq(Pelicula::directorId.name, bong._id)).toList()
        val prestamosPendientesDeAna = prestamos
            .find(and(eq(PrestamoPelicula::usuarioId.name, ana._id), eq(PrestamoPelicula::devuelto.name, false)))
            .toList()

        val prestamosConPelicula = prestamos.aggregate<Document>(
            listOf(
                lookupStage("peliculas", PrestamoPelicula::peliculaId.name, "_id", "pelicula"),
                Document("\$unwind", "\$pelicula"),
            ),
        ).toList()

        val peliculasConDirector = peliculas.aggregate<Document>(
            listOf(
                lookupStage("directores", Pelicula::directorId.name, "_id", "director"),
                Document("\$unwind", "\$director"),
            ),
        ).toList()

        prestamos.updateOne(
            and(
                eq(PrestamoPelicula::usuarioId.name, ana._id),
                eq(PrestamoPelicula::peliculaId.name, barbie._id),
            ),
            set(PrestamoPelicula::devuelto.name, true),
        )
        peliculas.updateOne(eq(Pelicula::_id.name, origen._id), inc(Pelicula::copias.name, -1))
        peliculas.updateMany(lte(Pelicula::copias.name, 0), set(Pelicula::disponible.name, false))
        prestamos.deleteMany(eq(PrestamoPelicula::peliculaId.name, laAsistenta._id))

        println("Películas de Bong Joon-ho: $peliculasDeBong")
        println("Préstamos pendientes de Ana García: $prestamosPendientesDeAna")
        println("Préstamos con película: $prestamosConPelicula")
        println("Películas con director: $peliculasConDirector")
        println("Directores: ${directores.countDocuments()}")
        println("Películas: ${peliculas.countDocuments()}")
        println("Usuarios: ${usuarios.countDocuments()}")
        println("Préstamos: ${prestamos.countDocuments()}")
    }
}

private fun lookupStage(from: String, localField: String, foreignField: String, alias: String): Document = Document(
    "\$lookup",
    Document("from", from)
        .append("localField", localField)
        .append("foreignField", foreignField)
        .append("as", alias),
)
