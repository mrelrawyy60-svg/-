package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.TajweedRuleType
import com.example.domain.TajweedTip

fun tajweedRuleColor(rule: TajweedRuleType, scheme: ColorScheme): Color = when (rule) {
    TajweedRuleType.GHUNNAH -> scheme.primary
    TajweedRuleType.QALQALAH -> scheme.secondary
    TajweedRuleType.MADD -> scheme.tertiary
    TajweedRuleType.IKHFA_IDGHAM -> scheme.error
    TajweedRuleType.TAFKHEEM -> scheme.onPrimaryContainer
}

fun buildTajweedAnnotatedString(
    ayah: String,
    tips: List<TajweedTip>,
    scheme: ColorScheme,
    enabled: Boolean
): AnnotatedString {
    if (!enabled || tips.isEmpty()) {
        return AnnotatedString(ayah)
    }
    return buildAnnotatedString {
        append(ayah)
        tips.forEach { tip ->
            val color = tajweedRuleColor(tip.rule, scheme)
            val phrases = tip.word.split("/").map { it.trim() }.filter { it.isNotEmpty() }
            phrases.forEach { phrase ->
                var searchFrom = 0
                while (searchFrom < ayah.length) {
                    val idx = ayah.indexOf(phrase, startIndex = searchFrom)
                    if (idx < 0) break
                    addStyle(
                        style = SpanStyle(
                            color = color,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        start = idx,
                        end = idx + phrase.length
                    )
                    searchFrom = idx + phrase.length
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TajweedLegendBar(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = scheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier.fillMaxWidth()
    ) {
        FlowRow(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TajweedRuleType.entries.forEach { rule ->
                val color = tajweedRuleColor(rule, scheme)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = rule.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun TajweedTipsSection(
    tips: List<TajweedTip>,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    if (tips.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        tips.forEach { tip ->
            val accent = tajweedRuleColor(tip.rule, scheme)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = scheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = tip.rule.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "«${tip.word}»",
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tip.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
