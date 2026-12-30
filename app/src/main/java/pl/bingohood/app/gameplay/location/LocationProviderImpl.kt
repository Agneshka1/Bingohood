package pl.bingohood.app.gameplay.location

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

class LocationProviderImpl(private val context: Context) : LocationProviderContract {

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override suspend fun getUserLocation(): UserLocation? {
        val locationService = LocationServices.getFusedLocationProviderClient(context)

        try {
            val currentLocation = locationService.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null)
                .await() ?: return null

            val lat = currentLocation.latitude
            val lon = currentLocation.longitude
            return UserLocation(lat, lon)

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            return null
        }
    }
}