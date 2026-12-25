package com.example.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StudyDateUtils
import com.example.data.StudyTask
import com.example.data.TaskPriority
import com.example.data.TaskStatus
import com.example.data.TaskType
import com.example.ui.TaskFilter
import com.example.ui.components.SoftPlannerCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalPlannerColors
import java.util.Calendar

@Composable
fun TasksScreen(
    tasks: List<StudyTask>,
    notificationsEnabled: Boolean,
    onToggleTask: (StudyTask) -> Unit,
    onAddTask: (
        title: String,
        subject: String,
        type: TaskType,
        notes: String,
        dueMillis: Long,
        dueTimeText: String,
        reminderEnabled: Boolean,
        priority: TaskPriority,
    ) -> Unit,
    onUpdateTask: (
        taskId: String,
        title: String,
        subject: String,
        type: TaskType,
        notes: String,
        dueMillis: Long,
        dueTimeText: String,
        reminderEnabled: Boolean,
        priority: TaskPriority,
        status: TaskStatus,
    ) -> Unit,
    onDeleteTask: (String) -> Unit,
    onSeedSamples: () -> Unit,
) {
    val colors = LocalPlannerColors.current
    val strings = LocalAppStrings.current

    var filter by remember { mutableStateOf(TaskFilter.ALL) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var editingTask by remember { mutableStateOf<StudyTask?>(null) }
    var showTaskSheet by remember { mutableStateOf(false) }

    val filteredTasks = remember(tasks, filter, searchQuery) {
        tasks.filter { task ->
            val matchesFilter = when (filter) {
                TaskFilter.ALL -> true
                TaskFilter.IN_PROGRESS -> !task.completed
                TaskFilter.COMPLETED -> task.completed
            }
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                task.title.contains(q, ignoreCase = true) ||
                task.subject.contains(q, ignoreCase = true) ||
                task.notes.contains(q, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(10.dp))

        // Header matching PDF page 4 (Search on start/right, title centered, purple + circle on end/left)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = {
                    searchOpen = !searchOpen
                    if (!searchOpen) searchQuery = ""
                },
                modifier = Modifier.testTag("tasks_search_button"),
            ) {
                Icon(
                    imageVector = if (searchOpen) Icons.Outlined.Close else Icons.Rounded.Search,
                    contentDescription = strings.searchPlaceholder,
                    tint = colors.inkPrimary,
                    modifier = Modifier.size(25.dp),
                )
            }

            Text(
                text = strings.tasksTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary,
            )

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clickable {
                        editingTask = null
                        showTaskSheet = true
                    }
                    .testTag("add_task_button"),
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
                        contentDescription = strings.addTaskButton,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        AnimatedVisibility(visible = searchOpen) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchPlaceholder, color = colors.inkSubtle) },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedContainerColor = colors.card,
                    unfocusedContainerColor = colors.card,
                    focusedTextColor = colors.inkPrimary,
                    unfocusedTextColor = colors.inkPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp)
                    .testTag("tasks_search_input"),
            )
        }

        Spacer(Modifier.height(14.dp))

        // Segmented Pill Filter Bar matching sketch (الكل | قيد التنفيذ | مكتملة)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = colors.card,
            border = BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.7f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf(
                    TaskFilter.ALL to strings.filterAll,
                    TaskFilter.IN_PROGRESS to strings.filterInProgress,
                    TaskFilter.COMPLETED to strings.filterCompleted,
                ).forEach { (itemFilter, label) ->
                    val selected = filter == itemFilter
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (selected) colors.accent else Color.Transparent)
                            .clickable { filter = itemFilter }
                            .testTag("filter_${itemFilter.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) Color.White else colors.inkMuted,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (filteredTasks.isEmpty()) {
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
                            imageVector = Icons.Rounded.CheckCircleOutline,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = strings.emptyTasksTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.emptyTasksBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkMuted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            editingTask = null
                            showTaskSheet = true
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("empty_add_task_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.addTaskButton, style = MaterialTheme.typography.labelLarge)
                    }
                    if (tasks.isEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onSeedSamples,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("load_sample_tasks_button"),
                        ) {
                            Text(
                                text = strings.loadSamplesButton,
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
                items(filteredTasks, key = { it.id }) { task ->
                    TaskItemCard(
                        task = task,
                        onToggle = { onToggleTask(task) },
                        onClick = {
                            editingTask = task
                            showTaskSheet = true
                        },
                    )
                }
            }
        }
    }

    if (showTaskSheet) {
        AddEditTaskSheet(
            existingTask = editingTask,
            notificationsEnabled = notificationsEnabled,
            onDismiss = { showTaskSheet = false },
            onSave = { title, subject, type, notes, dueMillis, dueTimeText, reminderEnabled, priority ->
                val current = editingTask
                if (current == null) {
                    onAddTask(title, subject, type, notes, dueMillis, dueTimeText, reminderEnabled, priority)
                } else {
                    onUpdateTask(
                        current.id,
                        title,
                        subject,
                        type,
                        notes,
                        dueMillis,
                        dueTimeText,
                        reminderEnabled,
                        priority,
                        current.parsedStatus,
                    )
                }
                showTaskSheet = false
            },
            onDelete = { taskId ->
                onDeleteTask(taskId)
                showTaskSheet = false
            },
        )
    }
}

@Composable
private fun TaskItemCard(
    task: StudyTask,
    onToggle: () -> Unit,
    onClick: () -> Unit,
) {
    val colors = LocalPlannerColors.current
    val strings = LocalAppStrings.current
    val dueLabel = remember(task.dueDateMillis, task.dueTimeText, strings.isArabic) {
        StudyDateUtils.formatDueLabel(task.dueDateMillis, task.dueTimeText, strings.isArabic)
    }
    val typeLabel = when (task.parsedType) {
        TaskType.HOMEWORK -> strings.typeHomework
        TaskType.EXAM -> strings.typeExam
        TaskType.PROJECT -> strings.typeProject
        TaskType.READING -> strings.typeReading
    }
    val isExam = task.parsedType == TaskType.EXAM

    SoftPlannerCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_card_${task.id}"),
        cornerRadius = 22.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = if (task.completed) colors.inkSubtle else colors.inkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = dueLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkMuted,
                    )
                    if (task.reminderEnabled && !task.completed) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = strings.reminderLabel,
                            tint = colors.accent,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.accentSoft,
                    ) {
                        Text(
                            text = task.subject,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isExam) colors.examSoft else colors.pillTrack,
                    ) {
                        Text(
                            text = typeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isExam) colors.exam else colors.inkMuted,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            // Accessible 48dp touch target circular checkbox matching sketch
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggle)
                    .testTag("task_check_${task.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier.size(26.dp),
                    shape = CircleShape,
                    color = if (task.completed) colors.accent else Color.Transparent,
                    border = BorderStroke(
                        width = 2.dp,
                        color = if (task.completed) colors.accent else colors.accent.copy(alpha = 0.7f),
                    ),
                ) {
                    if (task.completed) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = strings.filterCompleted,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditTaskSheet(
    existingTask: StudyTask?,
    notificationsEnabled: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        subject: String,
        type: TaskType,
        notes: String,
        dueMillis: Long,
        dueTimeText: String,
        reminderEnabled: Boolean,
        priority: TaskPriority,
    ) -> Unit,
    onDelete: (String) -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalPlannerColors.current
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val initialCal = remember(existingTask) {
        Calendar.getInstance().apply {
            if (existingTask != null && existingTask.dueDateMillis > 0L) {
                timeInMillis = existingTask.dueDateMillis
            } else {
                add(Calendar.HOUR_OF_DAY, 2)
                set(Calendar.MINUTE, 0)
            }
        }
    }

    var title by remember(existingTask) { mutableStateOf(existingTask?.title.orEmpty()) }
    var subject by remember(existingTask) { mutableStateOf(existingTask?.subject.orEmpty()) }
    var notes by remember(existingTask) { mutableStateOf(existingTask?.notes.orEmpty()) }
    var selectedType by remember(existingTask) { mutableStateOf(existingTask?.parsedType ?: TaskType.HOMEWORK) }
    var selectedPriority by remember(existingTask) { mutableStateOf(existingTask?.parsedPriority ?: TaskPriority.MEDIUM) }
    var selectedMillis by remember(existingTask) { mutableLongStateOf(initialCal.timeInMillis) }
    var selectedHour by remember(existingTask) { mutableIntStateOf(initialCal.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember(existingTask) { mutableIntStateOf(initialCal.get(Calendar.MINUTE)) }
    var reminderEnabled by remember(existingTask) {
        mutableStateOf(existingTask?.reminderEnabled ?: notificationsEnabled)
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        reminderEnabled = granted
    }

    val quickSubjects = remember(strings.isArabic) {
        if (strings.isArabic) {
            listOf("الرياضيات", "اللغة الإنجليزية", "الأحياء", "الفيزياء", "الكيمياء", "التقنية الرقمية")
        } else {
            listOf("Math", "English", "Biology", "Physics", "Chemistry", "Digital Tech")
        }
    }

    val formattedTime = StudyDateUtils.formatTimeFromHourMinute(selectedHour, selectedMinute, strings.isArabic)
    val formattedDate = StudyDateUtils.formatDueLabel(selectedMillis, formattedTime, strings.isArabic)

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
                text = if (existingTask == null) strings.newTask else strings.editTask,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary,
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it.take(120)
                    validationError = null
                },
                label = { Text(strings.taskTitleLabel) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.cardBorder,
                ),
                modifier = Modifier.fillMaxWidth().testTag("task_title_input"),
            )

            OutlinedTextField(
                value = subject,
                onValueChange = {
                    subject = it.take(60)
                    validationError = null
                },
                label = { Text(strings.subjectLabel) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.cardBorder,
                ),
                modifier = Modifier.fillMaxWidth().testTag("task_subject_input"),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickSubjects.forEach { preset ->
                    FilterChip(
                        selected = subject == preset,
                        onClick = {
                            subject = preset
                            validationError = null
                        },
                        label = { Text(preset, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentSoft,
                            selectedLabelColor = colors.accent,
                        ),
                    )
                }
            }

            Text(strings.typeLabel, style = MaterialTheme.typography.titleSmall, color = colors.inkMuted)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    TaskType.HOMEWORK to strings.typeHomework,
                    TaskType.EXAM to strings.typeExam,
                    TaskType.PROJECT to strings.typeProject,
                    TaskType.READING to strings.typeReading,
                ).forEach { (type, label) ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accent,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }

            Text(strings.priorityLabel, style = MaterialTheme.typography.titleSmall, color = colors.inkMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    TaskPriority.HIGH to strings.priorityHigh,
                    TaskPriority.MEDIUM to strings.priorityMedium,
                    TaskPriority.LOW to strings.priorityLow,
                ).forEach { (prio, label) ->
                    FilterChip(
                        selected = selectedPriority == prio,
                        onClick = { selectedPriority = prio },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentSoft,
                            selectedLabelColor = colors.accent,
                        ),
                    )
                }
            }

            // Date & Time Pickers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = selectedMillis }
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val updated = Calendar.getInstance().apply {
                                    set(y, m, d, selectedHour, selectedMinute, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                selectedMillis = updated.timeInMillis
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH),
                        ).show()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = formattedDate.substringBefore(" •"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hourOfDay, minute ->
                                selectedHour = hourOfDay
                                selectedMinute = minute
                                val updated = Calendar.getInstance().apply {
                                    timeInMillis = selectedMillis
                                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                                    set(Calendar.MINUTE, minute)
                                    set(Calendar.SECOND, 0)
                                }
                                selectedMillis = updated.timeInMillis
                            },
                            selectedHour,
                            selectedMinute,
                            false,
                        ).show()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(formattedTime, maxLines = 1)
                }
            }

            // Reminder switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(strings.reminderLabel, style = MaterialTheme.typography.bodyLarge, color = colors.inkPrimary)
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { wantEnable ->
                        if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            reminderEnabled = wantEnable
                        }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent),
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(500) },
                label = { Text(strings.notesLabel) },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.cardBorder,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.danger,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (existingTask != null) {
                    OutlinedButton(
                        onClick = { onDelete(existingTask.id) },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.5f)),
                        modifier = Modifier.height(50.dp).testTag("delete_task_button"),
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
                        if (title.isBlank() || subject.isBlank()) {
                            validationError = if (strings.isArabic) {
                                "يرجى إدخال عنوان المهمة واسم المادة"
                            } else {
                                "Please enter both task title and subject"
                            }
                            return@Button
                        }
                        onSave(
                            title.trim(),
                            subject.trim(),
                            selectedType,
                            notes.trim(),
                            selectedMillis,
                            formattedTime,
                            reminderEnabled,
                            selectedPriority,
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("save_task_button"),
                ) {
                    Text(strings.save, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
