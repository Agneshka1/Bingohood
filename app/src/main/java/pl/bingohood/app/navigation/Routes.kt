package pl.bingohood.app.navigation

import kotlinx.serialization.Serializable

@Serializable
object BoardRoute : Route

@Serializable
object GuideRoute : Route

@Serializable
object StatsRoute : Route

@Serializable
object AchievementsRoute : Route

@Serializable
data class PlacePhotoRoute(val id: String) : Route