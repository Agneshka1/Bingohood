package pl.bingohood.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    NavigationBar(
        modifier = modifier
    ) {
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

@Composable
private fun BottomBarItem(
    item: NavigationElement,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = NavigationBarItemDefaults.colors(
        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    )

    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier.selectable(
            selected = selected,
            interactionSource = interactionSource,
            indication = null,
            role = Role.Tab,
            onClick = onClick
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    color = if (selected) colors.selectedIndicatorColor else Color.Transparent
                )
                .indication(interactionSource, ripple()),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(item.icon),
                contentDescription = null,
                tint = if (selected) colors.selectedIconColor else colors.unselectedIconColor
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

