package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.QuranAndFamilyData
import com.example.domain.QuranSurah
import com.example.domain.TasmiaResult
import com.example.ui.MasarUiState
import com.example.ui.audio.HusaryAudioPlayer
import com.example.ui.audio.rememberHusaryAudioPlayer
import com.example.ui.components.AdaptiveCenteredColumn

private data class StrokePath(
    val points: List<Offset>,
    val colorIndex: Int
)

@Composable
fun QuranScreen(
    state: MasarUiState,
    onRecitationScored: (surahId: String, accuracyPercent: Int) -> Unit,
    onWritingCompleted: (surahName: String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSurahId by rememberSaveable { mutableStateOf(QuranAndFamilyData.surahs.first().id) }
    var selectedModeTab by rememberSaveable { mutableIntStateOf(0) }

    val selectedSurah = remember(selectedSurahId) {
        QuranAndFamilyData.surahs.firstOrNull { it.id == selectedSurahId } ?: QuranAndFamilyData.surahs.first()
    }

    val context = LocalContext.current
    val husaryPlayer = rememberHusaryAudioPlayer(
        context = context,
        onStatusMessage = onShowMessage
    )

    AdaptiveCenteredColumn(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Surah selector carousel
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(QuranAndFamilyData.surahs, key = { it.id }) { surah ->
                    val isSelected = surah.id == selectedSurah.id
                    val isRecited = state.profile.recitedSurahIds.contains(surah.id)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            if (selectedSurahId != surah.id) {
                                husaryPlayer.stop()
                                selectedSurahId = surah.id
                            }
                        },
                        label = {
                            Text(
                                text = if (isRecited) "${surah.name} ✓" else surah.name,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("surah_chip_${surah.id}")
                    )
                }
            }

            TabRow(selectedTabIndex = selectedModeTab) {
                Tab(
                    selected = selectedModeTab == 0,
                    onClick = { selectedModeTab = 0 },
                    text = { Text("الحفظ والتجويد") },
                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("quran_tab_read")
                )
                Tab(
                    selected = selectedModeTab == 1,
                    onClick = { selectedModeTab = 1 },
                    text = { Text("التسميع") },
                    icon = { Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("quran_tab_tasmia")
                )
                Tab(
                    selected = selectedModeTab == 2,
                    onClick = { selectedModeTab = 2 },
                    text = { Text("الكتابة") },
                    icon = { Icon(Icons.Filled.Draw, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("quran_tab_write")
                )
            }

            AnimatedVisibility(visible = husaryPlayer.isPlaying || husaryPlayer.isLoading) {
                HusaryNowPlayingBanner(player = husaryPlayer)
            }

            when (selectedModeTab) {
                0 -> QuranReadTab(
                    childName = state.profile.name,
                    surah = selectedSurah,
                    player = husaryPlayer
                )
                1 -> QuranTasmiaTab(
                    childName = state.profile.name,
                    surah = selectedSurah,
                    player = husaryPlayer,
                    onShowMessage = onShowMessage,
                    onScored = { accuracy ->
                        onRecitationScored(selectedSurah.id, accuracy)
                    }
                )
                else -> QuranWriteTab(
                    childName = state.profile.name,
                    surah = selectedSurah,
                    player = husaryPlayer,
                    writtenCount = state.profile.writtenAyahCount,
                    onCompleted = { onWritingCompleted(selectedSurah.name) }
                )
            }
        }
    }
}

@Composable
private fun HusaryNowPlayingBanner(player: HusaryAudioPlayer) {
    val surahName = remember(player.currentSurahId) {
        QuranAndFamilyData.surahs.firstOrNull { it.id == player.currentSurahId }?.name.orEmpty()
    }
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (player.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "الشيخ محمود خليل الحصري (المعلم)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    val ayahDisplay = if (player.currentAyahIndex >= 0) player.currentAyahIndex + 1 else 1
                    Text(
                        text = if (player.isLoading) {
                            "جارٍ تحميل $surahName • الآية $ayahDisplay..."
                        } else {
                            "$surahName • الآية $ayahDisplay • التكرار ${player.currentRepeat} من ${player.repeatTarget}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            FilledTonalButton(
                onClick = { player.stop() },
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .testTag("husary_stop_button")
            ) {
                Icon(Icons.Filled.Stop, contentDescription = "إيقاف التلاوة", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("إيقاف")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuranReadTab(
    childName: String,
    surah: QuranSurah,
    player: HusaryAudioPlayer
) {
    var showTajweedColors by rememberSaveable { mutableStateOf(true) }
    var expandedAyahTipsIndex by rememberSaveable(surah.id) { mutableIntStateOf(0) }
    val scheme = MaterialTheme.colorScheme

    val isFullSurahActive = (player.isPlaying || player.isLoading) &&
        player.playFullSurahMode &&
        player.currentSurahId == surah.id

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = scheme.primaryContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = surah.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = scheme.onPrimaryContainer
                            )
                            Text(
                                text = "المصحف المعلم • الشيخ الحصري",
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        FilledTonalButton(
                            onClick = { player.toggleFullSurah(surah) },
                            modifier = Modifier
                                .heightIn(min = 46.dp)
                                .testTag("husary_play_surah_button")
                        ) {
                            Icon(
                                imageVector = if (isFullSurahActive) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = if (isFullSurahActive) "إيقاف السورة" else "تلاوة السورة بصوت الحصري",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFullSurahActive) "إيقاف" else "تلاوة السورة")
                        }
                    }
                    Text(
                        text = "يا $childName: ${surah.meaningForKids}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onPrimaryContainer
                    )

                    // Repeat mode + Tajweed color controls
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Repeat,
                                contentDescription = "تكرار الحفظ",
                                tint = scheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "تكرار الحفظ:",
                                style = MaterialTheme.typography.labelLarge,
                                color = scheme.onPrimaryContainer
                            )
                            listOf(1, 3, 5).forEach { count ->
                                FilterChip(
                                    selected = player.repeatTarget == count,
                                    onClick = { player.updateRepeatTarget(count) },
                                    label = { Text("${count}x") },
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .testTag("husary_repeat_$count")
                                )
                            }
                        }

                        FilterChip(
                            selected = showTajweedColors,
                            onClick = { showTajweedColors = !showTajweedColors },
                            leadingIcon = {
                                Icon(Icons.Filled.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("تلوين التجويد") },
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("tajweed_toggle_chip")
                        )
                    }
                }
            }
        }

        if (showTajweedColors) {
            item {
                TajweedLegendBar()
            }
        }

        itemsIndexed(surah.ayahs) { idx, ayah ->
            val ayahTips = surah.ayahTajweedTips.getOrElse(idx) { emptyList() }
            val isThisAyahPlaying = (player.isPlaying || player.isLoading) &&
                player.currentSurahId == surah.id &&
                player.currentAyahIndex == idx
            val isThisAyahLoading = player.isLoading &&
                player.currentSurahId == surah.id &&
                player.currentAyahIndex == idx
            val tipsExpanded = isThisAyahPlaying || expandedAyahTipsIndex == idx

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isThisAyahPlaying) {
                        scheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        scheme.surface
                    }
                ),
                border = if (isThisAyahPlaying) BorderStroke(2.dp, scheme.primary) else null,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(scheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = scheme.onSecondaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = buildTajweedAnnotatedString(
                                ayah = ayah,
                                tips = ayahTips,
                                scheme = scheme,
                                enabled = showTajweedColors
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = scheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { player.toggleAyah(surah, idx) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("husary_play_ayah_${idx + 1}")
                        ) {
                            when {
                                isThisAyahLoading -> CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp
                                )
                                isThisAyahPlaying -> Icon(
                                    imageVector = Icons.Filled.Stop,
                                    contentDescription = "إيقاف الآية ${idx + 1}",
                                    tint = scheme.error
                                )
                                else -> Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "استمع للآية ${idx + 1} بصوت الحصري",
                                    tint = scheme.primary
                                )
                            }
                        }
                    }

                    if (ayahTips.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    expandedAyahTipsIndex = if (expandedAyahTipsIndex == idx) -1 else idx
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "أحكام التجويد في الآية (${ayahTips.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = scheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = if (tipsExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (tipsExpanded) "إخفاء أحكام التجويد" else "عرض أحكام التجويد",
                                tint = scheme.primary
                            )
                        }

                        AnimatedVisibility(visible = tipsExpanded) {
                            TajweedTipsSection(tips = ayahTips)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuranTasmiaTab(
    childName: String,
    surah: QuranSurah,
    player: HusaryAudioPlayer,
    onShowMessage: (String) -> Unit,
    onScored: (Int) -> Unit
) {
    var ayahIndex by rememberSaveable(surah.id) { mutableIntStateOf(0) }
    val safeIndex = ayahIndex.coerceIn(0, surah.ayahs.lastIndex)
    val currentAyah = surah.ayahs[safeIndex]
    val ayahTips = surah.ayahTajweedTips.getOrElse(safeIndex) { emptyList() }
    val scheme = MaterialTheme.colorScheme

    var hideAyah by rememberSaveable(surah.id, safeIndex) { mutableStateOf(true) }
    var showHint by rememberSaveable(surah.id, safeIndex) { mutableStateOf(false) }
    var tajweedCommitted by rememberSaveable(surah.id, safeIndex) { mutableStateOf(true) }
    var typedInput by rememberSaveable(surah.id, safeIndex) { mutableStateOf("") }
    var result by remember(surah.id, safeIndex) { mutableStateOf<TasmiaResult?>(null) }

    val expectedWords = remember(currentAyah) {
        currentAyah.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    val shuffledWords = remember(currentAyah) {
        expectedWords.mapIndexed { i, w -> i to w }.shuffled()
    }
    val pickedWordPairs = remember(currentAyah) { mutableStateListOf<Pair<Int, String>>() }

    val context = LocalContext.current
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        if (activityResult.resultCode == Activity.RESULT_OK) {
            val matches = activityResult.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull().orEmpty()
            if (spoken.isNotBlank()) {
                typedInput = spoken
                val eval = QuranAndFamilyData.evaluateTasmia(currentAyah, spoken)
                result = eval
                onScored(eval.accuracyPercent)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Ayah selector pills
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(surah.ayahs) { idx, _ ->
                FilterChip(
                    selected = idx == safeIndex,
                    onClick = { ayahIndex = idx },
                    label = { Text("آية ${idx + 1}") },
                    modifier = Modifier.heightIn(min = 42.dp)
                )
            }
        }

        // Hidden / Peek Ayah card + Listen to Al-Husary
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = scheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${surah.name} • الآية ${safeIndex + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.primary
                    )
                    Row {
                        IconButton(onClick = { showHint = !showHint }, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Filled.Lightbulb, contentDescription = "تلميح", tint = scheme.secondary)
                        }
                        IconButton(onClick = { hideAyah = !hideAyah }, modifier = Modifier.size(44.dp)) {
                            Icon(
                                if (hideAyah) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (hideAyah) "إظهار الآية" else "إخفاء الآية"
                            )
                        }
                    }
                }

                if (!hideAyah) {
                    Text(
                        text = buildTajweedAnnotatedString(currentAyah, ayahTips, scheme, enabled = true),
                        style = MaterialTheme.typography.headlineSmall,
                        color = scheme.onSurface
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = scheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (showHint && expectedWords.isNotEmpty()) {
                                "الآية مخفية للتسميع — أول كلمة: «${expectedWords.first()}»"
                            } else {
                                "الآية مخفية! استمع للشيخ الحصري ثم سمّعها مع مراعاة أحكام التجويد يا $childName."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                val isPlayingThis = (player.isPlaying || player.isLoading) &&
                    player.currentSurahId == surah.id &&
                    player.currentAyahIndex == safeIndex

                FilledTonalButton(
                    onClick = { player.toggleAyah(surah, safeIndex) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp)
                        .testTag("tasmia_husary_listen_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = if (isPlayingThis) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (isPlayingThis) "إيقاف صوت الشيخ الحصري"
                        else "استمع للشيخ الحصري قبل التسميع"
                    )
                }
            }
        }

        // Tajweed reminder & commitment box
        if (ayahTips.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = scheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "التزام بأحكام التجويد في هذه الآية:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSecondaryContainer
                    )
                    if (hideAyah) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ayahTips.distinctBy { it.rule }.forEach { tip ->
                                val badgeColor = tajweedRuleColor(tip.rule, scheme)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = badgeColor.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "${tip.rule.title}: ${tip.rule.shortGuide}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        TajweedTipsSection(tips = ayahTips)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { tajweedCommitted = !tajweedCommitted }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = tajweedCommitted,
                            onCheckedChange = { tajweedCommitted = it },
                            modifier = Modifier.testTag("tasmia_tajweed_checkbox")
                        )
                        Text(
                            text = "ألتزم بتطبيق الغنّة والقلقلة والمدّ كما سمعت من الشيخ الحصري",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Mode A: Write or Voice Tasmia
        OutlinedTextField(
            value = typedInput,
            onValueChange = {
                typedInput = it
                result = null
            },
            label = { Text("اكتب الآية من حفظك أو استخدم الميكروفون") },
            maxLines = 3,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tasmia_text_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "رتّل الآية بالتجويد الآن يا $childName")
                    }
                    if (intent.resolveActivity(context.packageManager) != null) {
                        speechLauncher.launch(intent)
                    } else {
                        onShowMessage("التسميع الصوتي غير متاح على هذا المحاكي؛ يمكنك التسميع بالكتابة أو ترتيب الكلمات!")
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("tasmia_mic_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("تسميع بالصوت")
            }

            Button(
                enabled = typedInput.isNotBlank(),
                onClick = {
                    val eval = QuranAndFamilyData.evaluateTasmia(currentAyah, typedInput)
                    result = eval
                    onScored(eval.accuracyPercent)
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("tasmia_check_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("تحقق")
            }
        }

        // Mode B: Interactive Word Tiles Builder (for younger kids)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = scheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("أو رتّب كلمات الآية:", style = MaterialTheme.typography.titleMedium)
                    if (pickedWordPairs.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                pickedWordPairs.clear()
                                typedInput = ""
                                result = null
                            }
                        ) {
                            Text("إعادة")
                        }
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    shuffledWords.forEach { pair ->
                        val used = pickedWordPairs.any { it.first == pair.first }
                        Surface(
                            onClick = {
                                if (!used) {
                                    pickedWordPairs.add(pair)
                                    typedInput = pickedWordPairs.joinToString(" ") { it.second }
                                    result = null
                                }
                            },
                            enabled = !used,
                            shape = RoundedCornerShape(12.dp),
                            color = if (used) scheme.outline.copy(alpha = 0.3f)
                            else scheme.surface,
                            tonalElevation = if (used) 0.dp else 2.dp
                        ) {
                            Text(
                                text = pair.second,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (used) scheme.onSurfaceVariant else scheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = result != null) {
            val res = result!!
            val passed = res.accuracyPercent >= 70
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (passed) scheme.primaryContainer else scheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (passed) "ما شاء الله يا $childName! دقة التسميع ${res.accuracyPercent}%"
                        else "محاولة جميلة يا $childName! (${res.accuracyPercent}%)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (passed && tajweedCommitted) {
                        Text(
                            text = "🌟 أحسنت الالتزام بأحكام التجويد مع تلاوة الشيخ الحصري!",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        res.wordMatches.forEach { (word, ok) ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (ok) scheme.primary else scheme.error
                            ) {
                                Text(
                                    text = word,
                                    color = scheme.onPrimary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { player.playAyah(surah, safeIndex) }) {
                            Text("استمع لتصحيح الحصري")
                        }
                        if (safeIndex < surah.ayahs.lastIndex) {
                            Button(onClick = { ayahIndex = safeIndex + 1 }) {
                                Text("الآية التالية")
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun QuranWriteTab(
    childName: String,
    surah: QuranSurah,
    player: HusaryAudioPlayer,
    writtenCount: Int,
    onCompleted: () -> Unit
) {
    var ayahIndex by rememberSaveable(surah.id) { mutableIntStateOf(0) }
    val safeIndex = ayahIndex.coerceIn(0, surah.ayahs.lastIndex)
    val currentAyah = surah.ayahs[safeIndex]
    val ayahTips = surah.ayahTajweedTips.getOrElse(safeIndex) { emptyList() }
    val scheme = MaterialTheme.colorScheme

    val strokes = remember(surah.id, safeIndex) { mutableStateListOf<StrokePath>() }
    var currentPoints by remember(surah.id, safeIndex) { mutableStateOf<List<Offset>>(emptyList()) }
    var selectedColorIdx by remember { mutableIntStateOf(0) }
    var showWatermark by remember { mutableStateOf(true) }

    val inkColors = listOf(
        scheme.primary,
        scheme.secondary,
        scheme.tertiary,
        scheme.onSurface
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(surah.ayahs) { idx, _ ->
                FilterChip(
                    selected = idx == safeIndex,
                    onClick = { ayahIndex = idx },
                    label = { Text("آية ${idx + 1}") },
                    modifier = Modifier.heightIn(min = 42.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = scheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "اكتب وانسخ الآية بإصبعك يا $childName (أتممت $writtenCount آية):",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { player.toggleAyah(surah, safeIndex) },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "استمع للشيخ الحصري أثناء الكتابة",
                            tint = scheme.primary
                        )
                    }
                }
                Text(
                    text = buildTajweedAnnotatedString(currentAyah, ayahTips, scheme, enabled = true),
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSecondaryContainer
                )
            }
        }

        // Ink & guide controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                inkColors.forEachIndexed { idx, color ->
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selectedColorIdx == idx) 3.dp else 1.dp,
                                color = scheme.outline,
                                shape = CircleShape
                            )
                            .clickable { selectedColorIdx = idx }
                    )
                }
            }
            Row {
                IconButton(onClick = { showWatermark = !showWatermark }, modifier = Modifier.size(44.dp)) {
                    Icon(
                        if (showWatermark) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = "إظهار أو إخفاء التتبع"
                    )
                }
                IconButton(
                    onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "تراجع")
                }
                IconButton(
                    onClick = {
                        strokes.clear()
                        currentPoints = emptyList()
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Filled.Clear, contentDescription = "مسح اللوحة")
                }
            }
        }

        // Lined Parchment Writing Canvas
        val guideLineColor = scheme.outline.copy(alpha = 0.55f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(scheme.surface)
                .border(2.dp, scheme.outline, RoundedCornerShape(22.dp))
                .testTag("quran_writing_canvas")
        ) {
            if (showWatermark) {
                Text(
                    text = currentAyah,
                    style = MaterialTheme.typography.displaySmall,
                    color = scheme.onSurface.copy(alpha = 0.14f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 16.dp)
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(surah.id, safeIndex, selectedColorIdx) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPoints = listOf(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints = currentPoints + change.position
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    strokes.add(StrokePath(currentPoints, selectedColorIdx))
                                    currentPoints = emptyList()
                                }
                            },
                            onDragCancel = {
                                currentPoints = emptyList()
                            }
                        )
                    }
            ) {
                val step = size.height / 4f
                for (i in 1..3) {
                    drawLine(
                        color = guideLineColor,
                        start = Offset(16f, step * i),
                        end = Offset(size.width - 16f, step * i),
                        strokeWidth = 2f
                    )
                }

                fun drawPoints(pts: List<Offset>, color: Color) {
                    if (pts.size == 1) {
                        drawCircle(color = color, radius = 6f, center = pts.first())
                    } else if (pts.size > 1) {
                        val path = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            for (i in 1 until pts.size) {
                                lineTo(pts[i].x, pts[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = 11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }

                strokes.forEach { st ->
                    drawPoints(st.points, inkColors[st.colorIndex % inkColors.size])
                }
                if (currentPoints.isNotEmpty()) {
                    drawPoints(currentPoints, inkColors[selectedColorIdx % inkColors.size])
                }
            }
        }

        Button(
            enabled = strokes.isNotEmpty(),
            onClick = {
                onCompleted()
                strokes.clear()
                if (safeIndex < surah.ayahs.lastIndex) {
                    ayahIndex = safeIndex + 1
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("quran_writing_finish_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("أتممت كتابة الآية (+10 نجوم ✍️)", style = MaterialTheme.typography.titleMedium)
        }
    }
}
