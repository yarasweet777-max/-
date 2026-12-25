package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ScheduleEntry
import com.example.data.StudyPlannerRepository
import com.example.data.StudyTask
import com.example.data.TaskPriority
import com.example.data.TaskStatus
import com.example.data.TaskType
import com.example.data.UserProfile
import com.example.reminders.ReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class TaskFilter {
    ALL,
    IN_PROGRESS,
    COMPLETED,
}

class StudyPlannerViewModel(
    private val repository: StudyPlannerRepository,
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeProfile()
        .map<UserProfile, UiState<UserProfile>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing profile", error)
            emit(UiState.Error(error.message ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val tasksState: StateFlow<UiState<List<StudyTask>>> = repository.observeTasks()
        .map<List<StudyTask>, UiState<List<StudyTask>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing tasks", error)
            emit(UiState.Error(error.message ?: "Failed to load tasks"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val scheduleState: StateFlow<UiState<List<ScheduleEntry>>> = repository.observeSchedule()
        .map<List<ScheduleEntry>, UiState<List<ScheduleEntry>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing schedule", error)
            emit(UiState.Error(error.message ?: "Failed to load schedule"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    init {
        viewModelScope.launch {
            repository.ensureDefaultProfile()
        }
    }

    fun updateProfile(
        displayName: String? = null,
        bio: String? = null,
        notificationsEnabled: Boolean? = null,
        darkModeEnabled: Boolean? = null,
        languageCode: String? = null,
        successMessage: String? = null,
    ) {
        viewModelScope.launch {
            val result = repository.updateProfile(
                displayName = displayName,
                bio = bio,
                notificationsEnabled = notificationsEnabled,
                darkModeEnabled = darkModeEnabled,
                languageCode = languageCode,
            )
            if (result.isSuccess && successMessage != null) {
                _events.tryEmit(successMessage)
            } else if (result.isFailure) {
                _events.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "تعذّر حفظ التغييرات")
            }
        }
    }

    fun addTask(
        appContext: Context,
        notificationsEnabled: Boolean,
        title: String,
        subject: String,
        taskType: TaskType,
        notes: String,
        dueDateMillis: Long,
        dueTimeText: String,
        reminderEnabled: Boolean,
        priority: TaskPriority,
        successMessage: String,
    ) {
        viewModelScope.launch {
            val result = repository.addTask(
                title = title,
                subject = subject,
                taskType = taskType,
                notes = notes,
                dueDateMillis = dueDateMillis,
                dueTimeText = dueTimeText,
                reminderEnabled = reminderEnabled,
                priority = priority,
            )
            result.onSuccess { taskId ->
                ReminderScheduler.scheduleTaskReminder(
                    appContext,
                    StudyTask(
                        id = taskId,
                        title = title.trim(),
                        subject = subject.trim(),
                        taskType = taskType.name,
                        notes = notes.trim(),
                        dueDateMillis = dueDateMillis,
                        dueTimeText = dueTimeText,
                        reminderEnabled = reminderEnabled,
                        priority = priority.name,
                        status = TaskStatus.IN_PROGRESS.name,
                    ),
                    notificationsEnabled,
                )
                _events.tryEmit(successMessage)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "تعذّر حفظ المهمة")
            }
        }
    }

    fun updateTask(
        appContext: Context,
        notificationsEnabled: Boolean,
        taskId: String,
        title: String,
        subject: String,
        taskType: TaskType,
        notes: String,
        dueDateMillis: Long,
        dueTimeText: String,
        reminderEnabled: Boolean,
        priority: TaskPriority,
        status: TaskStatus,
        successMessage: String,
    ) {
        viewModelScope.launch {
            val result = repository.updateTask(
                taskId = taskId,
                title = title,
                subject = subject,
                taskType = taskType,
                notes = notes,
                dueDateMillis = dueDateMillis,
                dueTimeText = dueTimeText,
                reminderEnabled = reminderEnabled,
                priority = priority,
                status = status,
            )
            result.onSuccess {
                ReminderScheduler.scheduleTaskReminder(
                    appContext,
                    StudyTask(
                        id = taskId,
                        title = title.trim(),
                        subject = subject.trim(),
                        taskType = taskType.name,
                        notes = notes.trim(),
                        dueDateMillis = dueDateMillis,
                        dueTimeText = dueTimeText,
                        reminderEnabled = reminderEnabled,
                        priority = priority.name,
                        status = status.name,
                    ),
                    notificationsEnabled,
                )
                _events.tryEmit(successMessage)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "تعذّر تحديث المهمة")
            }
        }
    }

    fun toggleTaskStatus(appContext: Context, task: StudyTask, notificationsEnabled: Boolean) {
        viewModelScope.launch {
            val newCompleted = !task.completed
            val result = repository.toggleTaskStatus(task.id, newCompleted)
            result.onSuccess {
                ReminderScheduler.scheduleTaskReminder(
                    appContext,
                    task.copy(status = if (newCompleted) TaskStatus.COMPLETED.name else TaskStatus.IN_PROGRESS.name),
                    notificationsEnabled,
                )
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "تعذّر تحديث حالة المهمة")
            }
        }
    }

    fun deleteTask(appContext: Context, taskId: String, successMessage: String) {
        viewModelScope.launch {
            val result = repository.deleteTask(taskId)
            result.onSuccess {
                ReminderScheduler.cancelTaskReminder(appContext, taskId)
                _events.tryEmit(successMessage)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "تعذّر حذف المهمة")
            }
        }
    }

    fun addScheduleEntry(
        subject: String,
        dayOfWeek: Int,
        startTimeMinutes: Int,
        endTimeMinutes: Int,
        roomOrNote: String,
        colorIndex: Int,
        successMessage: String,
    ) {
        viewModelScope.launch {
            val result = repository.addScheduleEntry(
                subject = subject,
                dayOfWeek = dayOfWeek,
                startTimeMinutes = startTimeMinutes,
                endTimeMinutes = endTimeMinutes,
                roomOrNote = roomOrNote,
                colorIndex = colorIndex,
            )
            if (result.isSuccess) {
                _events.tryEmit(successMessage)
            } else {
                _events.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "تعذّر إضافة الحصة")
            }
        }
    }

    fun updateScheduleEntry(
        entryId: String,
        subject: String,
        dayOfWeek: Int,
        startTimeMinutes: Int,
        endTimeMinutes: Int,
        roomOrNote: String,
        colorIndex: Int,
        successMessage: String,
    ) {
        viewModelScope.launch {
            val result = repository.updateScheduleEntry(
                entryId = entryId,
                subject = subject,
                dayOfWeek = dayOfWeek,
                startTimeMinutes = startTimeMinutes,
                endTimeMinutes = endTimeMinutes,
                roomOrNote = roomOrNote,
                colorIndex = colorIndex,
            )
            if (result.isSuccess) {
                _events.tryEmit(successMessage)
            } else {
                _events.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "تعذّر تعديل الحصة")
            }
        }
    }

    fun deleteScheduleEntry(entryId: String, successMessage: String) {
        viewModelScope.launch {
            val result = repository.deleteScheduleEntry(entryId)
            if (result.isSuccess) {
                _events.tryEmit(successMessage)
            } else {
                _events.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "تعذّر حذف الحصة")
            }
        }
    }

    fun seedSampleTasks() {
        viewModelScope.launch {
            val result = repository.seedSampleTasks()
            if (result.isFailure) {
                _events.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "تعذّر إضافة الأمثلة")
            }
        }
    }

    fun seedSampleSchedule() {
        viewModelScope.launch {
            val result = repository.seedSampleSchedule()
            if (result.isFailure) {
                _events.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "تعذّر إضافة الجدول النموذجي")
            }
        }
    }

    private companion object {
        const val TAG = "StudyPlannerVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
