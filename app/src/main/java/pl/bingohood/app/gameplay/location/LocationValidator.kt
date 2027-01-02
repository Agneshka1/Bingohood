package pl.bingohood.app.gameplay.location

import pl.bingohood.app.model.BoardPlace
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val EARTH_RADIUS_METRES = 6_371_000

fun isAtCorrectLocation(boardPlace: BoardPlace, userLocation: UserLocation) : Boolean {
    val placeLatRadians = Math.toRadians(boardPlace.lat)
    val userLatRadians = Math.toRadians(userLocation.lat)

    val latDelta = Math.toRadians(boardPlace.lat - userLocation.lat)
    val lonDelta = Math.toRadians(boardPlace.lon - userLocation.lon)

    val a = sin(latDelta / 2) * sin(latDelta / 2) +
            cos(userLatRadians) * cos(placeLatRadians) *
            sin(lonDelta / 2) * sin(lonDelta / 2)

    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    val distance = EARTH_RADIUS_METRES * c

    return distance <= boardPlace.radiusMetres
}