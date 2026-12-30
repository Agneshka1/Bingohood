package pl.bingohood.app.gameplay.location

import pl.bingohood.app.model.BoardPlace
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val EARTH_RADIUS_METRES = 6_371_000

fun isAtCorrectLocation(boardPlace: BoardPlace, userLat: Double, userLon: Double) : Boolean {
    val placeLatRadians = Math.toRadians(boardPlace.lat)
    val userLatRadians = Math.toRadians(userLat)

    val latDelta = Math.toRadians(boardPlace.lat - userLat)
    val lonDelta = Math.toRadians(boardPlace.lon - userLon)

    val a = sin(latDelta / 2) * sin(latDelta / 2) +
            cos(userLatRadians) * cos(placeLatRadians) *
            sin(lonDelta / 2) * sin(lonDelta / 2)

    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    val distance = EARTH_RADIUS_METRES * c

    return distance <= boardPlace.radiusMetres
}