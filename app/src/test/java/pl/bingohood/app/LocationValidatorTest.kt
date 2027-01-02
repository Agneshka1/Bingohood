package pl.bingohood.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.bingohood.app.gameplay.location.UserLocation
import pl.bingohood.app.gameplay.location.isAtCorrectLocation
import pl.bingohood.app.model.BoardPlace

private const val PLACE_LAT = 54.3498
private const val PLACE_LON = 18.6485

class LocationValidatorTest {

    private val place = BoardPlace(
        id = "test-place",
        name = "Test Place",
        lat = PLACE_LAT,
        lon = PLACE_LON,
        radiusMetres = 50,
        visited = false,
        positionIndex = 0
    )

    @Test
    fun `0 m away with 50 m radius is accepted`() {
        assertTrue(isAtCorrectLocation(place, UserLocation(PLACE_LAT, PLACE_LON)))
    }

    @Test
    fun `44 m away with 50 m radius is accepted`() {
        assertTrue(isAtCorrectLocation(place, UserLocation(PLACE_LAT + 0.0004, PLACE_LON)))
    }

    @Test
    fun `45 m away with 50 m radius is accepted`() {
        assertTrue(isAtCorrectLocation(place, UserLocation(PLACE_LAT, PLACE_LON + 0.0007)))
    }

    @Test
    fun `56 m away with 50 m radius is rejected`() {
        assertFalse(isAtCorrectLocation(place, UserLocation(PLACE_LAT + 0.0005, PLACE_LON)))
    }

    @Test
    fun `58 m away with 50 m radius is rejected`() {
        assertFalse(isAtCorrectLocation(place, UserLocation(PLACE_LAT, PLACE_LON + 0.0009)))
    }

    @Test
    fun `user in another city is rejected`() {
        assertFalse(isAtCorrectLocation(place, UserLocation(52.2297, 21.0122)))
    }
}
