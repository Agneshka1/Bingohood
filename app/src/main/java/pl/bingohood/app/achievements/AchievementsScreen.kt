package pl.bingohood.app.achievements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import pl.bingohood.app.R
import pl.bingohood.app.ui.components.BingohoodHeader

data class AchievementUiModel(
    val id: String,
    val title: String,
    val description: String,
    val isUnlocked: Boolean,
    val iconRes: Int,
)

private val SampleAchievements = listOf(
    AchievementUiModel(
        id = "1",
        title = "Pierwsze kroki",
        description = "Odwiedź 1 miejsce",
        isUnlocked = true,
        iconRes = R.drawable.baseline_hiking_24,
    ),
    AchievementUiModel(
        id = "2",
        title = "Odkrywca",
        description = "Odwiedź 5 miejsc",
        isUnlocked = true,
        iconRes = R.drawable.baseline_explore_24,
    ),
    AchievementUiModel(
        id = "3",
        title = "Mistrz Bingo",
        description = "Zdobądź 1 Bingo",
        isUnlocked = true,
        iconRes = R.drawable.achievements,
    ),
    AchievementUiModel(
        id = "4",
        title = "Gdański Ekspert",
        description = "Odwiedź 30 miejsc",
        isUnlocked = false,
        iconRes = R.drawable.baseline_map_24,
    ),
    AchievementUiModel(
        id = "5",
        title = "Maratończyk",
        description = "Odwiedź 3 miejsca w jeden dzień",
        isUnlocked = false,
        iconRes = R.drawable.baseline_schedule_24,
    ),
    AchievementUiModel(
        id = "6",
        title = "Weteran Bingo",
        description = "Zdobądź 10 Bingo",
        isUnlocked = false,
        iconRes = R.drawable.baseline_workspace_premium_24,
    ),
)

@Composable
fun AchievementsScreen(
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            BingohoodHeader(subtitle = "Twoje odznaki")

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = "Osiągnięcia",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Zdobywaj odznaki za odkrywanie miasta!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(SampleAchievements, key = { it.id }) { achievement ->
                    AchievementCard(achievement = achievement)
                }
            }
        }
    }
}

@Composable
private fun AchievementCard(
    achievement: AchievementUiModel,
    modifier: Modifier = Modifier,
) {
    val isUnlocked = achievement.isUnlocked

    val containerColor = if (isUnlocked) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    }

    val borderColor = if (isUnlocked) {
        null
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    val elevation = if (isUnlocked) {
        CardDefaults.cardElevation(defaultElevation = 2.dp)
    } else {
        CardDefaults.cardElevation(defaultElevation = 0.dp)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = borderColor,
        elevation = elevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            AchievementBadge(achievement = achievement)

            Spacer(modifier = Modifier.height(10.dp))

            AchievementText(achievement = achievement)
        }
    }
}

@Composable
private fun AchievementBadge(
    achievement: AchievementUiModel,
    modifier: Modifier = Modifier,
) {
    val isUnlocked = achievement.isUnlocked

    Box(
        modifier = modifier.size(72.dp),
        contentAlignment = Alignment.Center,
    ) {
        val badgeBg = if (isUnlocked) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }

        val badgeBorder = if (isUnlocked) {
            BorderStroke(3.dp, MaterialTheme.colorScheme.secondary)
        } else {
            null
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(badgeBg)
                .then(
                    if (badgeBorder != null) {
                        Modifier.border(badgeBorder, CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            val iconTint = if (isUnlocked) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            }

            Icon(
                painter = painterResource(id = achievement.iconRes),
                contentDescription = achievement.title,
                tint = iconTint,
                modifier = Modifier.size(32.dp),
            )
        }

        if (isUnlocked) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiary)
                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.baseline_check_24),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(14.dp),
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant)
                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.baseline_lock_24),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }
}

@Composable
private fun AchievementText(
    achievement: AchievementUiModel,
    modifier: Modifier = Modifier,
) {
    val isUnlocked = achievement.isUnlocked

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        val titleColor = if (isUnlocked) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

        val descColor = if (isUnlocked) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        }

        Text(
            text = achievement.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = titleColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text = achievement.description,
            style = MaterialTheme.typography.bodySmall,
            color = descColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}