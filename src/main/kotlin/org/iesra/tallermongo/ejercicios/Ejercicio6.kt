package org.iesra.tallermongo.ejercicios

import com.mongodb.client.model.Filters.and
import com.mongodb.client.model.Filters.eq
import com.mongodb.client.model.Updates.set
import org.bson.types.ObjectId
import org.iesra.tallermongo.DatabaseManager
import org.iesra.tallermongo.config.MongoConfig
import org.iesra.tallermongo.connection.MongoConnection

/** Empresa de la agenda profesional del ejercicio 6. */
data class Empresa(
    val _id: String = ObjectId().toHexString(),
    val nombre: String,
    val sector: String,
)

/** Contacto relacionado con una empresa mediante `empresaId`. */
data class Contacto(
    val _id: String = ObjectId().toHexString(),
    val nombre: String,
    val telefono: String,
    val email: String,
    val empresaId: String,
)

/** Reunión que puede tener varios contactos participantes mediante `contactoIds`. */
data class Reunion(
    val _id: String = ObjectId().toHexString(),
    val contactoIds: List<String>,
    val fecha: String,
    val asunto: String,
    val realizada: Boolean = false,
)

/**
 * Solución del ejercicio 6: agenda profesional con referencias por `_id`.
 *
 * La clave didáctica es no relacionar documentos por nombres editables. `Contacto`
 * usa `empresaId`, y `Reunion` guarda la lista `contactoIds`.
 */
fun main() {
    MongoConnection(MongoConfig.fromEnvironment()).use { connection ->
        val database = DatabaseManager(connection.client()).selectDatabase("agenda_profesional")
        val empresas = database.getCollection<Empresa>("empresas")
        val contactos = database.getCollection<Contacto>("contactos")
        val reuniones = database.getCollection<Reunion>("reuniones")

        empresas.drop()
        contactos.drop()
        reuniones.drop()

        val ies = Empresa(nombre = "IES Ribera del Arga", sector = "Educación")
        val editorial = Empresa(nombre = "Editorial Norte", sector = "Publicación")
        val consultora = Empresa(nombre = "Data Norte", sector = "Consultoría")
        empresas.insertMany(listOf(ies, editorial, consultora))

        val ana = Contacto(nombre = "Ana García", telefono = "600111222", email = "ana@iesra.example", empresaId = ies._id)
        val luis = Contacto(nombre = "Luis Martín", telefono = "600222333", email = "luis@editorial.example", empresaId = editorial._id)
        val maria = Contacto(nombre = "María López", telefono = "600333444", email = "maria@datanorte.example", empresaId = consultora._id)
        contactos.insertMany(listOf(ana, luis, maria))

        val revisionProyecto = Reunion(
            contactoIds = listOf(ana._id, maria._id),
            fecha = "2026-05-18",
            asunto = "Revisión del proyecto MongoDB",
        )
        val reunionEditorial = Reunion(
            contactoIds = listOf(luis._id),
            fecha = "2026-05-20",
            asunto = "Material didáctico",
        )
        reuniones.insertMany(listOf(revisionProyecto, reunionEditorial))

        val contactosDelInstituto = contactos.find(eq(Contacto::empresaId.name, ies._id)).toList()
        val reunionesPendientesDeAna = reuniones
            .find(and(eq(Reunion::contactoIds.name, ana._id), eq(Reunion::realizada.name, false)))
            .toList()

        reuniones.updateOne(eq(Reunion::_id.name, revisionProyecto._id), set(Reunion::realizada.name, true))
        reuniones.deleteMany(eq(Reunion::realizada.name, true))

        println("Contactos del instituto: $contactosDelInstituto")
        println("Reuniones pendientes de Ana: $reunionesPendientesDeAna")
        println("Empresas: ${empresas.countDocuments()}")
        println("Contactos: ${contactos.countDocuments()}")
        println("Reuniones: ${reuniones.countDocuments()}")
    }
}
