package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CurriculumData
import com.example.domain.CustomPath
import com.example.domain.PathStation
import com.example.domain.StationKind
import com.example.ui.MasarUiState
import com.example.ui.components.AdaptiveCenteredColumn
import com.example.ui.components.AnimatedOasisProgressBar
import com.example.ui.components.ChoiceOptionCard
import com.example.ui.components.pathThemeLabel
import com.example.ui.components.pathThemeTone
import java.util.UUID

@Composable
fun PathsScreen(
    state: MasarUiState,
    onCreatePath: (title: String, themeIndex: Int, stations: List<PathStation>) -> Unit,
    onImportPeerPath: (code: String, onResult: (Boolean, CustomPath?) -> Unit) -> Unit,
    onCompleteStation: (path: CustomPath, stationIndex: Int) -> Unit,
    onDeletePath: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var isDesigning by rememberSaveable { mutableStateOf(false) }
    var playingPathId by rememberSaveable { mutableStateOf<Long?>(null) }
    var shareTargetPath by remember { mutableStateOf<CustomPath?>(null) }
    var showImportDialog by rememberSaveable { mutableStateOf(false) }

    val allPaths = state.myPaths + state.peerPaths
    val playingPath = remember(playingPathId, allPaths) {
        allPaths.firstOrNull { it.id == playingPathId }
    }

    if (isDesigning) {
        BackHandler { isDesigning = false }
        PathDesignerScreen(
            onCancel = { isDesigning = false },
            onSave = { title, themeIdx, stations ->
                onCreatePath(title, themeIdx, stations)
                isDesigning = false
                selectedTab = 0
            }
        )
        return
    }

    if (playingPath != null) {
        BackHandler { playingPathId = null }
        PathPlayerScreen(
            path = playingPath,
            onBack = { playingPathId = null },
            onStationCompleted = { idx -> onCompleteStation(playingPath, idx) },
            onShare = { shareTargetPath = playingPath }
        )
        return
    }

    Box(modifier = modifier.fillMaxSize()) {
        AdaptiveCenteredColumn(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مصمم المسارات والأقران",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "صمّم مسارك التعليمي وشاركه مع أصدقائك",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = { showImportDialog = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("import_peer_path_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("كود صديق")
                    }
                }

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("مساراتي (${state.myPaths.size})") },
                        modifier = Modifier.testTag("tab_my_paths")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("مسارات الأقران (${state.peerPaths.size})") },
                        modifier = Modifier.testTag("tab_peer_paths")
                    )
                }

                val listToShow = if (selectedTab == 0) state.myPaths else state.peerPaths

                if (listToShow.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_path),
                            contentDescription = "خريطة تصميم المسار",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth(0.82f)
                                .height(190.dp)
                                .clip(RoundedCornerShape(24.dp))
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (selectedTab == 0) "لم تصمم مساراً بعد!" else "لا توجد مسارات أقران بعد",
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (selectedTab == 0) {
                                "اختر مواقف الحلال والحرام وأضف أسئلتك الخاصة ثم شارك الكود مع أقرانك."
                            } else {
                                "اطلب كود المسار من صديقك واضغط على «كود صديق» لتجربة مساره."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (selectedTab == 0) isDesigning = true else showImportDialog = true
                            },
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .testTag("empty_paths_cta"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(
                                if (selectedTab == 0) Icons.Filled.Add else Icons.Filled.Download,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (selectedTab == 0) "صمّم أول مسار لك" else "أدخل كود مسار صديق")
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(listToShow, key = { it.id }) { path ->
                            PathSummaryCard(
                                path = path,
                                onPlay = { playingPathId = path.id },
                                onShare = { shareTargetPath = path },
                                onDelete = { onDeletePath(path.id) }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { isDesigning = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("create_path_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Add, contentDescription = "تصميم مسار جديد")
                Spacer(modifier = Modifier.width(6.dp))
                Text("مسار جديد", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (shareTargetPath != null) {
        SharePathDialog(
            path = shareTargetPath!!,
            onCopied = { onShowMessage("تم نسخ كود المسار! أرسله لأقرانك الآن 📋") },
            onDismiss = { shareTargetPath = null }
        )
    }

    if (showImportDialog) {
        ImportPeerPathDialog(
            onDismiss = { showImportDialog = false },
            onImport = { code, showError ->
                onImportPeerPath(code) { success, imported ->
                    if (success && imported != null) {
                        showImportDialog = false
                        selectedTab = 1
                        playingPathId = imported.id
                    } else {
                        showError("الكود غير صالح، تأكد من نسخ كود المسار كاملاً (يبدأ بـ MASAR1:).")
                    }
                }
            }
        )
    }
}

@Composable
private fun PathSummaryCard(
    path: CustomPath,
    onPlay: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val tone = pathThemeTone(path.themeIndex)
    val (themeName, emoji) = pathThemeLabel(path.themeIndex)
    val total = path.stations.size.coerceAtLeast(1)
    val done = path.completedIndices.size.coerceAtMost(total)

    Card(
        onClick = onPlay,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("path_card_${path.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(tone.container),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, style = MaterialTheme.typography.headlineMedium)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = path.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (path.isPeerImported) {
                            "من تصميم: ${path.creatorName} • $themeName"
                        } else {
                            "مساري • ${path.stations.size} محطات"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("share_path_${path.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "مشاركة المسار مع الأقران",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            AnimatedOasisProgressBar(
                progress = done.toFloat() / total,
                accentColor = tone.accent
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (path.isFullyCompleted) "🏆 مكتمل ($done / $total)" else "التقدم: $done من $total محطات",
                    style = MaterialTheme.typography.labelMedium,
                    color = tone.accent,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "حذف المسار",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onPlay,
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (done > 0 && !path.isFullyCompleted) "أكمل" else "ابدأ")
                    }
                }
            }
        }
    }
}

@Composable
private fun PathDesignerScreen(
    onCancel: () -> Unit,
    onSave: (title: String, themeIndex: Int, stations: List<PathStation>) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var themeIndex by rememberSaveable { mutableIntStateOf(0) }
    val selectedStations = remember { mutableStateListOf<PathStation>() }
    var showBankPicker by remember { mutableStateOf(false) }
    var showCustomQuestionDialog by remember { mutableStateOf(false) }

    val canSave = title.trim().length >= 3 && selectedStations.size >= 2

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
                    onClick = onCancel,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("designer_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text("صمّم مساراً للأقران", style = MaterialTheme.typography.headlineSmall)
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 50) title = it },
                label = { Text("اسم المسار (مثلاً: مسار أبطال الصدق)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("path_title_input")
            )

            Text("اختر شكل المسار:", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (0..3).forEach { idx ->
                    val tone = pathThemeTone(idx)
                    val (label, emoji) = pathThemeLabel(idx)
                    val isSelected = themeIndex == idx
                    Surface(
                        onClick = { themeIndex = idx },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) tone.container else MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) tone.accent else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .testTag("theme_option_$idx")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(emoji, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isSelected) tone.content else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { showBankPicker = true },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("pick_from_bank_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("من بنك القيم")
                }
                OutlinedButton(
                    onClick = { showCustomQuestionDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("add_custom_station_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("سؤال من تأليفك")
                }
            }

            Text(
                text = "محطات المسار (${selectedStations.size} / 8) — أضف محطتين على الأقل:",
                style = MaterialTheme.typography.titleMedium
            )

            if (selectedStations.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "اضغط على «من بنك القيم» أو «سؤال من تأليفك» لإضافة محطات مسارك!",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            } else {
                selectedStations.forEachIndexed { idx, station ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = station.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = station.prompt.replace("\n", " "),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (idx > 0) {
                                IconButton(
                                    onClick = {
                                        val item = selectedStations.removeAt(idx)
                                        selectedStations.add(idx - 1, item)
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Filled.ArrowUpward, contentDescription = "تحريك لأعلى", modifier = Modifier.size(18.dp))
                                }
                            }
                            if (idx < selectedStations.lastIndex) {
                                IconButton(
                                    onClick = {
                                        val item = selectedStations.removeAt(idx)
                                        selectedStations.add(idx + 1, item)
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Filled.ArrowDownward, contentDescription = "تحريك لأسفل", modifier = Modifier.size(18.dp))
                                }
                            }
                            IconButton(
                                onClick = { selectedStations.removeAt(idx) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "حذف المحطة", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(title.trim(), themeIndex, selectedStations.toList()) },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("save_custom_path_button"),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("حفظ المسار وتجهيز كود المشاركة 🎉", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showBankPicker) {
        BankStationPickerDialog(
            alreadyCount = selectedStations.size,
            onDismiss = { showBankPicker = false },
            onPickStation = { st ->
                if (selectedStations.size < 8) {
                    selectedStations.add(st.copy(id = "${st.id}_${UUID.randomUUID().toString().take(4)}"))
                }
                showBankPicker = false
            }
        )
    }

    if (showCustomQuestionDialog) {
        CustomStationCreatorDialog(
            onDismiss = { showCustomQuestionDialog = false },
            onAdd = { st ->
                if (selectedStations.size < 8) {
                    selectedStations.add(st)
                }
                showCustomQuestionDialog = false
            }
        )
    }
}

@Composable
private fun BankStationPickerDialog(
    alreadyCount: Int,
    onDismiss: () -> Unit,
    onPickStation: (PathStation) -> Unit
) {
    val allBank = remember {
        CurriculumData.lessons.map { CurriculumData.lessonToStation(it) } +
            CurriculumData.sorterChallenges.take(10).map { CurriculumData.sorterToStation(it) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختر محطة من بنك القيم ($alreadyCount/8)") },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(allBank, key = { it.id }) { st ->
                    Surface(
                        onClick = { onPickStation(st) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = st.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = st.prompt.replace("\n", " "),
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}

@Composable
private fun CustomStationCreatorDialog(
    onDismiss: () -> Unit,
    onAdd: (PathStation) -> Unit
) {
    var stationTitle by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }

    val valid = stationTitle.isNotBlank() && prompt.isNotBlank() && opt1.isNotBlank() && opt2.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("أضف موقفاً من تأليفك ✍️") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = stationTitle,
                    onValueChange = { if (it.length <= 45) stationTitle = it },
                    label = { Text("عنوان المحطة (مثلاً: أدب الجلوس)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { if (it.length <= 150) prompt = it },
                    label = { Text("السؤال أو الموقف") },
                    maxLines = 3
                )
                OutlinedTextField(
                    value = opt1,
                    onValueChange = { if (it.length <= 70) opt1 = it },
                    label = { Text("الخيار الأول") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = opt2,
                    onValueChange = { if (it.length <= 70) opt2 = it },
                    label = { Text("الخيار الثاني") },
                    singleLine = true
                )
                Text("أي خيار هو الصحيح؟", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { correctIdx = 0 },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (correctIdx == 0) "✅ الخيار 1" else "الخيار 1")
                    }
                    FilledTonalButton(
                        onClick = { correctIdx = 1 },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (correctIdx == 1) "✅ الخيار 2" else "الخيار 2")
                    }
                }
                OutlinedTextField(
                    value = explanation,
                    onValueChange = { if (it.length <= 130) explanation = it },
                    label = { Text("الحكمة أو الشرح بعد الإجابة (اختياري)") },
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                enabled = valid,
                onClick = {
                    onAdd(
                        PathStation(
                            id = "custom_${UUID.randomUUID().toString().take(6)}",
                            kind = StationKind.CUSTOM_SCENARIO,
                            title = stationTitle.trim(),
                            prompt = prompt.trim(),
                            options = listOf(opt1.trim(), opt2.trim()),
                            correctIndex = correctIdx,
                            explanation = explanation.trim().ifBlank { "أحسنت! تصرف جميل يرضي الله." }
                        )
                    )
                }
            ) {
                Text("إضافة للمسار")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun PathPlayerScreen(
    path: CustomPath,
    onBack: () -> Unit,
    onStationCompleted: (Int) -> Unit,
    onShare: () -> Unit
) {
    val tone = pathThemeTone(path.themeIndex)
    val (_, themeEmoji) = pathThemeLabel(path.themeIndex)
    var activeStationIdx by remember { mutableStateOf<Int?>(null) }

    val highestUnlocked = remember(path.completedIndices, path.stations.size) {
        var next = 0
        while (next < path.stations.size && path.completedIndices.contains(next)) {
            next++
        }
        next
    }

    AdaptiveCenteredColumn(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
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
                        .testTag("player_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$themeEmoji ${path.title}",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "تصميم: ${path.creatorName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("player_share_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "مشاركة المسار", tint = MaterialTheme.colorScheme.primary)
                }
            }

            // Stepping Stones Map
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(path.stations.size) { index ->
                    val station = path.stations[index]
                    val isDone = path.completedIndices.contains(index)
                    val isUnlocked = isDone || index <= highestUnlocked
                    val alignment = if (index % 2 == 0) Alignment.CenterStart else Alignment.CenterEnd

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = alignment
                        ) {
                            Surface(
                                onClick = { if (isUnlocked) activeStationIdx = index },
                                enabled = isUnlocked,
                                shape = RoundedCornerShape(24.dp),
                                color = when {
                                    isDone -> tone.container
                                    isUnlocked -> MaterialTheme.colorScheme.surface
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                },
                                tonalElevation = if (isUnlocked) 3.dp else 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth(0.84f)
                                    .border(
                                        width = 2.dp,
                                        color = if (isDone || isUnlocked) tone.accent else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .testTag("station_node_$index")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isDone) tone.accent
                                                else if (isUnlocked) tone.container
                                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        when {
                                            isDone -> Icon(Icons.Filled.CheckCircle, contentDescription = "مكتمل", tint = MaterialTheme.colorScheme.onPrimary)
                                            isUnlocked -> Text("${index + 1}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = tone.content)
                                            else -> Icon(Icons.Filled.Lock, contentDescription = "مغلق", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "المحطة ${index + 1}: ${station.title}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = when {
                                                isDone -> "تم اجتيازها بنجاح!"
                                                isUnlocked -> "اضغط للبدء"
                                                else -> "أكمل المحطة السابقة أولاً"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (index < path.stations.lastIndex) {
                            val trailColor = if (isDone) tone.accent else MaterialTheme.colorScheme.outline
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp)
                            ) {
                                val startX = if (index % 2 == 0) size.width * 0.35f else size.width * 0.65f
                                val endX = if (index % 2 == 0) size.width * 0.65f else size.width * 0.35f
                                drawLine(
                                    color = trailColor,
                                    start = Offset(startX, 0f),
                                    end = Offset(endX, size.height),
                                    strokeWidth = 6f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (path.isFullyCompleted) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (path.isFullyCompleted) "🏆" else "🏁",
                                style = MaterialTheme.typography.displaySmall
                            )
                            Text(
                                text = if (path.isFullyCompleted) "أتممت المسار بنجاح!" else "كأس نهاية المسار (+25 نجمة)",
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }

    if (activeStationIdx != null) {
        val idx = activeStationIdx!!
        val st = path.stations[idx]
        StationChallengeDialog(
            station = st,
            onDismiss = { activeStationIdx = null },
            onSolved = {
                onStationCompleted(idx)
                activeStationIdx = null
            }
        )
    }
}

@Composable
private fun StationChallengeDialog(
    station: PathStation,
    onDismiss: () -> Unit,
    onSolved: () -> Unit
) {
    var selected by remember { mutableStateOf<Int?>(null) }
    val isRight = selected == station.correctIndex

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(station.title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(station.prompt, style = MaterialTheme.typography.bodyLarge)
                station.options.forEachIndexed { i, opt ->
                    val highlight = when {
                        selected == null -> null
                        i == station.correctIndex && selected == i -> true
                        selected == i -> false
                        else -> null
                    }
                    ChoiceOptionCard(
                        text = opt,
                        selected = selected == i,
                        isCorrectHighlight = highlight,
                        enabled = !isRight,
                        onClick = { selected = i }
                    )
                }
                AnimatedVisibility(visible = selected != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isRight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = if (isRight) station.explanation else "حاول مرة أخرى وفكر في السلوك الحلال والأجمل!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isRight) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (isRight) {
                Button(
                    onClick = onSolved,
                    modifier = Modifier.testTag("station_complete_button")
                ) {
                    Text("متابعة في المسار ⭐")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}

@Composable
private fun SharePathDialog(
    path: CustomPath,
    onCopied: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("شارك المسار مع أقرانك 🤝") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "أرسل هذا الكود لصديقك ليتمكن من استيراد مسار «${path.title}» واللعب فيه على جهازه:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = path.shareCode,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(path.shareCode))
                            onCopied()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("copy_share_code_button")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("نسخ الكود")
                    }
                    Button(
                        onClick = {
                            val shareText = "تعال والعب مساري في تطبيق مسار القيم! 🌟\n" +
                                "اسم المسار: ${path.title}\n" +
                                "انسخ هذا الكود وأدخله في قسم المسارات:\n${path.shareCode}"
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "مشاركة مسار القيم"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("system_share_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إرسال")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("تم") }
        }
    )
}

@Composable
private fun ImportPeerPathDialog(
    onDismiss: () -> Unit,
    onImport: (code: String, onError: (String) -> Unit) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var codeInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("استيراد مسار صديق 🗺️") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "الصق رسالة أو كود المسار الذي أرسله لك صديقك (يبدأ بـ MASAR1:):",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = {
                        codeInput = it
                        errorText = null
                    },
                    label = { Text("كود المسار") },
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_code_input")
                )
                OutlinedButton(
                    onClick = {
                        val pasted = clipboard.getText()?.text ?: ""
                        if (pasted.isNotBlank()) {
                            codeInput = pasted
                            errorText = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("لصق من الحافظة")
                }
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = codeInput.isNotBlank(),
                onClick = {
                    onImport(codeInput) { err -> errorText = err }
                },
                modifier = Modifier.testTag("confirm_import_button")
            ) {
                Text("استيراد واللعب")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
