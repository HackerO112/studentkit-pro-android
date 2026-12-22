package org.studentkit.proplus.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Strict, single-source Design Token registry for StudentKit Pro+.
 *
 * Spacing Scale: 4, 8, 12, 16, 24, 32 dp ONLY.
 * Radius Scale:  12 dp default (24 dp bottom sheet top corners).
 * Type Scale:    13, 14, 20, 28 sp ONLY.
 * Touch Target:  Minimum 44 x 44 dp for all interactive controls.
 */
object StudentKitTokens {

    object Space {
        val xxs: Dp = 4.dp
        val xs: Dp = 8.dp
        val sm: Dp = 12.dp
        val md: Dp = 16.dp
        val lg: Dp = 24.dp
        val xl: Dp = 32.dp
    }

    object Radius {
        val card: Dp = 12.dp
        val button: Dp = 12.dp
        val input: Dp = 12.dp
        val chip: Dp = 12.dp
        val segmented: Dp = 12.dp
        val sheetTop: Dp = 24.dp
    }

    object Type {
        val caption: TextUnit = 13.sp
        val body: TextUnit = 14.sp
        val title: TextUnit = 20.sp
        val display: TextUnit = 28.sp

        val displayWeight: FontWeight = FontWeight.Medium // 500
        val titleWeight: FontWeight = FontWeight.Medium   // 500
        val bodyWeight: FontWeight = FontWeight.Normal    // 400
        val labelWeight: FontWeight = FontWeight.Medium   // 500
    }

    object TapTarget {
        val min: Dp = 44.dp
        val minWidth: Dp = 44.dp
        val minHeight: Dp = 44.dp
    }

    object Palette {
        // Dark Mode Palette (Matte ink ledger surfaces — zero semi-transparent overdraw)
        val darkBackground = Color(0xFF0D1117)
        val darkSurface = Color(0xFF161B22)
        val darkElevated = Color(0xFF1E2530)
        val darkDivider = Color(0xFF2E3746)
        val darkPaperGrid = Color(0xFF19202B)
        val darkMarginRule = Color(0xFF472930)
        val darkPaperEdge = Color(0xFF252E3C)
        val darkHighlighter = Color(0xFF4A3B12)
        val darkHighlighterInk = Color(0xFFFEF08A)
        val darkTextPrimary = Color(0xFFF4F2EC)
        // High-contrast neutral verified >= 4.5:1 on darkSurface & darkElevated
        val darkTextSecondary = Color(0xFFA3ACB9)
        val darkPrimary = Color(0xFF34D399)
        val darkOnPrimary = Color(0xFF04221B)
        val darkSecondaryContainer = Color(0xFF132D25)
        val darkOnSecondaryContainer = Color(0xFFA7F3D0)
        val darkAccentGold = Color(0xFFFBBF24)
        val darkDisabledSurface = Color(0xFF151921)
        val darkDisabledContent = Color(0xFF6B7482)
        val darkError = Color(0xFFF87171)
        val darkErrorContainer = Color(0xFF2C1317)
        val darkSkeletonBase = Color(0xFF1A2029)
        val darkSkeletonHighlight = Color(0xFF262E3B)

        // Light Mode Palette (Archival cream student diary — zero glassmorphism, WCAG AA >= 4.5:1)
        val lightBackground = Color(0xFFFAF7F0)
        val lightSurface = Color(0xFFFFFFFF)
        val lightElevated = Color(0xFFF2ECE0)
        val lightDivider = Color(0xFFD9D0BF)
        val lightPaperGrid = Color(0xFFECE5D4)
        val lightMarginRule = Color(0xFFE3B2B2)
        val lightPaperEdge = Color(0xFFCEC5B2)
        val lightHighlighter = Color(0xFFFEF08A)
        val lightHighlighterInk = Color(0xFF11161C)
        val lightTextPrimary = Color(0xFF11161C)
        // High-contrast graphite neutral verified >= 4.5:1 on lightBackground & lightSurface
        val lightTextSecondary = Color(0xFF4A515C)
        val lightPrimary = Color(0xFF0F766E)
        val lightOnPrimary = Color(0xFFFFFFFF)
        val lightSecondaryContainer = Color(0xFFE3F2EE)
        val lightOnSecondaryContainer = Color(0xFF0B4F4A)
        val lightAccentGold = Color(0xFFB45309)
        val lightDisabledSurface = Color(0xFFEAE4D8)
        val lightDisabledContent = Color(0xFF707580)
        val lightError = Color(0xFFB91C1C)
        val lightErrorContainer = Color(0xFFFEE2E2)
        val lightSkeletonBase = Color(0xFFEBE4D7)
        val lightSkeletonHighlight = Color(0xFFDCD3C2)
    }

    /**
     * Computes WCAG 2.1 contrast ratio between two opaque sRGB Colors.
     */
    fun contrastRatio(foreground: Color, background: Color): Double {
        val l1 = relativeLuminance(foreground)
        val l2 = relativeLuminance(background)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun channel(v: Float): Double {
            val d = v.toDouble().coerceIn(0.0, 1.0)
            return if (d <= 0.03928) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)
    }
}

@Immutable
data class StudentKitColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val elevated: Color,
    val divider: Color,
    val paperGrid: Color,
    val marginRule: Color,
    val paperEdge: Color,
    val highlighter: Color,
    val highlighterInk: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val accentGold: Color,
    val disabledSurface: Color,
    val disabledContent: Color,
    val error: Color,
    val errorContainer: Color,
    val skeletonBase: Color,
    val skeletonHighlight: Color
)

fun studentKitDarkColors() = StudentKitColors(
    isDark = true,
    background = StudentKitTokens.Palette.darkBackground,
    surface = StudentKitTokens.Palette.darkSurface,
    elevated = StudentKitTokens.Palette.darkElevated,
    divider = StudentKitTokens.Palette.darkDivider,
    paperGrid = StudentKitTokens.Palette.darkPaperGrid,
    marginRule = StudentKitTokens.Palette.darkMarginRule,
    paperEdge = StudentKitTokens.Palette.darkPaperEdge,
    highlighter = StudentKitTokens.Palette.darkHighlighter,
    highlighterInk = StudentKitTokens.Palette.darkHighlighterInk,
    textPrimary = StudentKitTokens.Palette.darkTextPrimary,
    textSecondary = StudentKitTokens.Palette.darkTextSecondary,
    primary = StudentKitTokens.Palette.darkPrimary,
    onPrimary = StudentKitTokens.Palette.darkOnPrimary,
    secondaryContainer = StudentKitTokens.Palette.darkSecondaryContainer,
    onSecondaryContainer = StudentKitTokens.Palette.darkOnSecondaryContainer,
    accentGold = StudentKitTokens.Palette.darkAccentGold,
    disabledSurface = StudentKitTokens.Palette.darkDisabledSurface,
    disabledContent = StudentKitTokens.Palette.darkDisabledContent,
    error = StudentKitTokens.Palette.darkError,
    errorContainer = StudentKitTokens.Palette.darkErrorContainer,
    skeletonBase = StudentKitTokens.Palette.darkSkeletonBase,
    skeletonHighlight = StudentKitTokens.Palette.darkSkeletonHighlight
)

fun studentKitLightColors() = StudentKitColors(
    isDark = false,
    background = StudentKitTokens.Palette.lightBackground,
    surface = StudentKitTokens.Palette.lightSurface,
    elevated = StudentKitTokens.Palette.lightElevated,
    divider = StudentKitTokens.Palette.lightDivider,
    paperGrid = StudentKitTokens.Palette.lightPaperGrid,
    marginRule = StudentKitTokens.Palette.lightMarginRule,
    paperEdge = StudentKitTokens.Palette.lightPaperEdge,
    highlighter = StudentKitTokens.Palette.lightHighlighter,
    highlighterInk = StudentKitTokens.Palette.lightHighlighterInk,
    textPrimary = StudentKitTokens.Palette.lightTextPrimary,
    textSecondary = StudentKitTokens.Palette.lightTextSecondary,
    primary = StudentKitTokens.Palette.lightPrimary,
    onPrimary = StudentKitTokens.Palette.lightOnPrimary,
    secondaryContainer = StudentKitTokens.Palette.lightSecondaryContainer,
    onSecondaryContainer = StudentKitTokens.Palette.lightOnSecondaryContainer,
    accentGold = StudentKitTokens.Palette.lightAccentGold,
    disabledSurface = StudentKitTokens.Palette.lightDisabledSurface,
    disabledContent = StudentKitTokens.Palette.lightDisabledContent,
    error = StudentKitTokens.Palette.lightError,
    errorContainer = StudentKitTokens.Palette.lightErrorContainer,
    skeletonBase = StudentKitTokens.Palette.lightSkeletonBase,
    skeletonHighlight = StudentKitTokens.Palette.lightSkeletonHighlight
)

/**
 * Distinct opaque stationery ink colors for subject/category diary dividers.
 */
fun categorySpineColor(categoryName: String, isDark: Boolean): Color {
    return if (isDark) {
        when (categoryName) {
            "PDF" -> Color(0xFF34D399)
            "Documents" -> Color(0xFF60A5FA)
            "Practical File" -> Color(0xFFFBBF24)
            "Study" -> Color(0xFFA78BFA)
            "Math" -> Color(0xFF38BDF8)
            "Images" -> Color(0xFFFB7185)
            "Code" -> Color(0xFF4ADE80)
            "Text" -> Color(0xFF818CF8)
            else -> Color(0xFF34D399)
        }
    } else {
        when (categoryName) {
            "PDF" -> Color(0xFF0F766E)
            "Documents" -> Color(0xFF1D4ED8)
            "Practical File" -> Color(0xFFB45309)
            "Study" -> Color(0xFF6D28D9)
            "Math" -> Color(0xFF0369A1)
            "Images" -> Color(0xFFBE123C)
            "Code" -> Color(0xFF15803D)
            "Text" -> Color(0xFF4338CA)
            else -> Color(0xFF0F766E)
        }
    }
}

enum class StudentKitBreakpoint {
    COMPACT,  // < 360 dp
    MEDIUM,   // 360 .. 599 dp
    EXPANDED  // >= 600 dp
}

@Immutable
data class ResponsiveMetrics(
    val breakpoint: StudentKitBreakpoint,
    val horizontalPadding: Dp,
    val gridColumns: Int,
    val statColumns: Int,
    val contentMaxWidth: Dp
) {
    companion object {
        fun fromWidth(availableWidth: Dp): ResponsiveMetrics {
            return when {
                availableWidth < 360.dp -> ResponsiveMetrics(
                    breakpoint = StudentKitBreakpoint.COMPACT,
                    horizontalPadding = StudentKitTokens.Space.sm,
                    gridColumns = 1,
                    statColumns = 1,
                    contentMaxWidth = availableWidth
                )
                availableWidth < 600.dp -> ResponsiveMetrics(
                    breakpoint = StudentKitBreakpoint.MEDIUM,
                    horizontalPadding = StudentKitTokens.Space.md,
                    gridColumns = 2,
                    statColumns = 2,
                    contentMaxWidth = availableWidth
                )
                availableWidth < 900.dp -> ResponsiveMetrics(
                    breakpoint = StudentKitBreakpoint.EXPANDED,
                    horizontalPadding = StudentKitTokens.Space.lg,
                    gridColumns = 3,
                    statColumns = 4,
                    contentMaxWidth = 960.dp
                )
                else -> ResponsiveMetrics(
                    breakpoint = StudentKitBreakpoint.EXPANDED,
                    horizontalPadding = StudentKitTokens.Space.lg,
                    gridColumns = 4,
                    statColumns = 4,
                    contentMaxWidth = 1200.dp
                )
            }
        }
    }
}
