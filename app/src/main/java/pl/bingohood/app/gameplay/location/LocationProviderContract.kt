package pl.bingohood.app.gameplay.location

interface LocationProviderContract {
    fun isLocationEnabled(): Boolean
    suspend fun getUserLocation() : UserLocation?
}