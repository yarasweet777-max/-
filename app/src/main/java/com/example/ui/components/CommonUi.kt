package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalPlannerColors

enum class AppTab(val testTag: String) {
    HOME("nav_home"),
    TASKS("nav_tasks"),
    SCHEDULE("nav_schedule"),
    SETTINGS("nav_settings"),
}

/**
 * Pastel lavender dreamy background with subtle organic waves, delicate ribbon bow,
 * and four-point sparkles faithfully matching PDF page 4.
 */
@Composable
fun LavenderDreamBackground(
    showTopBow: Boolean = false,
    showBottomBow: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalPlannerColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.bgTop, colors.bgMid, colors.bgBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft organic lavender washes
            drawCircle(
                color = colors.accentSoft.copy(alpha = if (colors.isDark) 0.35f else 0.72f),
                radius = w * 0.52f,
                center = Offset(w * 0.12f, h * 0.06f),
            )
            drawCircle(
                color = colors.bannerStart.copy(alpha = if (colors.isDark) 0.25f else 0.45f),
                radius = w * 0.48f,
                center = Offset(w * 0.94f, h * 0.32f),
            )
            drawCircle(
                color = colors.accentSoft.copy(alpha = if (colors.isDark) 0.22f else 0.55f),
                radius = w * 0.55f,
                center = Offset(w * 0.15f, h * 0.85f),
            )

            // Subtle ribbon wave top-right corner
            val wavePath = Path().apply {
                moveTo(w * 0.45f, 0f)
                cubicTo(w * 0.65f, h * 0.06f, w * 0.82f, h * 0.02f, w, h * 0.11f)
                lineTo(w, 0f)
                close()
            }
            drawPath(
                path = wavePath,
                color = colors.bannerStart.copy(alpha = if (colors.isDark) 0.20f else 0.36f),
            )

            // Four-point sparkles scattered gently like the sketch
            val sparkles = listOf(
                Triple(w * 0.14f, h * 0.21f, 11.dp.toPx()),
                Triple(w * 0.86f, h * 0.17f, 13.dp.toPx()),
                Triple(w * 0.82f, h * 0.42f, 9.dp.toPx()),
                Triple(w * 0.11f, h * 0.60f, 10.dp.toPx()),
                Triple(w * 0.90f, h * 0.72f, 12.dp.toPx()),
                Triple(w * 0.22f, h * 0.86f, 8.dp.toPx()),
            )
            sparkles.forEach { (sx, sy, r) ->
                drawSparkle(Offset(sx, sy), r, colors.sparkle.copy(alpha = 0.75f))
            }

            // Tiny soft dots
            drawCircle(colors.sparkle.copy(alpha = 0.55f), 4.dp.toPx(), Offset(w * 0.74f, h * 0.13f))
            drawCircle(colors.sparkle.copy(alpha = 0.45f), 3.dp.toPx(), Offset(w * 0.24f, h * 0.29f))
            drawCircle(colors.sparkle.copy(alpha = 0.45f), 3.5.dp.toPx(), Offset(w * 0.78f, h * 0.62f))

            if (showTopBow) {
                drawRibbonBow(
                    center = Offset(w * 0.26f, h * 0.085f),
                    width = 96.dp.toPx(),
                    color = colors.ribbon.copy(alpha = if (colors.isDark) 0.55f else 0.78f),
                )
            }
            if (showBottomBow) {
                drawRibbonBow(
                    center = Offset(w * 0.50f, h * 0.825f),
                    width = 88.dp.toPx(),
                    color = colors.ribbon.copy(alpha = if (colors.isDark) 0.55f else 0.78f),
                )
            }
        }
        content()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.5f, center.y - inner * 0.5f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.5f, center.y + inner * 0.5f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.5f, center.y + inner * 0.5f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.5f, center.y - inner * 0.5f, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}

fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRibbonBow(
    center: Offset,
    width: Float,
    color: Color,
) {
    val h = width * 0.44f
    val stroke = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Left loop
    val leftLoop = Path().apply {
        moveTo(center.x - width * 0.04f, center.y)
        cubicTo(
            center.x - width * 0.24f, center.y - h * 0.95f,
            center.x - width * 0.56f, center.y - h * 0.40f,
            center.x - width * 0.46f, center.y + h * 0.16f,
        )
        cubicTo(
            center.x - width * 0.40f, center.y + h * 0.55f,
            center.x - width * 0.16f, center.y + h * 0.25f,
            center.x - width * 0.04f, center.y,
        )
    }
    // Right loop
    val rightLoop = Path().apply {
        moveTo(center.x + width * 0.04f, center.y)
        cubicTo(
            center.x + width * 0.24f, center.y - h * 0.95f,
            center.x + width * 0.56f, center.y - h * 0.40f,
            center.x + width * 0.46f, center.y + h * 0.16f,
        )
        cubicTo(
            center.x + width * 0.40f, center.y + h * 0.55f,
            center.x + width * 0.16f, center.y + h * 0.25f,
            center.x + width * 0.04f, center.y,
        )
    }
    // Tails
    val leftTail = Path().apply {
        moveTo(center.x - width * 0.03f, center.y + h * 0.12f)
        quadraticTo(center.x - width * 0.22f, center.y + h * 0.65f, center.x - width * 0.30f, center.y + h * 1.15f)
    }
    val rightTail = Path().apply {
        moveTo(center.x + width * 0.03f, center.y + h * 0.12f)
        quadraticTo(center.x + width * 0.22f, center.y + h * 0.65f, center.x + width * 0.30f, center.y + h * 1.15f)
    }
    drawPath(leftLoop, color = color.copy(alpha = 0.22f))
    drawPath(rightLoop, color = color.copy(alpha = 0.22f))
    drawPath(leftLoop, color = color, style = stroke)
    drawPath(rightLoop, color = color, style = stroke)
    drawPath(leftTail, color = color, style = stroke)
    drawPath(rightTail, color = color, style = stroke)
    drawCircle(color = color, radius = width * 0.065f, center = center)
}

/**
 * Cute purple calendar-check emblem matching the login screen logo in PDF page 4.
 */
@Composable
fun StudyCalendarEmblem(modifier: Modifier = Modifier, size: Dp = 88.dp) {
    val colors = LocalPlannerColors.current
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val bodyTop = h * 0.20f
        val bodyHeight = h * 0.72f
        val bodyWidth = w * 0.80f
        val left = (w - bodyWidth) / 2f

        // Soft ambient shadow halo
        drawRoundRect(
            color = colors.accent.copy(alpha = 0.18f),
            topLeft = Offset(left - 2.dp.toPx(), bodyTop + 5.dp.toPx()),
            size = Size(bodyWidth + 4.dp.toPx(), bodyHeight + 2.dp.toPx()),
            cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
        )
        // Main purple calendar body
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(colors.accent.copy(alpha = 0.90f), colors.accent)
            ),
            topLeft = Offset(left, bodyTop),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(w * 0.21f, w * 0.21f),
        )
        // Calendar top rings
        val ringW = w * 0.105f
        val ringH = h * 0.21f
        val ringY = h * 0.08f
        listOf(w * 0.28f, w * 0.615f).forEach { rx ->
            drawRoundRect(
                color = colors.card,
                topLeft = Offset(rx, ringY),
                size = Size(ringW, ringH),
                cornerRadius = CornerRadius(ringW / 2f, ringW / 2f),
            )
            drawRoundRect(
                color = colors.accent.copy(alpha = 0.78f),
                topLeft = Offset(rx + ringW * 0.22f, ringY + ringH * 0.18f),
                size = Size(ringW * 0.56f, ringH * 0.64f),
                cornerRadius = CornerRadius(ringW / 3f, ringW / 3f),
            )
        }
        // White crisp checkmark
        val check = Path().apply {
            moveTo(w * 0.34f, bodyTop + bodyHeight * 0.56f)
            lineTo(w * 0.46f, bodyTop + bodyHeight * 0.70f)
            lineTo(w * 0.68f, bodyTop + bodyHeight * 0.41f)
        }
        drawPath(
            path = check,
            color = Color.White,
            style = Stroke(
                width = w * 0.085f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

@Composable
fun InlineSparkleRow(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPlannerColors.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        SparkleDotIcon(size = 14.dp, color = colors.accent.copy(alpha = 0.75f))
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = colors.inkPrimary,
        )
        Spacer(Modifier.width(8.dp))
        SparkleDotIcon(size = 14.dp, color = colors.accent.copy(alpha = 0.75f))
    }
}

@Composable
fun SparkleDotIcon(size: Dp, color: Color) {
    Canvas(modifier = Modifier.size(size)) {
        drawSparkle(Offset(this.size.width / 2f, this.size.height / 2f), this.size.minDimension / 2f, color)
    }
}

@Composable
fun SoftPlannerCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalPlannerColors.current
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .shadow(
                elevation = if (colors.isDark) 2.dp else 8.dp,
                shape = shape,
                ambientColor = colors.accent.copy(alpha = 0.14f),
                spotColor = colors.accent.copy(alpha = 0.12f),
            )
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = colors.card,
        border = BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.75f)),
    ) {
        Box(content = content)
    }
}

@Composable
fun UserAvatar(
    photoUrl: String?,
    displayName: String,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPlannerColors.current
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(colors.bannerStart, colors.accentSoft)
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Person,
            contentDescription = displayName,
            tint = colors.accent,
            modifier = Modifier.size(size * 0.56f),
        )
    }
}

@Composable
fun LavenderBottomNavBar(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPlannerColors.current
    val strings = LocalAppStrings.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                ambientColor = colors.accent.copy(alpha = 0.16f),
                spotColor = colors.accent.copy(alpha = 0.14f),
            ),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = colors.navBackground,
        border = BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavItem(
                label = strings.navHome,
                selected = currentTab == AppTab.HOME,
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = AppTab.HOME.testTag,
                onClick = { onTabSelected(AppTab.HOME) },
            )
            NavItem(
                label = strings.navTasks,
                selected = currentTab == AppTab.TASKS,
                selectedIcon = Icons.Rounded.CheckBox,
                unselectedIcon = Icons.Outlined.CheckBox,
                testTag = AppTab.TASKS.testTag,
                onClick = { onTabSelected(AppTab.TASKS) },
            )
            NavItem(
                label = strings.navSchedule,
                selected = currentTab == AppTab.SCHEDULE,
                selectedIcon = Icons.Rounded.CalendarMonth,
                unselectedIcon = Icons.Outlined.CalendarMonth,
                testTag = AppTab.SCHEDULE.testTag,
                onClick = { onTabSelected(AppTab.SCHEDULE) },
            )
            NavItem(
                label = strings.navSettings,
                selected = currentTab == AppTab.SETTINGS,
                selectedIcon = Icons.Rounded.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                testTag = AppTab.SETTINGS.testTag,
                onClick = { onTabSelected(AppTab.SETTINGS) },
            )
        }
    }
}

@Composable
private fun NavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
) {
    val colors = LocalPlannerColors.current
    Column(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) colors.accentSoft else Color.Transparent)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = if (selected) colors.accent else colors.inkSubtle,
                modifier = Modifier.size(23.dp),
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) colors.accent else colors.inkMuted,
            maxLines = 1,
        )
    }
}
