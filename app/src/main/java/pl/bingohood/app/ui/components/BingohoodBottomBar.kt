package pl.bingohood.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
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
    Column(
        modifier = modifier
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        NavigationBar {
            NavigationElement.entries.forEach { item ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    BottomBarItem(
                        item = item,
                        selected = isCurrentRoute(currentDestination, item.route),
                        onClick = {
                            if (canSwitchScreen(currentDestination, item.route)) {
                                onNavigate(item.route)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    item: NavigationElement,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = NavigationBarItemDefaults.colors()

    Column(
        modifier = Modifier.selectable(
            selected = selected,
            interactionSource = null,
            indication = null,
            role = Role.Tab,
            onClick = onClick
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier.size(width = 64.dp, height = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(item.icon),
                contentDescription = null,
                tint = if (selected) colors.selectedTextColor else colors.unselectedTextColor
            )
        }

        Text(
            text = item.label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.selectedTextColor else colors.unselectedTextColor
        )
    }
}

private fun canSwitchScreen(currentDestination: NavDestination?, required: Route) : Boolean {
    return currentDestination?.hasRoute(required::class) == false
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

