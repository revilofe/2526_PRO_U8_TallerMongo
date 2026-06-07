# Solución del ejercicio 7. Mediateca con relaciones por `_id`

## Objetivo

Vas a resolver el proyecto integrado de mediateca usando cuatro colecciones: `directores`, `peliculas`, `usuarios` y `prestamos`.

La clave del ejercicio es modelar las relaciones con referencias por `_id`, no con nombres o títulos. Así evitas depender de campos que pueden cambiar o repetirse.

## Archivo de solución

La solución ejecutable está en:

```text
src/main/kotlin/org/iesra/tallermongo/ejercicios/Ejercicio7.kt
```

Antes de ejecutarla, define las variables de entorno de conexión:

```text
export MONGODB_URI="mongodb+srv://usuario:password@cluster.mongodb.net/"
export MONGODB_DATABASE="taller_mongo"
```

Aunque `MONGODB_DATABASE` exista, este ejercicio selecciona explícitamente la base de datos `mediateca_digital`, tal como pide el enunciado.

## Modelo usado

La solución define estos modelos dentro de `Ejercicio7.kt`:

```kotlin
data class Director(
    val _id: String = ObjectId().toHexString(),
    val nombre: String,
    val pais: String,
)
```

```kotlin
data class Pelicula(
    val _id: String = ObjectId().toHexString(),
    val titulo: String,
    val directorId: String,
    val genero: String,
    val anio: Int,
    val copias: Int,
    val disponible: Boolean = true,
)
```

```kotlin
data class UsuarioMediateca(
    val _id: String = ObjectId().toHexString(),
    val nombre: String,
    val email: String,
)
```

```kotlin
data class PrestamoPelicula(
    val _id: String = ObjectId().toHexString(),
    val peliculaId: String,
    val usuarioId: String,
    val fechaPrestamo: String,
    val devuelto: Boolean = false,
)
```

## Relaciones

Las referencias quedan así:

```text
Pelicula.directorId -> Director._id
PrestamoPelicula.peliculaId -> Pelicula._id
PrestamoPelicula.usuarioId -> UsuarioMediateca._id
```

Esto es importante porque `nombre`, `titulo` o `email` son datos de negocio editables. El `_id` es el identificador estable del documento.

## Pasos implementados

1. Se selecciona la base de datos `mediateca_digital`.
2. Se obtienen las colecciones tipadas `directores`, `peliculas`, `usuarios` y `prestamos`.
3. Se limpian las colecciones para que la ejecución sea repetible.
4. Se insertan los datos iniciales obligatorios del enunciado.
5. Se consultan las películas de `Bong Joon-ho` filtrando por `directorId`.
6. Se consultan los préstamos pendientes de `Ana García` filtrando por `usuarioId` y `devuelto`.
7. Se ejecuta un `$lookup` para mostrar préstamos junto con los datos de la película.
8. Se ejecuta otro `$lookup` para mostrar películas junto con los datos del director.
9. Se marca como devuelto el préstamo de `Ana García` de la película `Barbie`.
10. Se decrementan en 1 las copias de `Origen`.
11. Se marcan como no disponibles las películas con `copias <= 0`.
12. Se eliminan los préstamos de `La asistenta`.
13. Se muestra el recuento final de cada colección.

## Consultas clave

Para recuperar las películas de un director, primero usas su `_id`:

```kotlin
val peliculasDeBong = peliculas.find(eq(Pelicula::directorId.name, bong._id)).toList()
```

Para recuperar los préstamos pendientes de una persona, combinas dos filtros:

```kotlin
val prestamosPendientesDeAna = prestamos
    .find(and(eq(PrestamoPelicula::usuarioId.name, ana._id), eq(PrestamoPelicula::devuelto.name, false)))
    .toList()
```

Para combinar datos de varias colecciones, usas `$lookup`. La solución lo encapsula en `lookupStage` para no repetir la misma estructura BSON:

```kotlin
private fun lookupStage(from: String, localField: String, foreignField: String, alias: String): Document = Document(
    "\$lookup",
    Document("from", from)
        .append("localField", localField)
        .append("foreignField", foreignField)
        .append("as", alias),
)
```

## Resultado esperado

Al ejecutar `Ejercicio7.kt`, debes ver:

- las películas dirigidas por `Bong Joon-ho`
- los préstamos pendientes de `Ana García`
- préstamos enriquecidos con los datos de su película mediante `$lookup`
- películas enriquecidas con los datos de su director mediante `$lookup`
- el recuento final de `directores`, `peliculas`, `usuarios` y `prestamos`

## Decisión importante

La solución borra las colecciones al inicio con `drop()` para que puedas ejecutar el ejercicio varias veces y obtener un resultado limpio. En una aplicación real no borrarías datos de producción de esta forma; aquí se hace porque es un ejercicio controlado de taller.
