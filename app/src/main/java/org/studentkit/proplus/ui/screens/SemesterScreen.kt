package org.studentkit.proplus.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.studentkit.proplus.data.model.SemesterDashboardState
import org.studentkit.proplus.ui.components.KitButton
import org.studentkit.proplus.ui.components.KitButtonVariant
import org.studentkit.proplus.ui.components.KitCard
import org.studentkit.proplus.ui.components.KitEmptyState
import org.studentkit.proplus.ui.components.KitHighlighterTag
import org.studentkit.proplus.ui.components.KitRuledHeading
import org.studentkit.proplus.ui.components.KitSkeletonGrid
import org.studentkit.proplus.ui.components.diaryPaperGrid
import org.studentkit.proplus.ui.theme.LocalStudentKitColors
import org.studentkit.proplus.ui.theme.ResponsiveMetrics
import org.studentkit.proplus.ui.theme.StudentKitTokens
import org.studentkit.proplus.ui.theme.categorySpineColor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

@Composable
fun SemesterScreen(
    initialized: Boolean,
    state: SemesterDashboardState,
    onOpenToolById: (String) -> Unit,
    onBackupJson: () -> Unit,
    onRestoreJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalStudentKitColors.current

    // Attendance calculation (mirrors apps/studentkit-pro/src/tools/study.tsx)
    val totalAttended = state.subjects.sumOf { it.attended }
    val totalClasses = state.subjects.sumOf { it.total }
    val attendancePct = if (totalClasses > 0) (totalAttended * 100.0) / totalClasses else 0.0
    val target = state.attendanceTarget.coerceIn(1, 99)
    val canSkip = if (totalClasses > 0 && attendancePct >= target) {
        max(0, floor((totalAttended * 100.0) / target - totalClasses).toInt())
    } else 0
    val needMore = if (totalClasses > 0 && attendancePct < target) {
        ceil((target * totalClasses - 100.0 * totalAttended) / (100.0 - target)).toInt().coerceAtLeast(0)
    } else 0

    // CGPA calculation
    val totalCredits = state.semesters.sumOf { it.credits }
    val cgpa = if (totalCredits > 0.0) {
        state.semesters.sumOf { it.sgpa * it.credits } / totalCredits
    } else 0.0

    // Assignments due & open
    val openTasks = remember(state.assignments) {
        state.assignments.filter { !it.done }.sortedBy { it.due }
    }
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val sevenDayCounts = remember(state.pomodoroSessions) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val counts = IntArray(7)
        for (i in 6 downTo 0) {
            val dKey = fmt.format(cal.time)
            counts[i] = state.pomodoroSessions.count { it.startsWith(dKey) }
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        counts
    }
    val streakDays = remember(state.pomodoroSessions) { computeFocusStreak(state.pomodoroSessions) }
    val weekPomos = sevenDayCounts.sum()

    // Today's day index matching study.tsx: Mon=0 .. Sun=6
    val todayDayIdx = remember {
        val cal = Calendar.getInstance()
        (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    }
    val dayNames = remember { listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun") }
    val todaySlots = remember(state.timetable, todayDayIdx) {
        state.timetable.filter { it.day == todayDayIdx }.sortedBy { it.start }
    }

    val headerDate = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .diaryPaperGrid(colors, showMarginRule = false),
        contentAlignment = Alignment.TopCenter
    ) {
        val metrics = ResponsiveMetrics.fromWidth(maxWidth)
        LazyColumn(
            modifier = Modifier
                .widthIn(max = metrics.contentMaxWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = metrics.horizontalPadding,
                vertical = StudentKitTokens.Space.md
            ),
            verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.md)
        ) {
            item(key = "sem_header") {
                KitCard(contentPadding = 0.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .diaryPaperGrid(colors, showMarginRule = true)
                            .padding(
                                start = StudentKitTokens.Space.xl,
                                end = StudentKitTokens.Space.md,
                                top = StudentKitTokens.Space.md,
                                bottom = StudentKitTokens.Space.md
                            ),
                        verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
                    ) {
                        KitHighlighterTag(
                            text = headerDate,
                            icon = Icons.Rounded.CalendarToday
                        )
                        Text(
                            text = "My Semester Diary",
                            color = colors.textPrimary,
                            fontSize = StudentKitTokens.Type.display,
                            fontWeight = StudentKitTokens.Type.displayWeight
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
                        ) {
                            KitButton(
                                text = "Back up JSON",
                                leadingIcon = Icons.Rounded.Download,
                                onClick = onBackupJson,
                                modifier = Modifier.weight(1f)
                            )
                            KitButton(
                                text = "Restore",
                                leadingIcon = Icons.Rounded.CloudUpload,
                                onClick = onRestoreJson,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (!initialized) {
                item(key = "sem_skeleton") {
                    KitSkeletonGrid(columns = metrics.statColumns, itemCount = 4)
                }
            } else {
                // 4 Stat Cards
                item(key = "stat_cards") {
                    val cards = listOf(
                        StatSpec(
                            label = "Attendance",
                            value = if (state.subjects.isNotEmpty()) "${attendancePct.toInt()}%" else "--",
                            sub = when {
                                state.subjects.isEmpty() -> "Add your subjects"
                                needMore > 0 -> "Attend $needMore more to hit $target%"
                                else -> "Can skip $canSkip lectures"
                            },
                            toolId = "attendance"
                        ),
                        StatSpec(
                            label = "CGPA",
                            value = if (state.semesters.isNotEmpty()) String.format(Locale.US, "%.2f", cgpa) else "--",
                            sub = if (state.semesters.isNotEmpty()) "After ${state.semesters.size} semester(s)" else "Add your semesters",
                            toolId = "cgpa"
                        ),
                        StatSpec(
                            label = "Open Tasks",
                            value = openTasks.size.toString(),
                            sub = openTasks.firstOrNull()?.let { "Next: ${it.title}" } ?: "All caught up",
                            toolId = "assignments"
                        ),
                        StatSpec(
                            label = "Focus Streak",
                            value = "$streakDays d",
                            sub = "$weekPomos pomodoros this week",
                            toolId = "pomodoro"
                        )
                    )

                    val chunked = cards.chunked(metrics.statColumns)
                    Column(verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)) {
                        chunked.forEach { rowCards ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
                            ) {
                                rowCards.forEach { s ->
                                    KitCard(
                                        onClick = { onOpenToolById(s.toolId) },
                                        contentPadding = StudentKitTokens.Space.md,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = s.label,
                                                color = colors.textSecondary,
                                                fontSize = StudentKitTokens.Type.caption,
                                                fontWeight = StudentKitTokens.Type.labelWeight
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowOutward,
                                                contentDescription = null,
                                                tint = colors.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(StudentKitTokens.Space.xs))
                                        Text(
                                            text = s.value,
                                            color = colors.textPrimary,
                                            fontSize = StudentKitTokens.Type.display,
                                            fontWeight = StudentKitTokens.Type.displayWeight
                                        )
                                        Spacer(modifier = Modifier.height(StudentKitTokens.Space.xxs))
                                        Text(
                                            text = s.sub,
                                            color = colors.textSecondary,
                                            fontSize = StudentKitTokens.Type.caption,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                repeat(metrics.statColumns - rowCards.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Batched Canvas.drawPoints 7-day focus activity sparkline
                item(key = "focus_chart") {
                    KitCard(
                        onClick = { onOpenToolById("pomodoro") },
                        contentPadding = StudentKitTokens.Space.md
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "7-Day Focus Sessions",
                                color = colors.textPrimary,
                                fontSize = StudentKitTokens.Type.title,
                                fontWeight = StudentKitTokens.Type.titleWeight
                            )
                            Text(
                                text = "$weekPomos total",
                                color = colors.primary,
                                fontSize = StudentKitTokens.Type.caption,
                                fontWeight = StudentKitTokens.Type.labelWeight
                            )
                        }
                        Spacer(modifier = Modifier.height(StudentKitTokens.Space.md))

                        val lineColor = colors.primary
                        val trackColor = colors.elevated
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                        ) {
                            val maxVal = (sevenDayCounts.maxOrNull() ?: 1).coerceAtLeast(1).toFloat()
                            val stepX = if (sevenDayCounts.size > 1) size.width / (sevenDayCounts.size - 1) else size.width
                            val baseY = size.height - 8.dp.toPx()
                            val topY = 8.dp.toPx()
                            val span = (baseY - topY).coerceAtLeast(1f)

                            // Batched vertical bar lines via drawPoints(PointMode.Lines)
                            val barSegments = ArrayList<Offset>(sevenDayCounts.size * 4)
                            val pointDots = ArrayList<Offset>(sevenDayCounts.size)
                            for (i in sevenDayCounts.indices) {
                                val x = if (sevenDayCounts.size == 1) size.width / 2f else i * stepX
                                val xClamped = x.coerceIn(10.dp.toPx(), size.width - 10.dp.toPx())
                                barSegments.add(Offset(xClamped, baseY))
                                barSegments.add(Offset(xClamped, topY))

                                val ratio = sevenDayCounts[i] / maxVal
                                val yVal = baseY - (span * ratio)
                                pointDots.add(Offset(xClamped, yVal))
                            }
                            drawPoints(
                                points = barSegments,
                                pointMode = PointMode.Lines,
                                color = trackColor,
                                strokeWidth = 8.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            val activeLines = ArrayList<Offset>(sevenDayCounts.size * 2)
                            for (i in sevenDayCounts.indices) {
                                val xClamped = pointDots[i].x
                                val yVal = pointDots[i].y
                                if (sevenDayCounts[i] > 0) {
                                    activeLines.add(Offset(xClamped, baseY))
                                    activeLines.add(Offset(xClamped, yVal))
                                }
                            }
                            if (activeLines.isNotEmpty()) {
                                drawPoints(
                                    points = activeLines,
                                    pointMode = PointMode.Lines,
                                    color = lineColor,
                                    strokeWidth = 8.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                            drawPoints(
                                points = pointDots,
                                pointMode = PointMode.Points,
                                color = lineColor,
                                strokeWidth = 10.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                // Upcoming Deadlines
                item(key = "deadlines_panel") {
                    KitRuledHeading(
                        title = "Upcoming deadlines",
                        accent = categorySpineColor("Study", colors.isDark)
                    )
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xs))
                    if (openTasks.isEmpty()) {
                        KitEmptyState(
                            icon = Icons.Rounded.Checklist,
                            message = "No pending assignments.",
                            ctaLabel = "Track assignments",
                            onCtaClick = { onOpenToolById("assignments") }
                        )
                    } else {
                        KitCard(onClick = { onOpenToolById("assignments") }) {
                            openTasks.take(5).forEachIndexed { idx, task ->
                                val overdue = task.due.isNotEmpty() && task.due < todayKey
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = task.title,
                                        color = colors.textPrimary,
                                        fontSize = StudentKitTokens.Type.body,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(StudentKitTokens.Space.xs))
                                    Text(
                                        text = task.due,
                                        color = if (overdue) colors.error else colors.textSecondary,
                                        fontSize = StudentKitTokens.Type.caption,
                                        fontWeight = StudentKitTokens.Type.labelWeight
                                    )
                                }
                                if (idx < minOf(openTasks.size, 5) - 1) {
                                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xs))
                                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.paperGrid))
                                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xs))
                                }
                            }
                        }
                    }
                }

                // Today's Timetable
                item(key = "timetable_panel") {
                    KitRuledHeading(
                        title = "Today's timetable (${dayNames[todayDayIdx]})",
                        accent = categorySpineColor("Study", colors.isDark)
                    )
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xs))
                    if (todaySlots.isEmpty()) {
                        KitEmptyState(
                            icon = Icons.Rounded.CalendarToday,
                            message = "No classes scheduled today.",
                            ctaLabel = "Edit timetable",
                            onCtaClick = { onOpenToolById("timetable") }
                        )
                    } else {
                        KitCard(onClick = { onOpenToolById("timetable") }) {
                            todaySlots.forEachIndexed { idx, slot ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = slot.start,
                                            color = colors.primary,
                                            fontSize = StudentKitTokens.Type.caption,
                                            fontWeight = StudentKitTokens.Type.labelWeight
                                        )
                                        Spacer(modifier = Modifier.width(StudentKitTokens.Space.xs))
                                        Text(
                                            text = slot.subject,
                                            color = colors.textPrimary,
                                            fontSize = StudentKitTokens.Type.body,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (slot.room.isNotBlank()) {
                                        Text(
                                            text = slot.room,
                                            color = colors.textSecondary,
                                            fontSize = StudentKitTokens.Type.caption
                                        )
                                    }
                                }
                                if (idx < todaySlots.size - 1) {
                                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xs))
                                }
                            }
                        }
                    }
                }

                // Attendance by Subject
                item(key = "attendance_panel") {
                    Text(
                        text = "Attendance by subject",
                        color = colors.textPrimary,
                        fontSize = StudentKitTokens.Type.title,
                        fontWeight = StudentKitTokens.Type.titleWeight
                    )
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xs))
                    if (state.subjects.isEmpty()) {
                        KitEmptyState(
                            icon = Icons.Rounded.EventAvailable,
                            message = "No subjects tracked yet.",
                            ctaLabel = "Add subjects",
                            onCtaClick = { onOpenToolById("attendance") }
                        )
                    } else {
                        KitCard(onClick = { onOpenToolById("attendance") }) {
                            state.subjects.forEachIndexed { idx, sub ->
                                val pct = if (sub.total > 0) (sub.attended.toFloat() / sub.total.toFloat()) else 0f
                                val pctInt = (pct * 100f).toInt()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = sub.name,
                                        color = colors.textPrimary,
                                        fontSize = StudentKitTokens.Type.body,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "$pctInt% (${sub.attended}/${sub.total})",
                                        color = if (pctInt < target) colors.error else colors.primary,
                                        fontSize = StudentKitTokens.Type.caption,
                                        fontWeight = StudentKitTokens.Type.labelWeight
                                    )
                                }
                                Spacer(modifier = Modifier.height(StudentKitTokens.Space.xxs))
                                LinearProgressIndicator(
                                    progress = { pct.coerceIn(0f, 1f) },
                                    color = if (pctInt < target) colors.error else colors.primary,
                                    trackColor = colors.elevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(StudentKitTokens.Radius.chip))
                                )
                                if (idx < state.subjects.size - 1) {
                                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.sm))
                                }
                            }
                        }
                    }
                }
            }

            item(key = "sem_footer") {
                Spacer(modifier = Modifier.height(StudentKitTokens.Space.md))
            }
        }
    }
}

private data class StatSpec(
    val label: String,
    val value: String,
    val sub: String,
    val toolId: String
)

private fun computeFocusStreak(sessions: List<String>): Int {
    if (sessions.isEmpty()) return 0
    val days = sessions.mapNotNull { if (it.length >= 10) it.substring(0, 10) else null }.toHashSet()
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    if (!days.contains(fmt.format(cal.time))) {
        cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    var count = 0
    while (days.contains(fmt.format(cal.time))) {
        count++
        cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    return count
}
