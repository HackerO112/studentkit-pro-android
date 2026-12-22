package org.studentkit.proplus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.studentkit.proplus.data.model.StudentTool
import org.studentkit.proplus.data.model.StudentToolCatalog
import org.studentkit.proplus.ui.components.KitCard
import org.studentkit.proplus.ui.components.KitEmptyState
import org.studentkit.proplus.ui.components.KitSearchField
import org.studentkit.proplus.ui.theme.LocalStudentKitColors
import org.studentkit.proplus.ui.theme.StudentKitTokens

/**
 * Quick Jump Command Palette rendered inside a standard 24dp-top-corner ModalBottomSheet.
 */
@Composable
fun CommandPaletteSheet(
    onDismiss: () -> Unit,
    onSelectTool: (StudentTool) -> Unit
) {
    val colors = LocalStudentKitColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    val results = remember(query) { StudentToolCatalog.search(query) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(
            topStart = StudentKitTokens.Radius.sheetTop,
            topEnd = StudentKitTokens.Radius.sheetTop
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = StudentKitTokens.Space.md)
                .padding(bottom = StudentKitTokens.Space.md)
        ) {
            Text(
                text = "Jump to a tool",
                color = colors.textPrimary,
                fontSize = StudentKitTokens.Type.title,
                fontWeight = StudentKitTokens.Type.titleWeight
            )
            Spacer(modifier = Modifier.height(StudentKitTokens.Space.sm))
            KitSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search all ${StudentToolCatalog.TOOLS.size} tools...",
                onSubmit = {
                    results.firstOrNull()?.let {
                        onDismiss()
                        onSelectTool(it)
                    }
                }
            )
            Spacer(modifier = Modifier.height(StudentKitTokens.Space.sm))

            if (results.isEmpty()) {
                KitEmptyState(
                    icon = Icons.Rounded.SearchOff,
                    message = "No tools match \"$query\".",
                    ctaLabel = "Clear query",
                    onCtaClick = { query = "" }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    contentPadding = PaddingValues(vertical = StudentKitTokens.Space.xs),
                    verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xs)
                ) {
                    items(results, key = { it.id }) { tool ->
                        KitCard(
                            onClick = {
                                onDismiss()
                                onSelectTool(tool)
                            },
                            contentPadding = StudentKitTokens.Space.sm
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(StudentKitTokens.Radius.chip))
                                        .background(colors.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = tool.icon,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tool.name,
                                        color = colors.textPrimary,
                                        fontSize = StudentKitTokens.Type.body,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tool.desc,
                                        color = colors.textSecondary,
                                        fontSize = StudentKitTokens.Type.caption,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = tool.category.title,
                                    color = colors.primary,
                                    fontSize = StudentKitTokens.Type.caption,
                                    fontWeight = StudentKitTokens.Type.labelWeight
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
