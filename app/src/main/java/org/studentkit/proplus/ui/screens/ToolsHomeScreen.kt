package org.studentkit.proplus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import org.studentkit.proplus.data.model.RecentToolUsage
import org.studentkit.proplus.data.model.StudentTool
import org.studentkit.proplus.data.model.StudentToolCatalog
import org.studentkit.proplus.data.model.ToolCategory
import org.studentkit.proplus.ui.components.KitCard
import org.studentkit.proplus.ui.components.KitChip
import org.studentkit.proplus.ui.components.KitEmptyState
import org.studentkit.proplus.ui.components.KitHighlighterTag
import org.studentkit.proplus.ui.components.KitRuledHeading
import org.studentkit.proplus.ui.components.KitSearchField
import org.studentkit.proplus.ui.components.KitSkeletonGrid
import org.studentkit.proplus.ui.components.diaryPaperGrid
import org.studentkit.proplus.ui.theme.LocalStudentKitColors
import org.studentkit.proplus.ui.theme.ResponsiveMetrics
import org.studentkit.proplus.ui.theme.StudentKitTokens
import org.studentkit.proplus.ui.theme.categorySpineColor
import java.util.concurrent.TimeUnit

@Composable
fun ToolsHomeScreen(
    initialized: Boolean,
    pinnedIds: List<String>,
    recentTools: List<RecentToolUsage>,
    onOpenTool: (StudentTool) -> Unit,
    onTogglePin: (String) -> Unit,
    onOpenSemester: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalStudentKitColors.current
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(ToolCategory.ALL) }

    val filtered = remember(query, selectedCategory) {
        StudentToolCatalog.search(query, selectedCategory)
    }

    val quickTools = remember(pinnedIds, recentTools) {
        val seen = HashSet<String>()
        val list = mutableListOf<Pair<StudentTool, String>>()
        pinnedIds.forEach { id ->
            val t = StudentToolCatalog.findById(id)
            if (t != null && seen.add(id)) {
                list.add(t to "Pinned")
            }
        }
        recentTools.forEach { r ->
            val t = StudentToolCatalog.findById(r.id)
            if (t != null && seen.add(r.id)) {
                list.add(t to formatRelativeTime(r.atMillis))
            }
        }
        list.take(8)
    }

    val isFiltering = query.isNotBlank() || selectedCategory != ToolCategory.ALL

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .diaryPaperGrid(colors, showMarginRule = false),
        contentAlignment = Alignment.TopCenter
    ) {
        val metrics = ResponsiveMetrics.fromWidth(maxWidth)
        val cols = metrics.gridColumns
        val categories = remember {
            ToolCategory.entries.filter { it != ToolCategory.ALL }
        }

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
            // Diary Graph-Paper Hero Card (zero glassmorphism)
            item(key = "hero") {
                KitCard(contentPadding = 0.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .diaryPaperGrid(colors, showMarginRule = true)
                            .padding(
                                start = StudentKitTokens.Space.xl,
                                end = StudentKitTokens.Space.lg,
                                top = StudentKitTokens.Space.lg,
                                bottom = StudentKitTokens.Space.lg
                            )
                    ) {
                        KitHighlighterTag(
                            text = "${StudentToolCatalog.TOOLS.size} free tools · stays on your device",
                            icon = Icons.Rounded.Bolt
                        )

                        Spacer(modifier = Modifier.height(StudentKitTokens.Space.sm))
                        Text(
                            text = buildAnnotatedString {
                                append("Finish practicals & projects in ")
                                withStyle(
                                    SpanStyle(
                                        background = colors.highlighter,
                                        color = colors.highlighterInk,
                                        fontWeight = StudentKitTokens.Type.displayWeight
                                    )
                                ) {
                                    append(" minutes. ")
                                }
                            },
                            color = colors.textPrimary,
                            fontSize = StudentKitTokens.Type.display,
                            fontWeight = StudentKitTokens.Type.displayWeight
                        )
                        Spacer(modifier = Modifier.height(StudentKitTokens.Space.xs))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xs)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Private by design · Instant on device",
                                color = colors.textSecondary,
                                fontSize = StudentKitTokens.Type.body
                            )
                        }

                        Spacer(modifier = Modifier.height(StudentKitTokens.Space.md))
                        KitSearchField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = "Try \"merge pdf\", \"attendance\", \"stamp\""
                        )
                    }
                }
            }

            // Category Filter Chips
            item(key = "categories") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xs)
                ) {
                    ToolCategory.entries.forEach { category ->
                        KitChip(
                            label = category.title,
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category }
                        )
                    }
                }
            }

            if (!initialized) {
                item(key = "skeleton") {
                    KitSkeletonGrid(columns = cols, itemCount = 6)
                }
            } else if (isFiltering) {
                item(key = "search_header") {
                    Text(
                        text = "${filtered.size} tool${if (filtered.size == 1) "" else "s"} found",
                        color = colors.textPrimary,
                        fontSize = StudentKitTokens.Type.title,
                        fontWeight = StudentKitTokens.Type.titleWeight
                    )
                }

                if (filtered.isEmpty()) {
                    item(key = "empty_search") {
                        KitEmptyState(
                            icon = Icons.Rounded.SearchOff,
                            message = if (query.isNotBlank()) "No tools match \"$query\"." else "No tools in this category.",
                            ctaLabel = "Show all tools",
                            onCtaClick = {
                                query = ""
                                selectedCategory = ToolCategory.ALL
                            }
                        )
                    }
                } else {
                    val chunked = filtered.chunked(cols)
                    items(chunked, key = { row -> row.joinToString("-") { it.id } }) { rowItems ->
                        ToolGridRow(
                            items = rowItems.map { it to null },
                            columns = cols,
                            pinnedIds = pinnedIds,
                            onOpenTool = onOpenTool,
                            onTogglePin = onTogglePin
                        )
                    }
                }
            } else {
                // Pinned & Recent
                if (quickTools.isNotEmpty()) {
                    item(key = "quick_header") {
                        KitRuledHeading(
                            title = "Pinned & recent",
                            badge = "${quickTools.size} shortcuts",
                            accent = colors.accentGold
                        )
                    }
                    val quickChunked = quickTools.chunked(cols)
                    items(quickChunked, key = { row -> "q_" + row.joinToString("-") { it.first.id } }) { rowItems ->
                        ToolGridRow(
                            items = rowItems.map { it.first to it.second },
                            columns = cols,
                            pinnedIds = pinnedIds,
                            onOpenTool = onOpenTool,
                            onTogglePin = onTogglePin
                        )
                    }
                }

                // My Semester Banner Card (Forest Ink matching original Zite dashboard CTA)
                item(key = "semester_cta") {
                    KitCard(
                        onClick = onOpenSemester,
                        containerColor = colors.primary,
                        contentPadding = StudentKitTokens.Space.lg
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "My Semester Diary",
                                    color = colors.onPrimary,
                                    fontSize = StudentKitTokens.Type.title,
                                    fontWeight = StudentKitTokens.Type.titleWeight
                                )
                                Spacer(modifier = Modifier.height(StudentKitTokens.Space.xxs))
                                Text(
                                    text = "Attendance, CGPA, deadlines, timetable & focus streak in one ledger.",
                                    color = colors.onPrimary,
                                    fontSize = StudentKitTokens.Type.body
                                )
                            }
                            Spacer(modifier = Modifier.width(StudentKitTokens.Space.sm))
                            Box(
                                modifier = Modifier
                                    .size(StudentKitTokens.TapTarget.min)
                                    .clip(RoundedCornerShape(StudentKitTokens.Radius.button))
                                    .background(colors.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Open My Semester",
                                    tint = colors.onSecondaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Full Tool Directory by Category
                categories.forEach { category ->
                    val list = StudentToolCatalog.TOOLS.filter { it.category == category }
                    item(key = "cat_hdr_${category.name}") {
                        KitRuledHeading(
                            title = category.title,
                            badge = "${list.size} tools",
                            accent = categorySpineColor(category.title, colors.isDark),
                            modifier = Modifier.padding(top = StudentKitTokens.Space.xs)
                        )
                    }
                    val chunked = list.chunked(cols)
                    items(chunked, key = { row -> "${category.name}_${row.joinToString("-") { it.id }}" }) { rowItems ->
                        ToolGridRow(
                            items = rowItems.map { it to null },
                            columns = cols,
                            pinnedIds = pinnedIds,
                            onOpenTool = onOpenTool,
                            onTogglePin = onTogglePin
                        )
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(StudentKitTokens.Space.md))
            }
        }
    }
}

@Composable
private fun ToolGridRow(
    items: List<Pair<StudentTool, String?>>,
    columns: Int,
    pinnedIds: List<String>,
    onOpenTool: (StudentTool) -> Unit,
    onTogglePin: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
    ) {
        items.forEach { (tool, subtitleNote) ->
            ToolTileCard(
                tool = tool,
                note = subtitleNote,
                isPinned = pinnedIds.contains(tool.id),
                onOpen = { onOpenTool(tool) },
                onTogglePin = { onTogglePin(tool.id) },
                modifier = Modifier.weight(1f)
            )
        }
        val missing = columns - items.size
        repeat(missing) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ToolTileCard(
    tool: StudentTool,
    note: String?,
    isPinned: Boolean,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalStudentKitColors.current
    KitCard(
        onClick = onOpen,
        tabAccent = categorySpineColor(tool.category.title, colors.isDark),
        contentPadding = StudentKitTokens.Space.md,
        modifier = modifier.defaultMinSize(minHeight = 132.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(StudentKitTokens.Radius.button))
                    .background(colors.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tool.icon,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(StudentKitTokens.TapTarget.min)
                    .clip(RoundedCornerShape(StudentKitTokens.Radius.button))
                    .background(if (isPinned) colors.elevated else colors.surface)
                    .border(
                        width = 1.dp,
                        color = if (isPinned) colors.accentGold else colors.divider,
                        shape = RoundedCornerShape(StudentKitTokens.Radius.button)
                    )
                    .clickable(role = Role.Button, onClick = onTogglePin),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPinned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = if (isPinned) "Unpin tool" else "Pin tool",
                    tint = if (isPinned) colors.accentGold else colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(StudentKitTokens.Space.sm))
        Text(
            text = tool.name,
            color = colors.textPrimary,
            fontSize = StudentKitTokens.Type.body,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(StudentKitTokens.Space.xxs))
        Text(
            text = note ?: tool.desc,
            color = colors.textSecondary,
            fontSize = StudentKitTokens.Type.caption,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatRelativeTime(atMillis: Long): String {
    if (atMillis <= 0L) return "Recent"
    val diff = (System.currentTimeMillis() - atMillis).coerceAtLeast(0L)
    val mins = TimeUnit.MILLISECONDS.toMinutes(diff)
    val hours = TimeUnit.MILLISECONDS.toHours(diff)
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    return when {
        mins < 1 -> "Used just now"
        mins < 60 -> "Used ${mins}m ago"
        hours < 24 -> "Used ${hours}h ago"
        else -> "Used ${days}d ago"
    }
}
