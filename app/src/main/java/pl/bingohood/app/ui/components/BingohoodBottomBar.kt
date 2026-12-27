package pl.bingohood.app.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import pl.bingohood.app.navigation.BoardRoute
import pl.bingohood.app.navigation.GuideRoute
import pl.bingohood.app.navigation.NavigationElement
import pl.bingohood.app.navigation.PlacePhotoRoute
import pl.bingohood.app.navigation.Route

@Composable
fun BingohoodBottomBar(
    currentDestination: NavDestination?,
    onNavigate: (Route) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
    ) {
        NavigationElement.entries.forEach { item ->
            NavigationBarItem(
                selected = isCurrentRoute(currentDestination, item.route),
                label = { Text(item.label) },
                icon = { Icon(painterResource(item.icon), contentDescription = null) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                ),
                onClick = {
                    onNavigate(item.route)
                }
            )
        }
    }
}

private fun isCurrentRoute(currentDestination: NavDestination?, required: Route) : Boolean {
    var isCurrentRoute = currentDestination?.hasRoute(required::class) == true

    if (required != BoardRoute) {
        return isCurrentRoute
    }

    if (currentDestination?.hasRoute(PlacePhotoRoute::class) == true ||
        currentDestination?.hasRoute(GuideRoute::class) == true) {
        isCurrentRoute = true
    }

    return isCurrentRoute
}

