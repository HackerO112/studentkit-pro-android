package org.studentkit.proplus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import org.studentkit.proplus.data.model.ThemePreference

val LocalStudentKitColors = staticCompositionLocalOf { studentKitDarkColors() }

private val StudentKitShapes = Shapes(
    extraSmall = RoundedCornerShape(StudentKitTokens.Radius.chip),
    small = RoundedCornerShape(StudentKitTokens.Radius.button),
    medium = RoundedCornerShape(StudentKitTokens.Radius.card),
    large = RoundedCornerShape(StudentKitTokens.Radius.sheetTop),
    extraLarge = RoundedCornerShape(StudentKitTokens.Radius.sheetTop)
)

// Fixed Type Scale ONLY: {13, 14, 20, 28} sp
private val StudentKitTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = StudentKitTokens.Type.displayWeight,
        fontSize = StudentKitTokens.Type.display,
        lineHeight = 34.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = StudentKitTokens.Type.displayWeight,
        fontSize = StudentKitTokens.Type.display,
        lineHeight = 34.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = StudentKitTokens.Type.titleWeight,
        fontSize = StudentKitTokens.Type.title,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = StudentKitTokens.Type.titleWeight,
        fontSize = StudentKitTokens.Type.title,
        lineHeight = 26.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = StudentKitTokens.Type.bodyWeight,
        fontSize = StudentKitTokens.Type.body,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = StudentKitTokens.Type.bodyWeight,
        fontSize = StudentKitTokens.Type.body,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = StudentKitTokens.Type.labelWeight,
        fontSize = StudentKitTokens.Type.caption,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = StudentKitTokens.Type.labelWeight,
        fontSize = StudentKitTokens.Type.caption,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = StudentKitTokens.Type.labelWeight,
        fontSize = StudentKitTokens.Type.caption,
        lineHeight = 18.sp
    )
)

@Composable
fun StudentKitTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> systemDark
    }

    val colors = remember(useDark) {
        if (useDark) studentKitDarkColors() else studentKitLightColors()
    }

    val materialScheme = remember(colors) {
        if (colors.isDark) {
            darkColorScheme(
                primary = colors.primary,
                onPrimary = colors.onPrimary,
                secondary = colors.secondaryContainer,
                onSecondary = colors.onSecondaryContainer,
                background = colors.background,
                onBackground = colors.textPrimary,
                surface = colors.surface,
                onSurface = colors.textPrimary,
                surfaceVariant = colors.elevated,
                onSurfaceVariant = colors.textSecondary,
                outline = colors.divider,
                error = colors.error,
                onError = colors.onPrimary,
                errorContainer = colors.errorContainer
            )
        } else {
            lightColorScheme(
                primary = colors.primary,
                onPrimary = colors.onPrimary,
                secondary = colors.secondaryContainer,
                onSecondary = colors.onSecondaryContainer,
                background = colors.background,
                onBackground = colors.textPrimary,
                surface = colors.surface,
                onSurface = colors.textPrimary,
                surfaceVariant = colors.elevated,
                onSurfaceVariant = colors.textSecondary,
                outline = colors.divider,
                error = colors.error,
                onError = colors.onPrimary,
                errorContainer = colors.errorContainer
            )
        }
    }

    CompositionLocalProvider(LocalStudentKitColors provides colors) {
        MaterialTheme(
            colorScheme = materialScheme,
            shapes = StudentKitShapes,
            typography = StudentKitTypography,
            content = content
        )
    }
}
