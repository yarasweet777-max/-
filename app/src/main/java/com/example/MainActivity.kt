package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.StudyPlannerDatabase
import com.example.data.StudyPlannerRepository
import com.example.data.UserProfile
import com.example.reminders.ReminderScheduler
import com.example.ui.StudyPlannerViewModel
import com.example.ui.UiState
import com.example.ui.components.AppTab
import com.example.ui.components.LavenderBottomNavBar
import com.example.ui.components.LavenderDreamBackground
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.EnglishStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.StudyPlannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderScheduler.ensureChannel(this)
        setContent {
            StudyPlannerAppRoot()
        }
    }
}

@Composable
fun StudyPlannerAppRoot() {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: StudyPlannerViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = StudyPlannerDatabase.getInstance(app)
                StudyPlannerViewModel(repository = StudyPlannerRepository(db.dao()))
            }
        },
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val scheduleState by viewModel.scheduleState.collectAsStateWithLifecycle()

    val profile: UserProfile = (profileState as? UiState.Success)?.data ?: UserProfile()
    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val schedule = (scheduleState as? UiState.Success)?.data.orEmpty()

    val darkMode = profile.darkModeEnabled
    val languageCode = profile.languageCode
    val notificationsEnabled = profile.notificationsEnabled
    val isArabic = languageCode != "en"
    val strings = if (isArabic) ArabicStrings else EnglishStrings
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    var currentTab by remember { mutableStateOf(AppTab.HOME) }

    BackHandler(enabled = currentTab != AppTab.HOME) {
        currentTab = AppTab.HOME
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(tasks, notificationsEnabled) {
        val appContext = context.applicationContext
        tasks.forEach { task ->
            ReminderScheduler.scheduleTaskReminder(appContext, task, notificationsEnabled)
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppStrings provides strings,
    ) {
        StudyPlannerTheme(darkTheme = darkMode) {
            LavenderDreamBackground(
                showBottomBow = currentTab == AppTab.SETTINGS,
            ) {
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        LavenderBottomNavBar(
                            currentTab = currentTab,
                            onTabSelected = { currentTab = it },
                        )
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding()),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 600.dp),
                        ) {
                            Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                                when (tab) {
                                    AppTab.HOME -> HomeScreen(
                                        profile = profile,
                                        fallbackName = profile.displayName,
                                        fallbackPhotoUrl = null,
                                        tasks = tasks,
                                        schedule = schedule,
                                        onOpenTasks = { currentTab = AppTab.TASKS },
                                        onOpenSchedule = { currentTab = AppTab.SCHEDULE },
                                        onOpenSettings = { currentTab = AppTab.SETTINGS },
                                        onNotificationClick = { currentTab = AppTab.TASKS },
                                    )

                                    AppTab.TASKS -> TasksScreen(
                                        tasks = tasks,
                                        notificationsEnabled = notificationsEnabled,
                                        onToggleTask = { task ->
                                            viewModel.toggleTaskStatus(
                                                appContext = context.applicationContext,
                                                task = task,
                                                notificationsEnabled = notificationsEnabled,
                                            )
                                        },
                                        onAddTask = { title, subject, type, notes, dueMillis, dueTimeText, reminderEnabled, priority ->
                                            viewModel.addTask(
                                                appContext = context.applicationContext,
                                                notificationsEnabled = notificationsEnabled,
                                                title = title,
                                                subject = subject,
                                                taskType = type,
                                                notes = notes,
                                                dueDateMillis = dueMillis,
                                                dueTimeText = dueTimeText,
                                                reminderEnabled = reminderEnabled,
                                                priority = priority,
                                                successMessage = strings.taskSaved,
                                            )
                                        },
                                        onUpdateTask = { taskId, title, subject, type, notes, dueMillis, dueTimeText, reminderEnabled, priority, status ->
                                            viewModel.updateTask(
                                                appContext = context.applicationContext,
                                                notificationsEnabled = notificationsEnabled,
                                                taskId = taskId,
                                                title = title,
                                                subject = subject,
                                                taskType = type,
                                                notes = notes,
                                                dueDateMillis = dueMillis,
                                                dueTimeText = dueTimeText,
                                                reminderEnabled = reminderEnabled,
                                                priority = priority,
                                                status = status,
                                                successMessage = strings.taskSaved,
                                            )
                                        },
                                        onDeleteTask = { taskId ->
                                            viewModel.deleteTask(
                                                appContext = context.applicationContext,
                                                taskId = taskId,
                                                successMessage = strings.taskDeleted,
                                            )
                                        },
                                        onSeedSamples = { viewModel.seedSampleTasks() },
                                    )

                                    AppTab.SCHEDULE -> ScheduleScreen(
                                        schedule = schedule,
                                        onAddEntry = { subject, day, start, end, room, colorIdx ->
                                            viewModel.addScheduleEntry(
                                                subject = subject,
                                                dayOfWeek = day,
                                                startTimeMinutes = start,
                                                endTimeMinutes = end,
                                                roomOrNote = room,
                                                colorIndex = colorIdx,
                                                successMessage = strings.classSaved,
                                            )
                                        },
                                        onUpdateEntry = { id, subject, day, start, end, room, colorIdx ->
                                            viewModel.updateScheduleEntry(
                                                entryId = id,
                                                subject = subject,
                                                dayOfWeek = day,
                                                startTimeMinutes = start,
                                                endTimeMinutes = end,
                                                roomOrNote = room,
                                                colorIndex = colorIdx,
                                                successMessage = strings.classSaved,
                                            )
                                        },
                                        onDeleteEntry = { id ->
                                            viewModel.deleteScheduleEntry(
                                                entryId = id,
                                                successMessage = strings.classDeleted,
                                            )
                                        },
                                        onSeedSchedule = { viewModel.seedSampleSchedule() },
                                    )

                                    AppTab.SETTINGS -> SettingsScreen(
                                        profile = profile,
                                        notificationsEnabled = notificationsEnabled,
                                        darkModeEnabled = darkMode,
                                        languageCode = languageCode,
                                        onToggleNotifications = { enabled ->
                                            viewModel.updateProfile(notificationsEnabled = enabled)
                                        },
                                        onToggleDarkMode = { enabled ->
                                            viewModel.updateProfile(darkModeEnabled = enabled)
                                        },
                                        onToggleLanguage = {
                                            val next = if (languageCode == "ar") "en" else "ar"
                                            viewModel.updateProfile(languageCode = next)
                                        },
                                        onUpdateProfileInfo = { name, bio ->
                                            viewModel.updateProfile(
                                                displayName = name,
                                                bio = bio,
                                                successMessage = strings.profileUpdated,
                                            )
                                        },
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
