package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Room
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ScheduleEntry
import com.example.data.StudyDateUtils
import com.example.ui.components.SoftPlannerCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalPlannerColors
import com.example.ui.theme.SubjectPaletteLight
import com.example.ui.theme.SubjectPaletteSoftBgDark
import com.example.ui.theme.SubjectPaletteSoftBgLight

@Composable
fun ScheduleScreen(
    schedule: List<ScheduleEntry>,
    onAddEntry: (subject: String, dayOfWeek: Int, startMin: Int, endMin: Int, room: String, colorIdx: Int) -> Unit,
    onUpdateEntry: (id: String, subject: String, dayOfWeek: Int, startMin: Int, endMin: Int, room: String, colorIdx: Int) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onSeedSchedule: () -> Unit,
) {
    val colors = LocalPlannerColors.current
    val strings = LocalAppStrings.current

    var selectedDay by remember { mutableIntStateOf(StudyDateUtils.currentDayOfWeekIndex()) }
    var editingEntry by remember { mutableStateOf<ScheduleEntry?>(null) }
    var showSheet by remember { mutableStateOf(false) }

    val dayEntries = remember(schedule, selectedDay) {
        schedule.filter { it.dayOfWeek == selectedDay }.sortedBy { it.startTimeMinutes }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(10.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.accentSoft,
            ) {
                Text(
                    text = "${dayEntries.size} ${strings.classesCount}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }

            Text(
                text = strings.scheduleTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary,
            )

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clickable {
                        editingEntry = null
                        showSheet = true
                    }
                    .testTag("add_class_button"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = strings.addClassButton,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Weekly day chips (Sun..Sat)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            (0..6).forEach { dayIdx ->
                val selected = selectedDay == dayIdx
                val count = schedule.count { it.dayOfWeek == dayIdx }
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { selectedDay = dayIdx }
                        .testTag("day_chip_$dayIdx"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) colors.accent else colors.card,
                    border = BorderStroke(
                        1.dp,
                        if (selected) colors.accent else colors.cardBorder.copy(alpha = 0.7f),
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = StudyDateUtils.dayName(dayIdx, strings.isArabic),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else colors.inkPrimary,
                        )
                        if (count > 0) {
                            Spacer(Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) Color.White else colors.accent)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        if (dayEntries.isEmpty()) {
            SoftPlannerCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 34.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(colors.accentSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = strings.emptyScheduleTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.emptyScheduleBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkMuted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            editingEntry = null
                            showSheet = true
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("empty_add_class_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.addClassButton, style = MaterialTheme.typography.labelLarge)
                    }
                    if (schedule.isEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onSeedSchedule,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("load_sample_schedule_button"),
                        ) {
                            Text(
                                text = strings.loadSampleSchedule,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.accent,
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(dayEntries, key = { it.id }) { entry ->
                    ScheduleEntryCard(
                        entry = entry,
                        onClick = {
                            editingEntry = entry
                            showSheet = true
                        },
                    )
                }
            }
        }
    }

    if (showSheet) {
        AddEditClassSheet(
            existing = editingEntry,
            defaultDay = selectedDay,
            onDismiss = { showSheet = false },
            onSave = { subject, day, start, end, room, colorIdx ->
                val current = editingEntry
                if (current == null) {
                    onAddEntry(subject, day, start, end, room, colorIdx)
                } else {
                    onUpdateEntry(current.id, subject, day, start, end, room, colorIdx)
                }
                selectedDay = day
                showSheet = false
            },
            onDelete = { id ->
                onDeleteEntry(id)
                showSheet = false
            },
        )
    }
}

@Composable
private fun ScheduleEntryCard(
    entry: ScheduleEntry,
    onClick: () -> Unit,
) {
    val colors = LocalPlannerColors.current
    val strings = LocalAppStrings.current
    val colorIdx = entry.colorIndex.coerceIn(0, SubjectPaletteLight.lastIndex)
    val accent = SubjectPaletteLight[colorIdx]
    val softBg = if (colors.isDark) SubjectPaletteSoftBgDark[colorIdx] else SubjectPaletteSoftBgLight[colorIdx]

    SoftPlannerCard(
        modifier = Modifier.fillMaxWidth().testTag("schedule_card_${entry.id}"),
        cornerRadius = 22.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent),
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.subject,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (entry.roomOrNote.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.Room,
                            contentDescription = null,
                            tint = colors.inkSubtle,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = entry.roomOrNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkMuted,
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = softBg,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = StudyDateUtils.formatMinutes(entry.startTimeMinutes, strings.isArabic),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                    Text(
                        text = StudyDateUtils.formatMinutes(entry.endTimeMinutes, strings.isArabic),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkMuted,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditClassSheet(
    existing: ScheduleEntry?,
    defaultDay: Int,
    onDismiss: () -> Unit,
    onSave: (subject: String, day: Int, start: Int, end: Int, room: String, colorIdx: Int) -> Unit,
    onDelete: (String) -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalPlannerColors.current
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var subject by remember(existing) { mutableStateOf(existing?.subject.orEmpty()) }
    var day by remember(existing) { mutableIntStateOf(existing?.dayOfWeek ?: defaultDay) }
    var startMin by remember(existing) { mutableIntStateOf(existing?.startTimeMinutes ?: 480) }
    var endMin by remember(existing) { mutableIntStateOf(existing?.endTimeMinutes ?: 525) }
    var room by remember(existing) { mutableStateOf(existing?.roomOrNote.orEmpty()) }
    var colorIdx by remember(existing) { mutableIntStateOf(existing?.colorIndex ?: 0) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val quickSubjects = remember(strings.isArabic) {
        if (strings.isArabic) {
            listOf("الرياضيات", "اللغة الإنجليزية", "الأحياء", "الفيزياء", "الكيمياء", "التقنية الرقمية")
        } else {
            listOf("Math", "English", "Biology", "Physics", "Chemistry", "Digital Tech")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.card,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (existing == null) strings.newClass else strings.editClass,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary,
            )

            OutlinedTextField(
                value = subject,
                onValueChange = {
                    subject = it.take(60)
                    errorMsg = null
                },
                label = { Text(strings.subjectLabel) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.cardBorder,
                ),
                modifier = Modifier.fillMaxWidth().testTag("class_subject_input"),
            )

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickSubjects.forEach { preset ->
                    FilterChip(
                        selected = subject == preset,
                        onClick = {
                            subject = preset
                            errorMsg = null
                        },
                        label = { Text(preset) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentSoft,
                            selectedLabelColor = colors.accent,
                        ),
                    )
                }
            }

            Text(strings.dayLabel, style = MaterialTheme.typography.titleSmall, color = colors.inkMuted)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                (0..6).forEach { idx ->
                    FilterChip(
                        selected = day == idx,
                        onClick = { day = idx },
                        label = { Text(StudyDateUtils.dayName(idx, strings.isArabic)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accent,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, m ->
                                val nextStart = (h * 60 + m).coerceIn(0, 1438)
                                startMin = nextStart
                                if (endMin <= nextStart) {
                                    endMin = (nextStart + 45).coerceAtMost(1440)
                                }
                            },
                            startMin / 60,
                            startMin % 60,
                            false,
                        ).show()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(StudyDateUtils.formatMinutes(startMin, strings.isArabic))
                }

                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, m ->
                                val chosen = (h * 60 + m).coerceIn(1, 1440)
                                if (chosen > startMin) {
                                    endMin = chosen
                                    errorMsg = null
                                } else {
                                    errorMsg = if (strings.isArabic) {
                                        "يجب أن يكون وقت النهاية بعد البداية"
                                    } else {
                                        "End time must be after start time"
                                    }
                                }
                            },
                            endMin / 60,
                            endMin % 60,
                            false,
                        ).show()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(StudyDateUtils.formatMinutes(endMin, strings.isArabic))
                }
            }

            OutlinedTextField(
                value = room,
                onValueChange = { room = it.take(80) },
                label = { Text(strings.roomLabel) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.cardBorder,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(strings.colorLabel, style = MaterialTheme.typography.titleSmall, color = colors.inkMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SubjectPaletteLight.forEachIndexed { index, swatch ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { colorIdx = index },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(swatch),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (colorIdx == index) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Text(errorMsg.orEmpty(), style = MaterialTheme.typography.bodySmall, color = colors.danger)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (existing != null) {
                    OutlinedButton(
                        onClick = { onDelete(existing.id) },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.5f)),
                        modifier = Modifier.height(50.dp).testTag("delete_class_button"),
                    ) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = strings.delete,
                            tint = colors.danger,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Button(
                    onClick = {
                        if (subject.isBlank()) {
                            errorMsg = if (strings.isArabic) "يرجى إدخال اسم المادة" else "Please enter a subject"
                            return@Button
                        }
                        if (endMin <= startMin) {
                            errorMsg = if (strings.isArabic) {
                                "يجب أن يكون وقت النهاية بعد البداية"
                            } else {
                                "End time must be after start time"
                            }
                            return@Button
                        }
                        onSave(subject.trim(), day, startMin, endMin, room.trim(), colorIdx)
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("save_class_button"),
                ) {
                    Text(strings.save, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
