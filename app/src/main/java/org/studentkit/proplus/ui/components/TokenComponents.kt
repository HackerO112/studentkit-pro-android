package org.studentkit.proplus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.studentkit.proplus.ui.theme.LocalStudentKitColors
import org.studentkit.proplus.ui.theme.StudentKitColors
import org.studentkit.proplus.ui.theme.StudentKitTokens

enum class KitButtonVariant {
    PRIMARY,
    SECONDARY,
    DESTRUCTIVE
}

/**
 * Tactile action button enforcing 12dp radius, >=44x44dp tap target,
 * and Default / Pressed / Disabled / Loading (skeleton bar, no circular spinner).
 */
@Composable
fun KitButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: KitButtonVariant = KitButtonVariant.SECONDARY,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val colors = LocalStudentKitColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(StudentKitTokens.Radius.button)

    val bg = when {
        !enabled -> colors.disabledSurface
        variant == KitButtonVariant.PRIMARY -> if (isPressed) colors.onSecondaryContainer else colors.primary
        variant == KitButtonVariant.DESTRUCTIVE -> if (isPressed) colors.error else colors.errorContainer
        else -> if (isPressed) colors.elevated else colors.surface
    }
    val fg = when {
        !enabled -> colors.disabledContent
        variant == KitButtonVariant.PRIMARY -> colors.onPrimary
        variant == KitButtonVariant.DESTRUCTIVE -> if (isPressed) colors.onPrimary else colors.error
        else -> colors.textPrimary
    }
    val borderColor = when {
        !enabled -> colors.divider
        variant == KitButtonVariant.PRIMARY -> colors.primary
        variant == KitButtonVariant.DESTRUCTIVE -> colors.error
        else -> if (isPressed) colors.primary else colors.divider
    }

    Box(
        modifier = modifier
            .defaultMinSize(
                minWidth = StudentKitTokens.TapTarget.minWidth,
                minHeight = StudentKitTokens.TapTarget.minHeight
            )
            .graphicsLayer {
                val scale = if (isPressed && enabled && !loading) 0.97f else 1f
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .clickable(
                enabled = enabled && !loading,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = StudentKitTokens.Space.md, vertical = StudentKitTokens.Space.sm),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(StudentKitTokens.Radius.chip))
                    .background(colors.skeletonHighlight)
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(StudentKitTokens.Space.xs))
                }
                Text(
                    text = text,
                    color = fg,
                    fontSize = StudentKitTokens.Type.body,
                    fontWeight = StudentKitTokens.Type.labelWeight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Icon action button guaranteeing >= 44x44dp tap target and tactile border feedback.
 */
@Composable
fun KitIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    enabled: Boolean = true
) {
    val colors = LocalStudentKitColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(StudentKitTokens.Radius.button)

    val bg = when {
        !enabled -> colors.disabledSurface
        active -> colors.secondaryContainer
        isPressed -> colors.elevated
        else -> colors.surface
    }
    val tint = when {
        !enabled -> colors.disabledContent
        active -> colors.primary
        else -> colors.textPrimary
    }
    val border = when {
        !enabled -> colors.divider
        active || isPressed -> colors.primary
        else -> colors.divider
    }

    Box(
        modifier = modifier
            .defaultMinSize(
                minWidth = StudentKitTokens.TapTarget.minWidth,
                minHeight = StudentKitTokens.TapTarget.minHeight
            )
            .graphicsLayer {
                val scale = if (isPressed && enabled) 0.96f else 1f
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Batched Canvas notebook / graph-paper backdrop (0% blur, 0% transparent overdraw).
 * Renders crisp 24dp grid hairlines and optional student diary double margin rule.
 */
fun Modifier.diaryPaperGrid(
    colors: StudentKitColors,
    showMarginRule: Boolean = false
): Modifier = this.drawBehind {
    val step = 24.dp.toPx()
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@drawBehind
    val vCount = (w / step).toInt() + 1
    val hCount = (h / step).toInt() + 1
    val pts = ArrayList<Offset>((vCount + hCount) * 2)
    var x = step
    while (x < w) {
        pts.add(Offset(x, 0f))
        pts.add(Offset(x, h))
        x += step
    }
    var y = step
    while (y < h) {
        pts.add(Offset(0f, y))
        pts.add(Offset(w, y))
        y += step
    }
    if (pts.isNotEmpty()) {
        drawPoints(
            points = pts,
            pointMode = PointMode.Lines,
            color = colors.paperGrid,
            strokeWidth = 1f
        )
    }
    if (showMarginRule) {
        val m1 = 16.dp.toPx()
        val m2 = 20.dp.toPx()
        drawPoints(
            points = listOf(Offset(m1, 0f), Offset(m1, h), Offset(m2, 0f), Offset(m2, h)),
            pointMode = PointMode.Lines,
            color = colors.marginRule,
            strokeWidth = 1.2f
        )
    }
}

/**
 * Tactile student stationery card (12dp radius, crisp border + paper spine edge, optional subject tab).
 * Uses purely opaque surfaces without glassmorphism or semi-transparent overdraw.
 */
@Composable
fun KitCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    highlighted: Boolean = false,
    tabAccent: Color? = null,
    containerColor: Color? = null,
    contentPadding: Dp = StudentKitTokens.Space.md,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalStudentKitColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(StudentKitTokens.Radius.card)
    val bg = containerColor ?: when {
        highlighted -> colors.secondaryContainer
        onClick != null && isPressed -> colors.elevated
        else -> colors.surface
    }
    val border = when {
        highlighted || (onClick != null && isPressed) -> colors.primary
        else -> colors.divider
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                val scale = if (onClick != null && isPressed) 0.98f else 1f
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
    ) {
        if (tabAccent != null) {
            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(tabAccent)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(contentPadding),
                    content = content
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (highlighted) colors.primary else colors.paperEdge)
        )
    }
}

/**
 * Student highlighter-pen badge using WCAG AA ink on warm highlighter surface.
 */
@Composable
fun KitHighlighterTag(
    text: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalStudentKitColors.current
    val shape = RoundedCornerShape(StudentKitTokens.Radius.chip)
    Row(
        modifier = modifier
            .clip(shape)
            .background(colors.highlighter)
            .border(1.dp, colors.divider, shape)
            .padding(
                horizontal = StudentKitTokens.Space.sm,
                vertical = StudentKitTokens.Space.xxs
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xs)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.highlighterInk,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = text,
            color = colors.highlighterInk,
            fontSize = StudentKitTokens.Type.caption,
            fontWeight = StudentKitTokens.Type.labelWeight
        )
    }
}

/**
 * Diary section divider heading with ruled baseline and optional tool count badge.
 */
@Composable
fun KitRuledHeading(
    title: String,
    badge: String? = null,
    accent: Color? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalStudentKitColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xs)
        ) {
            if (accent != null) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 20.dp)
                        .clip(RoundedCornerShape(StudentKitTokens.Space.xxs))
                        .background(accent)
                )
            }
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = StudentKitTokens.Type.title,
                fontWeight = StudentKitTokens.Type.titleWeight,
                modifier = Modifier.weight(1f)
            )
            if (badge != null) {
                Text(
                    text = badge,
                    color = colors.textSecondary,
                    fontSize = StudentKitTokens.Type.caption,
                    fontWeight = StudentKitTokens.Type.labelWeight
                )
            }
        }
        Spacer(modifier = Modifier.height(StudentKitTokens.Space.xs))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.divider)
        )
    }
}

/**
 * Tactile filter chip enforcing 12dp radius and >=44dp minimum height.
 */
@Composable
fun KitChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val colors = LocalStudentKitColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(StudentKitTokens.Radius.chip)
    val bg = when {
        selected -> colors.primary
        isPressed -> colors.elevated
        else -> colors.surface
    }
    val fg = if (selected) colors.onPrimary else colors.textPrimary
    val border = if (selected || isPressed) colors.primary else colors.divider

    Row(
        modifier = modifier
            .defaultMinSize(
                minWidth = StudentKitTokens.TapTarget.minWidth,
                minHeight = StudentKitTokens.TapTarget.minHeight
            )
            .graphicsLayer {
                val scale = if (isPressed) 0.97f else 1f
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = StudentKitTokens.Space.md, vertical = StudentKitTokens.Space.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(StudentKitTokens.Space.xs))
        }
        Text(
            text = label,
            color = fg,
            fontSize = StudentKitTokens.Type.caption,
            fontWeight = StudentKitTokens.Type.labelWeight,
            maxLines = 1
        )
    }
}

/**
 * Multi-option segmented control adhering strictly to 12dp radius and 44dp min height.
 */
@Composable
fun <T> KitSegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalStudentKitColors.current
    val outerShape = RoundedCornerShape(StudentKitTokens.Radius.segmented)
    val innerShape = RoundedCornerShape(StudentKitTokens.Radius.chip)

    Row(
        modifier = modifier
            .clip(outerShape)
            .background(colors.elevated)
            .border(1.dp, colors.divider, outerShape)
            .padding(StudentKitTokens.Space.xxs),
        horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xxs)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = StudentKitTokens.TapTarget.minHeight)
                    .clip(innerShape)
                    .background(if (isSelected) colors.primary else colors.elevated)
                    .clickable(role = Role.Tab) { onSelect(value) }
                    .padding(horizontal = StudentKitTokens.Space.sm, vertical = StudentKitTokens.Space.xs),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSelected) colors.onPrimary else colors.textSecondary,
                    fontSize = StudentKitTokens.Type.caption,
                    fontWeight = StudentKitTokens.Type.labelWeight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Accessible search input field (>= 44dp min height, 12dp radius, clear button >= 44x44dp).
 */
@Composable
fun KitSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSubmit: (() -> Unit)? = null
) {
    val colors = LocalStudentKitColors.current
    val shape = RoundedCornerShape(StudentKitTokens.Radius.input)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, if (value.isNotEmpty()) colors.primary else colors.divider, shape)
            .padding(start = StudentKitTokens.Space.sm, end = StudentKitTokens.Space.xxs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(StudentKitTokens.Space.xs))
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = colors.textSecondary,
                    fontSize = StudentKitTokens.Type.body,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = colors.textPrimary,
                    fontSize = StudentKitTokens.Type.body,
                    fontWeight = FontWeight.Normal
                ),
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmit?.invoke() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(StudentKitTokens.TapTarget.min)
                    .clip(RoundedCornerShape(StudentKitTokens.Radius.button))
                    .clickable(role = Role.Button) { onValueChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Structured Skeleton Grid — required Loading state (no circular spinners).
 */
@Composable
fun KitSkeletonGrid(
    columns: Int,
    itemCount: Int = 6,
    modifier: Modifier = Modifier
) {
    val colors = LocalStudentKitColors.current
    val shape = RoundedCornerShape(StudentKitTokens.Radius.card)
    val rows = (itemCount + columns - 1) / columns

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
    ) {
        repeat(rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
            ) {
                repeat(columns) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(colors.skeletonBase)
                            .border(1.dp, colors.divider, shape)
                            .padding(StudentKitTokens.Space.md),
                        verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(StudentKitTokens.Radius.chip))
                                .background(colors.skeletonHighlight)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(16.dp)
                                .clip(RoundedCornerShape(StudentKitTokens.Space.xxs))
                                .background(colors.skeletonHighlight)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.95f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(StudentKitTokens.Space.xxs))
                                .background(colors.skeletonHighlight)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Structured Skeleton Rows for tool workspace & document detail loading states.
 */
@Composable
fun KitSkeletonRows(
    rowCount: Int = 5,
    modifier: Modifier = Modifier
) {
    val colors = LocalStudentKitColors.current
    val shape = RoundedCornerShape(StudentKitTokens.Radius.card)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(StudentKitTokens.Space.md),
        verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.md)
    ) {
        // Header block skeleton
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.skeletonBase)
                .border(1.dp, colors.divider, shape)
                .padding(StudentKitTokens.Space.md),
            verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(20.dp)
                    .clip(RoundedCornerShape(StudentKitTokens.Space.xxs))
                    .background(colors.skeletonHighlight)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(StudentKitTokens.Space.xxs))
                    .background(colors.skeletonHighlight)
            )
            Spacer(modifier = Modifier.height(StudentKitTokens.Space.xs))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(StudentKitTokens.Radius.input))
                    .background(colors.skeletonHighlight)
            )
        }
        repeat(rowCount) { idx ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(colors.skeletonBase)
                    .border(1.dp, colors.divider, shape)
                    .padding(StudentKitTokens.Space.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(StudentKitTokens.Radius.chip))
                        .background(colors.skeletonHighlight)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xs)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (idx % 2 == 0) 0.65f else 0.5f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(StudentKitTokens.Space.xxs))
                            .background(colors.skeletonHighlight)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(StudentKitTokens.Space.xxs))
                            .background(colors.skeletonHighlight)
                    )
                }
            }
        }
    }
}

/**
 * Empty State: Empty Vector Icon + single concise line + actionable CTA button.
 */
@Composable
fun KitEmptyState(
    message: String,
    ctaLabel: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.Inbox
) {
    val colors = LocalStudentKitColors.current
    KitCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = StudentKitTokens.Space.lg
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(StudentKitTokens.Radius.card))
                    .background(colors.elevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = message,
                color = colors.textSecondary,
                fontSize = StudentKitTokens.Type.body,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(StudentKitTokens.Space.xxs))
            KitButton(
                text = ctaLabel,
                onClick = onCtaClick,
                variant = KitButtonVariant.PRIMARY
            )
        }
    }
}

/**
 * Error State: High-contrast error card + brief explanation + Retry/Recovery CTA.
 */
@Composable
fun KitErrorState(
    title: String,
    explanation: String,
    retryLabel: String = "Retry",
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalStudentKitColors.current
    val shape = RoundedCornerShape(StudentKitTokens.Radius.card)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.errorContainer)
            .border(1.dp, colors.error, shape)
            .padding(StudentKitTokens.Space.lg),
        verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xs)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = colors.error,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                color = colors.error,
                fontSize = StudentKitTokens.Type.title,
                fontWeight = StudentKitTokens.Type.titleWeight
            )
        }
        Text(
            text = explanation,
            color = colors.textPrimary,
            fontSize = StudentKitTokens.Type.body
        )
        Spacer(modifier = Modifier.height(StudentKitTokens.Space.xxs))
        KitButton(
            text = retryLabel,
            onClick = onRetry,
            variant = KitButtonVariant.DESTRUCTIVE
        )
    }
}

@Composable
fun KitSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    val colors = LocalStudentKitColors.current
    SnackbarHost(hostState = hostState, modifier = modifier) { data: SnackbarData ->
        val shape = RoundedCornerShape(StudentKitTokens.Radius.card)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StudentKitTokens.Space.md, vertical = StudentKitTokens.Space.sm)
                .clip(shape)
                .background(colors.elevated)
                .border(1.dp, colors.divider, shape)
                .padding(horizontal = StudentKitTokens.Space.md, vertical = StudentKitTokens.Space.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = data.visuals.message,
                color = colors.textPrimary,
                fontSize = StudentKitTokens.Type.body,
                modifier = Modifier.weight(1f)
            )
            val actionLabel = data.visuals.actionLabel
            if (actionLabel != null) {
                Spacer(modifier = Modifier.width(StudentKitTokens.Space.xs))
                KitButton(
                    text = actionLabel,
                    onClick = { data.performAction() },
                    variant = KitButtonVariant.PRIMARY
                )
            }
        }
    }
}
