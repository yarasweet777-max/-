package com.example.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class StudyPlannerRepository(
    private val dao: StudyPlannerDao,
) {
    fun observeProfile(): Flow<UserProfile> =
        dao.observeProfile().map { entity ->
            entity?.let {
                UserProfile(
                    displayName = it.displayName,
                    bio = it.bio,
                    photoUrl = "",
                    notificationsEnabled = it.notificationsEnabled,
                    darkModeEnabled = it.darkModeEnabled,
                    languageCode = it.languageCode,
                )
            } ?: UserProfile()
        }

    suspend fun ensureDefaultProfile() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(
                UserProfileEntity(
                    id = 1,
                    displayName = "يارا",
                    bio = "طالبة مجتهدة ♡",
                    notificationsEnabled = true,
                    darkModeEnabled = false,
                    languageCode = "ar",
                )
            )
        }
    }

    suspend fun updateProfile(
        displayName: String? = null,
        bio: String? = null,
        notificationsEnabled: Boolean? = null,
        darkModeEnabled: Boolean? = null,
        languageCode: String? = null,
    ): Result<Unit> = runSafe {
        val current = dao.getProfileOnce() ?: UserProfileEntity(
            id = 1,
            displayName = "يارا",
            bio = "طالبة مجتهدة ♡",
            notificationsEnabled = true,
            darkModeEnabled = false,
            languageCode = "ar",
        )
        dao.upsertProfile(
            current.copy(
                displayName = displayName?.trim()?.take(80)?.ifBlank { current.displayName } ?: current.displayName,
                bio = bio?.trim()?.take(120) ?: current.bio,
                notificationsEnabled = notificationsEnabled ?: current.notificationsEnabled,
                darkModeEnabled = darkModeEnabled ?: current.darkModeEnabled,
                languageCode = languageCode?.takeIf { it == "ar" || it == "en" } ?: current.languageCode,
            )
        )
    }

    fun observeTasks(): Flow<List<StudyTask>> =
        dao.observeTasks().map { list ->
            list.map {
                StudyTask(
                    id = it.id,
                    title = it.title,
                    subject = it.subject,
                    taskType = it.taskType,
                    notes = it.notes,
                    dueDateMillis = it.dueDateMillis,
                    dueTimeText = it.dueTimeText,
                    reminderEnabled = it.reminderEnabled,
                    priority = it.priority,
                    status = it.status,
                    createdAtMillis = it.createdAtMillis,
                )
            }
        }

    suspend fun addTask(
        title: String,
        subject: String,
        taskType: TaskType,
        notes: String,
        dueDateMillis: Long,
        dueTimeText: String,
        reminderEnabled: Boolean,
        priority: TaskPriority,
    ): Result<String> = runSafe {
        val cleanTitle = title.trim().take(120)
        val cleanSubject = subject.trim().take(60)
        require(cleanTitle.isNotEmpty()) { "Title is required" }
        require(cleanSubject.isNotEmpty()) { "Subject is required" }
        val id = UUID.randomUUID().toString()
        dao.insertTask(
            StudyTaskEntity(
                id = id,
                title = cleanTitle,
                subject = cleanSubject,
                taskType = taskType.name,
                notes = notes.trim().take(500),
                dueDateMillis = dueDateMillis.coerceAtLeast(0L),
                dueTimeText = dueTimeText.trim().ifBlank { "8:00 م" }.take(20),
                reminderEnabled = reminderEnabled,
                priority = priority.name,
                status = TaskStatus.IN_PROGRESS.name,
                createdAtMillis = System.currentTimeMillis(),
            )
        )
        id
    }

    suspend fun updateTask(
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
    ): Result<Unit> = runSafe {
        val existing = dao.getTaskById(taskId)
        dao.updateTask(
            StudyTaskEntity(
                id = taskId,
                title = title.trim().take(120),
                subject = subject.trim().take(60),
                taskType = taskType.name,
                notes = notes.trim().take(500),
                dueDateMillis = dueDateMillis.coerceAtLeast(0L),
                dueTimeText = dueTimeText.trim().ifBlank { "8:00 م" }.take(20),
                reminderEnabled = reminderEnabled,
                priority = priority.name,
                status = status.name,
                createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis(),
            )
        )
    }

    suspend fun toggleTaskStatus(taskId: String, completed: Boolean): Result<Unit> = runSafe {
        val newStatus = if (completed) TaskStatus.COMPLETED else TaskStatus.IN_PROGRESS
        dao.updateTaskStatus(taskId, newStatus.name)
    }

    suspend fun deleteTask(taskId: String): Result<Unit> = runSafe {
        dao.deleteTaskById(taskId)
    }

    fun observeSchedule(): Flow<List<ScheduleEntry>> =
        dao.observeSchedule().map { list ->
            list.map {
                ScheduleEntry(
                    id = it.id,
                    subject = it.subject,
                    dayOfWeek = it.dayOfWeek,
                    startTimeMinutes = it.startTimeMinutes,
                    endTimeMinutes = it.endTimeMinutes,
                    roomOrNote = it.roomOrNote,
                    colorIndex = it.colorIndex,
                )
            }
        }

    suspend fun addScheduleEntry(
        subject: String,
        dayOfWeek: Int,
        startTimeMinutes: Int,
        endTimeMinutes: Int,
        roomOrNote: String,
        colorIndex: Int,
    ): Result<String> = runSafe {
        val cleanSubject = subject.trim().take(60)
        require(cleanSubject.isNotEmpty()) { "Subject is required" }
        val safeStart = startTimeMinutes.coerceIn(0, 1438)
        val safeEnd = endTimeMinutes.coerceIn(safeStart + 1, 1440)
        val id = UUID.randomUUID().toString()
        dao.insertScheduleEntry(
            ScheduleEntryEntity(
                id = id,
                subject = cleanSubject,
                dayOfWeek = dayOfWeek.coerceIn(0, 6),
                startTimeMinutes = safeStart,
                endTimeMinutes = safeEnd,
                roomOrNote = roomOrNote.trim().take(80),
                colorIndex = colorIndex.coerceIn(0, 5),
            )
        )
        id
    }

    suspend fun updateScheduleEntry(
        entryId: String,
        subject: String,
        dayOfWeek: Int,
        startTimeMinutes: Int,
        endTimeMinutes: Int,
        roomOrNote: String,
        colorIndex: Int,
    ): Result<Unit> = runSafe {
        val safeStart = startTimeMinutes.coerceIn(0, 1438)
        val safeEnd = endTimeMinutes.coerceIn(safeStart + 1, 1440)
        dao.updateScheduleEntry(
            ScheduleEntryEntity(
                id = entryId,
                subject = subject.trim().take(60),
                dayOfWeek = dayOfWeek.coerceIn(0, 6),
                startTimeMinutes = safeStart,
                endTimeMinutes = safeEnd,
                roomOrNote = roomOrNote.trim().take(80),
                colorIndex = colorIndex.coerceIn(0, 5),
            )
        )
    }

    suspend fun deleteScheduleEntry(entryId: String): Result<Unit> = runSafe {
        dao.deleteScheduleEntryById(entryId)
    }

    suspend fun seedSampleTasks(): Result<Unit> = runSafe {
        val now = System.currentTimeMillis()
        dao.insertTasks(
            listOf(
                StudyTaskEntity(
                    id = UUID.randomUUID().toString(),
                    title = "حل واجب الرياضيات",
                    subject = "الرياضيات",
                    taskType = TaskType.HOMEWORK.name,
                    notes = "تمارين الفصل الثاني من كتاب الطالب",
                    dueDateMillis = StudyDateUtils.millisForOffsetDays(0, 20, 0),
                    dueTimeText = "8:00 م",
                    reminderEnabled = true,
                    priority = TaskPriority.HIGH.name,
                    status = TaskStatus.IN_PROGRESS.name,
                    createdAtMillis = now,
                ),
                StudyTaskEntity(
                    id = UUID.randomUUID().toString(),
                    title = "مذاكرة اختبار الأحياء",
                    subject = "الأحياء",
                    taskType = TaskType.EXAM.name,
                    notes = "مراجعة الملخص والرسومات التوضيحية",
                    dueDateMillis = StudyDateUtils.millisForOffsetDays(1, 19, 0),
                    dueTimeText = "7:00 م",
                    reminderEnabled = true,
                    priority = TaskPriority.HIGH.name,
                    status = TaskStatus.IN_PROGRESS.name,
                    createdAtMillis = now + 1,
                ),
                StudyTaskEntity(
                    id = UUID.randomUUID().toString(),
                    title = "قراءة الفصل الثالث",
                    subject = "اللغة الإنجليزية",
                    taskType = TaskType.READING.name,
                    notes = "تدوين الكلمات الجديدة في الدفتر",
                    dueDateMillis = StudyDateUtils.millisForOffsetDays(3, 18, 0),
                    dueTimeText = "6:00 م",
                    reminderEnabled = true,
                    priority = TaskPriority.MEDIUM.name,
                    status = TaskStatus.IN_PROGRESS.name,
                    createdAtMillis = now + 2,
                ),
            )
        )
    }

    suspend fun seedSampleSchedule(): Result<Unit> = runSafe {
        val today = StudyDateUtils.currentDayOfWeekIndex()
        dao.insertScheduleEntries(
            listOf(
                ScheduleEntryEntity(UUID.randomUUID().toString(), "الرياضيات", today, 480, 525, "الحصة الأولى", 0),
                ScheduleEntryEntity(UUID.randomUUID().toString(), "اللغة الإنجليزية", today, 600, 645, "الحصة الثالثة", 1),
                ScheduleEntryEntity(UUID.randomUUID().toString(), "الأحياء", today, 690, 735, "المعمل", 3),
                ScheduleEntryEntity(UUID.randomUUID().toString(), "الفيزياء", (today + 1) % 7, 480, 525, "الحصة الأولى", 2),
                ScheduleEntryEntity(UUID.randomUUID().toString(), "التقنية الرقمية", (today + 1) % 7, 540, 585, "معمل الحاسب", 5),
                ScheduleEntryEntity(UUID.randomUUID().toString(), "الكيمياء", (today + 2) % 7, 510, 555, "الحصة الثانية", 4),
            )
        )
    }

    private suspend fun <T> runSafe(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}
