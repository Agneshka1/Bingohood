package pl.bingohood.app.gameplay.location

interface LocationProviderContract {
    suspend fun getUserLocation() : UserLocation?
}