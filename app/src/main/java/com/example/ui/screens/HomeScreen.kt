package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ScheduleEntry
import com.example.data.StudyDateUtils
import com.example.data.StudyTask
import com.example.data.TaskType
import com.example.data.UserProfile
import com.example.ui.components.InlineSparkleRow
import com.example.ui.components.SoftPlannerCard
import com.example.ui.components.SparkleDotIcon
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalPlannerColors

@Composable
fun HomeScreen(
    profile: UserProfile?,
    fallbackName: String,
    fallbackPhotoUrl: String?,
    tasks: List<StudyTask>,
    schedule: List<ScheduleEntry>,
    onOpenTasks: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenSettings: () -> Unit,
    onNotificationClick: () -> Unit,
) {
    val colors = LocalPlannerColors.current
    val strings = LocalAppStrings.current

    val fullName = profile?.displayName?.takeIf { it.isNotBlank() } ?: fallbackName.ifBlank { "طالبة" }
    val firstName = fullName.trim().substringBefore(" ")
    val photoUrl = profile?.photoUrl?.takeIf { it.isNotBlank() } ?: fallbackPhotoUrl

    val pendingTasks = remember(tasks) { tasks.filter { !it.completed } }
    val todayMillis = System.currentTimeMillis()
    val todayPendingCount = remember(pendingTasks) {
        pendingTasks.count { StudyDateUtils.isSameDay(it.dueDateMillis, todayMillis) }
            .takeIf { it > 0 } ?: pendingTasks.size
    }
    val todayDayIdx = remember { StudyDateUtils.currentDayOfWeekIndex() }
    val todayClasses = remember(schedule, todayDayIdx) {
        schedule.filter { it.dayOfWeek == todayDayIdx }.sortedBy { it.startTimeMinutes }
    }
    val nextExam = remember(pendingTasks) {
        pendingTasks
            .filter { it.parsedType == TaskType.EXAM && it.dueDateMillis >= todayMillis - 3_600_000L }
            .minByOrNull { it.dueDateMillis }
    }
    var quoteIndex by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Top Header Bar (Avatar on start/right in RTL, Notification bell on end/left in RTL)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSettings)
                        .testTag("home_avatar_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    UserAvatar(photoUrl = photoUrl, displayName = fullName, size = 44.dp)
                }

                IconButton(
                    onClick = onNotificationClick,
                    modifier = Modifier.testTag("home_notifications_button"),
                ) {
                    Box {
                        Icon(
                            imageVector = if (pendingTasks.any { it.reminderEnabled }) {
                                Icons.Rounded.NotificationsActive
                            } else {
                                Icons.Outlined.Notifications
                            },
                            contentDescription = strings.notifications,
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(25.dp),
                        )
                        if (pendingTasks.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(colors.accent)
                            )
                        }
                    }
                }
            }
        }

        // Greeting
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "${strings.greetingPrefix} $firstName ♡",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.inkPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.greetingSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.inkMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Highlighted "مهام اليوم" Lavender Banner Card matching sketch
        item {
            val shape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = if (colors.isDark) 4.dp else 10.dp,
                        shape = shape,
                        ambientColor = colors.accent.copy(alpha = 0.2f),
                        spotColor = colors.accent.copy(alpha = 0.16f),
                    )
                    .clip(shape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(colors.bannerStart, colors.bannerEnd)
                        )
                    )
                    .clickable(onClick = onOpenTasks)
                    .testTag("home_today_tasks_card")
                    .padding(horizontal = 22.dp, vertical = 20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SparkleDotIcon(size = 16.dp, color = colors.accent.copy(alpha = 0.65f))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.todayTasksTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.inkPrimary,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (pendingTasks.isEmpty()) {
                                    strings.noTasksToday
                                } else {
                                    "$todayPendingCount ${strings.tasksCountSuffix}"
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.inkMuted,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Assignment,
                            contentDescription = strings.todayTasksTitle,
                            tint = colors.accent,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
            }
        }

        // Upcoming Exam Countdown Chip (only when an exam is scheduled)
        if (nextExam != null) {
            item {
                val daysLeft = StudyDateUtils.daysUntil(nextExam.dueDateMillis).coerceAtLeast(0)
                val badgeText = when {
                    daysLeft == 0 -> strings.dueToday
                    daysLeft == 1 -> strings.dueTomorrow
                    strings.isArabic -> "بعد $daysLeft أيام"
                    else -> "In $daysLeft days"
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenTasks)
                        .testTag("home_upcoming_exam_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.examSoft,
                    border = BorderStroke(1.dp, colors.exam.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = strings.upcomingExamLabel,
                                tint = colors.exam,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = strings.upcomingExamLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.exam,
                                )
                                Text(
                                    text = nextExam.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.exam.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.exam,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        // Section Header: جدول اليوم
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenSchedule)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(21.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.todayScheduleTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary,
                    )
                }
                Text(
                    text = StudyDateUtils.dayName(todayDayIdx, strings.isArabic),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent,
                )
            }
        }

        // Today's Schedule Card matching sketch layout
        item {
            SoftPlannerCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                ) {
                    if (todayClasses.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenSchedule)
                                .padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = strings.emptyTodaySchedule,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkMuted,
                            )
                            Text(
                                text = strings.addNow,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.accent,
                            )
                        }
                    } else {
                        todayClasses.take(4).forEachIndexed { index, entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenSchedule)
                                    .padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = entry.subject,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = StudyDateUtils.formatMinutes(entry.startTimeMinutes, strings.isArabic),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.inkMuted,
                                )
                            }
                            if (index < todayClasses.take(4).lastIndex) {
                                HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.7f))
                            }
                        }
                    }

                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.7f))

                    // Homework quick row matching sketch ("الواجبات" + purple check circle)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenTasks)
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.homeworkRowLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (pendingTasks.isNotEmpty()) {
                                Text(
                                    text = "${pendingTasks.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.accent,
                                    modifier = Modifier.padding(end = 8.dp),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = strings.homeworkRowLabel,
                                    tint = colors.accent,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Encouraging Quote Banner Pill ("أنتِ قادرة على تحقيق المزيد ♡")
        item {
            val quote = strings.quotes[quoteIndex % strings.quotes.size]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(colors.bannerStart.copy(alpha = 0.78f), colors.bannerEnd.copy(alpha = 0.85f))
                        )
                    )
                    .clickable { quoteIndex = (quoteIndex + 1) % strings.quotes.size }
                    .testTag("home_quote_banner")
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(targetState = quote, label = "quote_anim") { current ->
                    InlineSparkleRow(text = current)
                }
            }
        }
    }
}
