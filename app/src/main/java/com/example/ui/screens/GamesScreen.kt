package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.CurriculumData
import com.example.ui.MasarUiState
import com.example.ui.components.AdaptiveCenteredColumn
import com.example.ui.components.AnimatedOasisProgressBar
import com.example.ui.components.ChoiceOptionCard
import com.example.ui.components.StarPill
import kotlinx.coroutines.delay

private enum class ActiveMiniGame {
    NONE,
    SORTER,
    QUIZ,
    MEMORY
}

@Composable
fun GamesScreen(
    state: MasarUiState,
    onSorterFinished: (score: Int, starsEarned: Int) -> Unit,
    onQuizFinished: (score: Int, starsEarned: Int) -> Unit,
    onMatchFinished: (moves: Int, starsEarned: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeGame by rememberSaveable { mutableStateOf(ActiveMiniGame.NONE) }

    when (activeGame) {
        ActiveMiniGame.SORTER -> {
            BackHandler { activeGame = ActiveMiniGame.NONE }
            HalalHaramSorterGame(
                onExit = { activeGame = ActiveMiniGame.NONE },
                onFinish = { score, stars ->
                    onSorterFinished(score, stars)
                }
            )
            return
        }
        ActiveMiniGame.QUIZ -> {
            BackHandler { activeGame = ActiveMiniGame.NONE }
            SmartScenarioQuizGame(
                onExit = { activeGame = ActiveMiniGame.NONE },
                onFinish = { score, stars ->
                    onQuizFinished(score, stars)
                }
            )
            return
        }
        ActiveMiniGame.MEMORY -> {
            BackHandler { activeGame = ActiveMiniGame.NONE }
            MemoryValueMatchGame(
                onExit = { activeGame = ActiveMiniGame.NONE },
                onFinish = { moves, stars ->
                    onMatchFinished(moves, stars)
                }
            )
            return
        }
        ActiveMiniGame.NONE -> Unit
    }

    AdaptiveCenteredColumn(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "واحة الألعاب التفاعلية",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "العب وتعلّم الحلال والحرام واجمع النجوم",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StarPill(stars = state.profile.totalStars)
                }
            }

            item {
                GameHubCard(
                    emoji = "⚖️",
                    title = "فرز الحلال والحرام",
                    description = "اقرأ البطاقة بسرعة واختر هل السلوك حلال ومستحب أم حرام! احفظ قلوبك الثلاثة وحقق أعلى سلسلة.",
                    bestBadge = "أعلى نتيجة: ${state.profile.sorterBestScore} نقطة",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    testTag = "play_sorter_game",
                    onClick = { activeGame = ActiveMiniGame.SORTER }
                )
            }

            item {
                GameHubCard(
                    emoji = "🧠",
                    title = "تحدي المواقف الذكية",
                    description = "5 مواقف من المدرسة والبيت والحديقة! اختر التصرف الحكيم لتكسب نجوم الأدب.",
                    bestBadge = "أفضل تحدي: ${state.profile.quizBestScore} / 5",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    testTag = "play_quiz_game",
                    onClick = { activeGame = ActiveMiniGame.QUIZ }
                )
            }

            item {
                val matchRecord = if (state.profile.matchBestMoves == 0) "لم تُلعب بعد" else "${state.profile.matchBestMoves} محاولة"
                GameHubCard(
                    emoji = "🃏",
                    title = "طابق القيمة والسلوك",
                    description = "اقلب البطاقات وطابق كل قيمة إسلامية بالسلوك الصحيح الذي يعبّر عنها.",
                    bestBadge = "أفضل رقم: $matchRecord",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    testTag = "play_memory_game",
                    onClick = { activeGame = ActiveMiniGame.MEMORY }
                )
            }
        }
    }
}

@Composable
private fun GameHubCard(
    emoji: String,
    title: String,
    description: String,
    bestBadge: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, style = MaterialTheme.typography.displaySmall)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = containerColor
                    ) {
                        Text(
                            text = bestBadge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = contentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("ابدأ اللعب الآن", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun HalalHaramSorterGame(
    onExit: () -> Unit,
    onFinish: (score: Int, starsEarned: Int) -> Unit
) {
    var roundKey by remember { mutableIntStateOf(0) }
    val deck = remember(roundKey) { CurriculumData.sorterChallenges.shuffled().take(8) }
    var currentIndex by remember(roundKey) { mutableIntStateOf(0) }
    var score by remember(roundKey) { mutableIntStateOf(0) }
    var streak by remember(roundKey) { mutableIntStateOf(0) }
    var lives by remember(roundKey) { mutableIntStateOf(3) }
    var answeredChoice by remember(roundKey) { mutableStateOf<Boolean?>(null) }
    var finished by remember(roundKey) { mutableStateOf(false) }
    var recorded by remember(roundKey) { mutableStateOf(false) }

    AdaptiveCenteredColumn(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sorter_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }

                // Lives
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { i ->
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "قلب",
                            tint = if (i < lives) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Score + Streak
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (streak > 1) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.LocalFireDepartment,
                                    contentDescription = "سلسلة",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "x$streak",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = "$score نقطة",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (finished) {
                val stars = (score / 5).coerceAtLeast(5)
                LaunchedEffect(Unit) {
                    if (!recorded) {
                        recorded = true
                        onFinish(score, stars)
                    }
                }
                GameSummaryCard(
                    title = if (lives > 0) "أحسنت يا حارس الحلال!" else "انتهت القلوب! محاولة رائعة",
                    subtitle = "حصلت على $score نقطة واكتسبت +$stars نجمة ⭐",
                    onReplay = { roundKey++ },
                    onBack = onExit
                )
            } else {
                val card = deck[currentIndex]
                AnimatedOasisProgressBar(progress = (currentIndex + 1).toFloat() / deck.size)
                Text(
                    text = "البطاقة ${currentIndex + 1} من ${deck.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = card.world.emoji, style = MaterialTheme.typography.displaySmall)
                        Text(
                            text = card.statement,
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            if (answeredChoice == null) {
                                answeredChoice = true
                                if (card.isHalalOrGood) {
                                    streak++
                                    score += 10 + (streak - 1) * 2
                                } else {
                                    streak = 0
                                    lives = (lives - 1).coerceAtLeast(0)
                                }
                            }
                        },
                        enabled = answeredChoice == null,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 64.dp)
                            .testTag("sorter_halal_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("حلال ومستحب", style = MaterialTheme.typography.titleMedium)
                    }

                    Button(
                        onClick = {
                            if (answeredChoice == null) {
                                answeredChoice = false
                                if (!card.isHalalOrGood) {
                                    streak++
                                    score += 10 + (streak - 1) * 2
                                } else {
                                    streak = 0
                                    lives = (lives - 1).coerceAtLeast(0)
                                }
                            }
                        },
                        enabled = answeredChoice == null,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 64.dp)
                            .testTag("sorter_haram_button")
                    ) {
                        Icon(Icons.Filled.Cancel, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("حرام / خطأ", style = MaterialTheme.typography.titleMedium)
                    }
                }

                AnimatedVisibility(visible = answeredChoice != null) {
                    val isRight = answeredChoice == card.isHalalOrGood
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isRight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = if (isRight) "إجابة صحيحة! 👏" else "انتبه يا بطل! 💡",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isRight) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = card.explanation,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isRight) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (lives <= 0 || currentIndex >= deck.lastIndex) {
                                    finished = true
                                } else {
                                    currentIndex++
                                    answeredChoice = null
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("sorter_next_button"),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text(
                                text = if (lives <= 0 || currentIndex >= deck.lastIndex) "عرض النتيجة" else "البطاقة التالية",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartScenarioQuizGame(
    onExit: () -> Unit,
    onFinish: (score: Int, starsEarned: Int) -> Unit
) {
    var roundKey by remember { mutableIntStateOf(0) }
    val questions = remember(roundKey) { CurriculumData.lessons.shuffled().take(5) }
    var currentIndex by remember(roundKey) { mutableIntStateOf(0) }
    var correctCount by remember(roundKey) { mutableIntStateOf(0) }
    var selected by remember(roundKey) { mutableStateOf<Int?>(null) }
    var finished by remember(roundKey) { mutableStateOf(false) }
    var recorded by remember(roundKey) { mutableStateOf(false) }

    AdaptiveCenteredColumn(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("quiz_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
                Text(
                    text = "تحدي المواقف الذكية",
                    style = MaterialTheme.typography.titleLarge
                )
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        text = "$correctCount / ${questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (finished) {
                val stars = (correctCount * 5).coerceAtLeast(4)
                LaunchedEffect(Unit) {
                    if (!recorded) {
                        recorded = true
                        onFinish(correctCount, stars)
                    }
                }
                GameSummaryCard(
                    title = "انتهى التحدي!",
                    subtitle = "أجبت على $correctCount من ${questions.size} مواقف بحكمة وحصلت على +$stars نجمة ⭐",
                    onReplay = { roundKey++ },
                    onBack = onExit
                )
            } else {
                val q = questions[currentIndex]
                AnimatedOasisProgressBar(
                    progress = (currentIndex + 1).toFloat() / questions.size,
                    accentColor = MaterialTheme.colorScheme.secondary
                )
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "${q.world.emoji} ${q.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = q.scenarioQuestion,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }

                q.options.forEachIndexed { idx, opt ->
                    val highlight = when {
                        selected == null -> null
                        idx == q.correctOptionIndex -> true
                        selected == idx -> false
                        else -> null
                    }
                    ChoiceOptionCard(
                        text = opt,
                        selected = selected == idx,
                        isCorrectHighlight = highlight,
                        enabled = selected == null,
                        onClick = {
                            selected = idx
                            if (idx == q.correctOptionIndex) correctCount++
                        }
                    )
                }

                AnimatedVisibility(visible = selected != null) {
                    val isRight = selected == q.correctOptionIndex
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isRight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = if (isRight) q.feedbackCorrect else q.feedbackWrong,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isRight) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        Button(
                            onClick = {
                                if (currentIndex >= questions.lastIndex) {
                                    finished = true
                                } else {
                                    currentIndex++
                                    selected = null
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(if (currentIndex >= questions.lastIndex) "عرض النتيجة" else "الموقف التالي")
                        }
                    }
                }
            }
        }
    }
}

private data class MemoryTile(
    val uid: Int,
    val pairId: String,
    val label: String,
    val isValueSide: Boolean
)

@Composable
private fun MemoryValueMatchGame(
    onExit: () -> Unit,
    onFinish: (moves: Int, starsEarned: Int) -> Unit
) {
    var roundKey by remember { mutableIntStateOf(0) }
    val tiles = remember(roundKey) {
        val chosen = CurriculumData.matchPairs.shuffled().take(6)
        var counter = 0
        chosen.flatMap { pair ->
            listOf(
                MemoryTile(counter++, pair.id, pair.valueTitle, true),
                MemoryTile(counter++, pair.id, pair.actionTitle, false)
            )
        }.shuffled()
    }

    var flippedUids by remember(roundKey) { mutableStateOf<List<Int>>(emptyList()) }
    var matchedPairIds by remember(roundKey) { mutableStateOf<Set<String>>(emptySet()) }
    var moves by remember(roundKey) { mutableIntStateOf(0) }
    var isChecking by remember(roundKey) { mutableStateOf(false) }
    var recorded by remember(roundKey) { mutableStateOf(false) }

    LaunchedEffect(flippedUids) {
        if (flippedUids.size == 2) {
            isChecking = true
            moves++
            val first = tiles.first { it.uid == flippedUids[0] }
            val second = tiles.first { it.uid == flippedUids[1] }
            if (first.pairId == second.pairId) {
                delay(350)
                matchedPairIds = matchedPairIds + first.pairId
                flippedUids = emptyList()
            } else {
                delay(850)
                flippedUids = emptyList()
            }
            isChecking = false
        }
    }

    val won = matchedPairIds.size == 6

    AdaptiveCenteredColumn(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("memory_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
                Text("طابق القيمة والسلوك", style = MaterialTheme.typography.titleLarge)
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                    Text(
                        text = "$moves محاولة",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (won) {
                val stars = if (moves <= 10) 25 else 15
                LaunchedEffect(Unit) {
                    if (!recorded) {
                        recorded = true
                        onFinish(moves, stars)
                    }
                }
                GameSummaryCard(
                    title = "ذاكرة ذهبية يا بطل!",
                    subtitle = "طابقت جميع القيم في $moves محاولة وحصلت على +$stars نجمة ⭐",
                    onReplay = { roundKey++ },
                    onBack = onExit
                )
            } else {
                Text(
                    text = "طابقت ${matchedPairIds.size} من 6 أزواج",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // 3 columns x 4 rows grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    tiles.chunked(3).forEach { rowTiles ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowTiles.forEach { tile ->
                                val isMatched = matchedPairIds.contains(tile.pairId)
                                val isFlipped = flippedUids.contains(tile.uid)
                                val isFaceUp = isMatched || isFlipped

                                val bg = when {
                                    isMatched -> MaterialTheme.colorScheme.primaryContainer
                                    isFlipped && tile.isValueSide -> MaterialTheme.colorScheme.secondaryContainer
                                    isFlipped -> MaterialTheme.colorScheme.tertiaryContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                val borderColor = when {
                                    isMatched -> MaterialTheme.colorScheme.primary
                                    isFlipped -> MaterialTheme.colorScheme.secondary
                                    else -> MaterialTheme.colorScheme.outline
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.92f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .border(2.dp, borderColor, RoundedCornerShape(18.dp))
                                        .clickable(enabled = !isFaceUp && !isChecking) {
                                            if (flippedUids.size < 2) {
                                                flippedUids = flippedUids + tile.uid
                                            }
                                        },
                                    color = bg,
                                    shape = RoundedCornerShape(18.dp),
                                    tonalElevation = if (isFaceUp) 3.dp else 1.dp
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isFaceUp) {
                                            Text(
                                                text = tile.label,
                                                style = if (tile.isValueSide) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        } else {
                                            Text(
                                                text = "🌟",
                                                style = MaterialTheme.typography.headlineMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameSummaryCard(
    title: String,
    subtitle: String,
    onReplay: () -> Unit,
    onBack: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "🏆", style = MaterialTheme.typography.displaySmall)
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onReplay,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("العب مرة أخرى")
            }
            Surface(
                onClick = onBack,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "العودة لقائمة الألعاب",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
