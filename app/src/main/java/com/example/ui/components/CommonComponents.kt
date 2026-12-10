package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.BehaviorWorld
import com.example.domain.RulingType

data class ToneColors(
    val container: Color,
    val content: Color,
    val accent: Color
)

@Composable
fun worldTone(world: BehaviorWorld, scheme: ColorScheme = MaterialTheme.colorScheme): ToneColors =
    when (world) {
        BehaviorWorld.MANNERS_HONESTY -> ToneColors(scheme.primaryContainer, scheme.onPrimaryContainer, scheme.primary)
        BehaviorWorld.HALAL_FOOD -> ToneColors(scheme.secondaryContainer, scheme.onSecondaryContainer, scheme.secondary)
        BehaviorWorld.GOOD_SPEECH -> ToneColors(scheme.tertiaryContainer, scheme.onTertiaryContainer, scheme.tertiary)
        BehaviorWorld.DAILY_HALAL_HARAM -> ToneColors(scheme.primaryContainer.copy(alpha = 0.7f), scheme.onPrimaryContainer, scheme.primary)
    }

@Composable
fun pathThemeTone(themeIndex: Int, scheme: ColorScheme = MaterialTheme.colorScheme): ToneColors =
    when (themeIndex % 4) {
        0 -> ToneColors(scheme.primaryContainer, scheme.onPrimaryContainer, scheme.primary)
        1 -> ToneColors(scheme.secondaryContainer, scheme.onSecondaryContainer, scheme.secondary)
        2 -> ToneColors(scheme.tertiaryContainer, scheme.onTertiaryContainer, scheme.tertiary)
        else -> ToneColors(scheme.errorContainer, scheme.onErrorContainer, scheme.error)
    }

@Composable
fun pathThemeLabel(themeIndex: Int): Pair<String, String> =
    when (themeIndex % 4) {
        0 -> "واحة الخير" to "🌴"
        1 -> "مسار النجوم" to "⭐"
        2 -> "مرفأ الحكمة" to "⛵"
        else -> "قلعة الشجعان" to "🏰"
    }

@Composable
fun AdaptiveCenteredColumn(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
            content()
        }
    }
}

@Composable
fun StarPill(
    stars: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "نجوم الحسنات",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "$stars",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
fun RulingBadge(
    ruling: RulingType,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (ruling) {
        RulingType.HALAL -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            Icons.Filled.CheckCircle
        )
        RulingType.ADAB -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            Icons.Filled.Star
        )
        RulingType.HARAM -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            Icons.Filled.Warning
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = ruling.label,
                tint = fg,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = ruling.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AnimatedOasisProgressBar(
    progress: Float,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "oasis_progress"
    )
    LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape),
        color = accentColor,
        trackColor = trackColor,
        strokeCap = StrokeCap.Round
    )
}

@Composable
fun ChoiceOptionCard(
    text: String,
    selected: Boolean,
    isCorrectHighlight: Boolean?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = when (isCorrectHighlight) {
        true -> MaterialTheme.colorScheme.primaryContainer
        false -> MaterialTheme.colorScheme.errorContainer
        null -> if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
    }
    val borderColor = when (isCorrectHighlight) {
        true -> MaterialTheme.colorScheme.primary
        false -> MaterialTheme.colorScheme.error
        null -> if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
    }
    val textColor = when (isCorrectHighlight) {
        true -> MaterialTheme.colorScheme.onPrimaryContainer
        false -> MaterialTheme.colorScheme.onErrorContainer
        null -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(2.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick),
        color = containerColor,
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(borderColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (isCorrectHighlight == true) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "إجابة صحيحة",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                } else if (selected) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(borderColor)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = textColor
            )
        }
    }
}
