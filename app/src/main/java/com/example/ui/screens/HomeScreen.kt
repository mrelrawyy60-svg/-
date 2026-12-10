package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.BehaviorWorld
import com.example.domain.CurriculumData
import com.example.domain.QuranAndFamilyData
import com.example.domain.SalahSlot
import com.example.domain.ValueLesson
import com.example.ui.MasarUiState
import com.example.ui.components.AdaptiveCenteredColumn
import com.example.ui.components.AnimatedOasisProgressBar
import com.example.ui.components.ChoiceOptionCard
import com.example.ui.components.RulingBadge
import com.example.ui.components.worldTone

@Composable
fun HomeScreen(
    state: MasarUiState,
    onLessonCompleted: (String) -> Unit,
    onDailyChallengeCompleted: () -> Unit,
    onTogglePrayer: (SalahSlot) -> Unit,
    onSaveFamilyPlan: (timeId: String, hadithId: String) -> Unit,
    onOpenQuran: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenPaths: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedWorld by rememberSaveable { mutableStateOf<BehaviorWorld?>(null) }
    var activeLessonId by rememberSaveable { mutableStateOf<String?>(null) }
    var showFamilyGathering by rememberSaveable { mutableStateOf(false) }
    var showDailyDialog by rememberSaveable { mutableStateOf(false) }
    var encouragementIndex by rememberSaveable { mutableIntStateOf(0) }

    val activeLesson = remember(activeLessonId) {
        CurriculumData.lessons.firstOrNull { it.id == activeLessonId }
    }

    if (showFamilyGathering) {
        BackHandler { showFamilyGathering = false }
        FamilyGatheringScreen(
            state = state,
            onTogglePrayer = onTogglePrayer,
            onSavePlan = onSaveFamilyPlan,
            onBack = { showFamilyGathering = false }
        )
        return
    }

    if (activeLesson != null) {
        BackHandler { activeLessonId = null }
        LessonDetailScreen(
            lesson = activeLesson,
            alreadyCompleted = state.completedLessonIds.contains(activeLesson.id),
            onBack = { activeLessonId = null },
            onComplete = {
                onLessonCompleted(activeLesson.id)
                activeLessonId = null
            }
        )
        return
    }

    if (selectedWorld != null) {
        val world = selectedWorld!!
        BackHandler { selectedWorld = null }
        WorldLessonsScreen(
            world = world,
            completedIds = state.completedLessonIds,
            onBack = { selectedWorld = null },
            onSelectLesson = { activeLessonId = it.id }
        )
        return
    }

    val dailyLesson = remember(state.todayKey) {
        val idx = (state.todayKey.hashCode().let { if (it < 0) -it else it }) % CurriculumData.lessons.size
        CurriculumData.lessons[idx]
    }
    val encouragementList = remember(state.profile.name) {
        QuranAndFamilyData.encouragementMessages(state.profile.name)
    }

    AdaptiveCenteredColumn(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Level & Progress summary
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "المستوى ${state.profile.levelNumber}: ${state.profile.levelTitle}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${60 - state.profile.starsIntoCurrentLevel} نجمة للمستوى التالي",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        AnimatedOasisProgressBar(
                            progress = state.profile.starsIntoCurrentLevel / 60f,
                            accentColor = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Salah & Family Gathering Encouragement + Daily Prayer Check-in
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
                                text = "🕌 تشجيع الصلاة ولمّة الأسرة",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            IconButton(
                                onClick = {
                                    encouragementIndex = (encouragementIndex + 1) % encouragementList.size
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Refresh,
                                    contentDescription = "رسالة تشجيع جديدة",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        Text(
                            text = encouragementList[encouragementIndex % encouragementList.size],
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        // Quick 5 Salah checks
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SalahSlot.entries.forEach { slot ->
                                val prayed = state.prayedTodayIds.contains(slot.id)
                                Surface(
                                    onClick = { onTogglePrayer(slot) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (prayed) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 56.dp)
                                        .testTag("home_salah_${slot.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = if (prayed) "✅" else slot.emoji,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Text(
                                            text = slot.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (prayed) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { showFamilyGathering = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_family_gathering_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.Groups, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("اختر الوقت والحديث المناسب للّمة الأسرة")
                        }
                    }
                }
            }

            // Hero Oasis Banner + Daily Challenge
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_oasis),
                            contentDescription = "واحة أبطال المستقبل",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                                .fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (state.isDailyCompleted) "تم تحدي اليوم بنجاح" else "تحدي اليوم (+20 نجمة)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = dailyLesson.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { showDailyDialog = true },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("daily_challenge_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (state.isDailyCompleted) "مراجعة التحدي" else "ابدأ تحدي اليوم",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onOpenQuran,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("quick_quran_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("📖 القرآن", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalButton(
                        onClick = onOpenGames,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("quick_games_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("🎮 الألعاب", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalButton(
                        onClick = onOpenPaths,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("quick_paths_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("🗺️ مسارك", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Section Title
            item {
                Text(
                    text = "عوالم الآداب والحلال والحرام",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // 4 Interactive Worlds
            items(BehaviorWorld.entries, key = { it.id }) { world ->
                val worldLessons = CurriculumData.lessons.filter { it.world == world }
                val completedInWorld = worldLessons.count { state.completedLessonIds.contains(it.id) }
                val tone = worldTone(world)

                Card(
                    onClick = { selectedWorld = world },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("world_card_${world.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(tone.container),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = world.emoji,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = world.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = world.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            AnimatedOasisProgressBar(
                                progress = if (worldLessons.isEmpty()) 0f else completedInWorld.toFloat() / worldLessons.size,
                                accentColor = tone.accent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "أتممت $completedInWorld من ${worldLessons.size} دروس",
                                style = MaterialTheme.typography.labelMedium,
                                color = tone.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDailyDialog) {
        DailyChallengeDialog(
            lesson = dailyLesson,
            alreadyDone = state.isDailyCompleted,
            onDismiss = { showDailyDialog = false },
            onSuccess = {
                if (!state.isDailyCompleted) {
                    onDailyChallengeCompleted()
                }
                showDailyDialog = false
            }
        )
    }
}

@Composable
private fun WorldLessonsScreen(
    world: BehaviorWorld,
    completedIds: Set<String>,
    onBack: () -> Unit,
    onSelectLesson: (ValueLesson) -> Unit
) {
    val lessons = remember(world) { CurriculumData.lessons.filter { it.world == world } }
    val tone = worldTone(world)

    AdaptiveCenteredColumn(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("world_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع"
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${world.emoji} ${world.title}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = world.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(lessons, key = { it.id }) { lesson ->
                    val isDone = completedIds.contains(lesson.id)
                    Card(
                        onClick = { onSelectLesson(lesson) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDone) tone.container.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_card_${lesson.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RulingBadge(ruling = lesson.ruling)
                                if (isDone) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "مكتمل",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "مكتمل",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = lesson.shortSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonDetailScreen(
    lesson: ValueLesson,
    alreadyCompleted: Boolean,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    var selectedOption by rememberSaveable(lesson.id) { mutableStateOf<Int?>(null) }
    var answeredCorrectly by rememberSaveable(lesson.id) { mutableStateOf(false) }

    AdaptiveCenteredColumn(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("lesson_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع"
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                RulingBadge(ruling = lesson.ruling)
            }

            Text(
                text = lesson.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = lesson.detailedGuidance,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = lesson.wisdomNote,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Text(
                text = "ماذا تفعل في هذا الموقف؟",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = lesson.scenarioQuestion,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(16.dp)
                )
            }

            lesson.options.forEachIndexed { index, optionText ->
                val highlight = when {
                    selectedOption == null -> null
                    index == lesson.correctOptionIndex && (selectedOption == index || answeredCorrectly) -> true
                    selectedOption == index && index != lesson.correctOptionIndex -> false
                    else -> null
                }
                ChoiceOptionCard(
                    text = optionText,
                    selected = selectedOption == index,
                    isCorrectHighlight = highlight,
                    enabled = !answeredCorrectly,
                    onClick = {
                        selectedOption = index
                        if (index == lesson.correctOptionIndex) {
                            answeredCorrectly = true
                        }
                    },
                    modifier = Modifier.testTag("lesson_option_$index")
                )
            }

            AnimatedVisibility(visible = selectedOption != null) {
                val isRight = selectedOption == lesson.correctOptionIndex
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isRight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = if (isRight) lesson.feedbackCorrect else lesson.feedbackWrong,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isRight) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (answeredCorrectly) {
                Button(
                    onClick = onComplete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("lesson_finish_button"),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        text = if (alreadyCompleted) "إنهاء المراجعة (+3 نجوم ⭐)" else "إتمام الدرس (+15 نجمة ⭐)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DailyChallengeDialog(
    lesson: ValueLesson,
    alreadyDone: Boolean,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var selected by remember { mutableStateOf<Int?>(null) }
    val isCorrect = selected == lesson.correctOptionIndex

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🌟 تحدي اليوم: ${lesson.title}",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = lesson.scenarioQuestion,
                    style = MaterialTheme.typography.bodyLarge
                )
                lesson.options.forEachIndexed { index, opt ->
                    val highlight = when {
                        selected == null -> null
                        index == lesson.correctOptionIndex && selected == index -> true
                        selected == index -> false
                        else -> null
                    }
                    ChoiceOptionCard(
                        text = opt,
                        selected = selected == index,
                        isCorrectHighlight = highlight,
                        enabled = !isCorrect,
                        onClick = { selected = index }
                    )
                }
                if (selected != null) {
                    Text(
                        text = if (isCorrect) lesson.feedbackCorrect else lesson.feedbackWrong,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            if (isCorrect) {
                Button(
                    onClick = onSuccess,
                    modifier = Modifier.testTag("daily_claim_button")
                ) {
                    Text(if (alreadyDone) "تمت المراجعة" else "استلم +20 نجمة ⭐")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}
