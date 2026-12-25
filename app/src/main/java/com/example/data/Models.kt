package com.example.data

import java.util.Calendar

enum class TaskType {
    HOMEWORK,
    EXAM,
    PROJECT,
    READING;

    companion object {
        fun fromRaw(raw: String?): TaskType =
            entries.firstOrNull { it.name == raw } ?: HOMEWORK
    }
}

enum class TaskPriority {
    HIGH,
    MEDIUM,
    LOW;

    companion object {
        fun fromRaw(raw: String?): TaskPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class TaskStatus {
    IN_PROGRESS,
    COMPLETED;

    companion object {
        fun fromRaw(raw: String?): TaskStatus =
            entries.firstOrNull { it.name == raw } ?: IN_PROGRESS
    }
}

data class UserProfile(
    val displayName: String = "يارا",
    val bio: String = "طالبة مجتهدة ♡",
    val photoUrl: String = "",
    val notificationsEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val languageCode: String = "ar",
)

data class StudyTask(
    val id: String = "",
    val title: String = "",
    val subject: String = "",
    val taskType: String = TaskType.HOMEWORK.name,
    val notes: String = "",
    val dueDateMillis: Long = 0L,
    val dueTimeText: String = "8:00 م",
    val reminderEnabled: Boolean = true,
    val priority: String = TaskPriority.MEDIUM.name,
    val status: String = TaskStatus.IN_PROGRESS.name,
    val createdAtMillis: Long = 0L,
) {
    val parsedType: TaskType get() = TaskType.fromRaw(taskType)
    val parsedPriority: TaskPriority get() = TaskPriority.fromRaw(priority)
    val parsedStatus: TaskStatus get() = TaskStatus.fromRaw(status)
    val completed: Boolean get() = parsedStatus == TaskStatus.COMPLETED
}

data class ScheduleEntry(
    val id: String = "",
    val subject: String = "",
    val dayOfWeek: Int = 0, // 0 = Sunday .. 6 = Saturday
    val startTimeMinutes: Int = 480, // 8:00 AM
    val endTimeMinutes: Int = 525,   // 8:45 AM
    val roomOrNote: String = "",
    val colorIndex: Int = 0,
)

object StudyDateUtils {
    fun currentDayOfWeekIndex(): Int {
        val cal = Calendar.getInstance()
        return (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
    }

    fun isSameDay(millisA: Long, millisB: Long): Boolean {
        val calA = Calendar.getInstance().apply { timeInMillis = millisA }
        val calB = Calendar.getInstance().apply { timeInMillis = millisB }
        return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
            calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
    }

    fun isTomorrow(millis: Long): Boolean {
        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        return isSameDay(millis, tomorrow.timeInMillis)
    }

    fun formatMinutes(minutes: Int, isArabic: Boolean): String {
        val clamped = minutes.coerceIn(0, 1439)
        val hour24 = clamped / 60
        val min = clamped % 60
        val isAm = hour24 < 12
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val suffix = if (isArabic) {
            if (isAm) "ص" else "م"
        } else {
            if (isAm) "AM" else "PM"
        }
        return "$hour12:${min.toString().padStart(2, '0')} $suffix"
    }

    fun formatTimeFromHourMinute(hour24: Int, minute: Int, isArabic: Boolean): String =
        formatMinutes(hour24 * 60 + minute, isArabic)

    fun dayName(dayIndex: Int, isArabic: Boolean): String {
        val arDays = listOf("الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
        val enDays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val list = if (isArabic) arDays else enDays
        return list.getOrElse(dayIndex.coerceIn(0, 6)) { list.first() }
    }

    fun formatDueLabel(dueDateMillis: Long, dueTimeText: String, isArabic: Boolean): String {
        if (dueDateMillis <= 0L) return dueTimeText
        val now = System.currentTimeMillis()
        val dateLabel = when {
            isSameDay(dueDateMillis, now) -> if (isArabic) "اليوم" else "Today"
            isTomorrow(dueDateMillis) -> if (isArabic) "غداً" else "Tomorrow"
            else -> {
                val cal = Calendar.getInstance().apply { timeInMillis = dueDateMillis }
                val dayIdx = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
                val dayNum = cal.get(Calendar.DAY_OF_MONTH)
                val monthNum = cal.get(Calendar.MONTH) + 1
                "${dayName(dayIdx, isArabic)} $dayNum/$monthNum"
            }
        }
        return "$dateLabel • $dueTimeText"
    }

    fun millisForOffsetDays(offsetDays: Int, hour24: Int, minute: Int): Long {
        return Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, offsetDays)
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun daysUntil(targetMillis: Long): Int {
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val target = Calendar.getInstance().apply {
            timeInMillis = targetMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return ((target - now) / (1000L * 60L * 60L * 24L)).toInt()
    }
}
