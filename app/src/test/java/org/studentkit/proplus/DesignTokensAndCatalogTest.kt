package org.studentkit.proplus

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.studentkit.proplus.data.model.StudentToolCatalog
import org.studentkit.proplus.data.model.ToolCategory
import org.studentkit.proplus.ui.theme.ResponsiveMetrics
import org.studentkit.proplus.ui.theme.StudentKitBreakpoint
import org.studentkit.proplus.ui.theme.StudentKitTokens
import org.studentkit.proplus.ui.theme.studentKitDarkColors
import org.studentkit.proplus.ui.theme.studentKitLightColors

class DesignTokensAndCatalogTest {

    @Test
    fun verifyStrictSpacingAndTypeScaleTokens() {
        val spacing = listOf(
            StudentKitTokens.Space.xxs.value.toInt(),
            StudentKitTokens.Space.xs.value.toInt(),
            StudentKitTokens.Space.sm.value.toInt(),
            StudentKitTokens.Space.md.value.toInt(),
            StudentKitTokens.Space.lg.value.toInt(),
            StudentKitTokens.Space.xl.value.toInt()
        )
        assertEquals(listOf(4, 8, 12, 16, 24, 32), spacing)

        val typeScale = listOf(
            StudentKitTokens.Type.caption.value.toInt(),
            StudentKitTokens.Type.body.value.toInt(),
            StudentKitTokens.Type.title.value.toInt(),
            StudentKitTokens.Type.display.value.toInt()
        )
        assertEquals(listOf(13, 14, 20, 28), typeScale)
        assertEquals(12, StudentKitTokens.Radius.card.value.toInt())
        assertEquals(24, StudentKitTokens.Radius.sheetTop.value.toInt())
        assertTrue(StudentKitTokens.TapTarget.min.value >= 44f)
    }

    @Test
    fun verifyWcagAaContrastInLightAndDarkModes() {
        val dark = studentKitDarkColors()
        val light = studentKitLightColors()

        assertTrue(StudentKitTokens.contrastRatio(dark.textPrimary, dark.background) >= 4.5)
        assertTrue(StudentKitTokens.contrastRatio(dark.textPrimary, dark.surface) >= 4.5)
        assertTrue(StudentKitTokens.contrastRatio(dark.textSecondary, dark.surface) >= 4.5)
        assertTrue(StudentKitTokens.contrastRatio(dark.textSecondary, dark.elevated) >= 4.5)
        assertTrue(StudentKitTokens.contrastRatio(dark.onPrimary, dark.primary) >= 4.5)
        assertTrue(StudentKitTokens.contrastRatio(dark.error, dark.errorContainer) >= 4.5)
        assertTrue(StudentKitTokens.contrastRatio(dark.highlighterInk, dark.highlighter) >= 4.5)

        assertTrue(StudentKitTokens.contrastRatio(light.textPrimary, light.background) >= 4.5)
        assertTrue(StudentKitTokens.contrastRatio(light.textPrimary, light.surface) >= 4.5)
        assertTrue(StudentKitTokens.contrastRatio(light.textSecondary, light.surface) >= 4.5)
        assertTrue(StudentKitTokens.contrastRatio(light.textSecondary, light.elevated) >= 4.5)
        assertTrue(StudentKitTokens.contrastRatio(light.onPrimary, light.primary) >= 4.5)
        assertTrue(StudentKitTokens.contrastRatio(light.error, light.errorContainer) >= 4.5)
        assertTrue(StudentKitTokens.contrastRatio(light.highlighterInk, light.highlighter) >= 4.5)
    }

    @Test
    fun verifyAllToolsRegisteredAndSearchable() {
        val tools = StudentToolCatalog.TOOLS
        assertEquals(93, tools.size)
        assertEquals(tools.size, tools.map { it.id }.toSet().size)
        assertTrue(tools.none { it.name.isBlank() || it.desc.isBlank() })
        assertTrue(StudentToolCatalog.search("merge pdf", ToolCategory.ALL).any { it.id == "merge-pdf" })
        assertTrue(StudentToolCatalog.search("", ToolCategory.PDF).size == 14)
    }

    @Test
    fun verifyResponsiveBreakpoints() {
        assertEquals(StudentKitBreakpoint.COMPACT, ResponsiveMetrics.fromWidth(320.dp).breakpoint)
        assertEquals(StudentKitBreakpoint.MEDIUM, ResponsiveMetrics.fromWidth(412.dp).breakpoint)
        assertEquals(StudentKitBreakpoint.EXPANDED, ResponsiveMetrics.fromWidth(720.dp).breakpoint)
    }
}
