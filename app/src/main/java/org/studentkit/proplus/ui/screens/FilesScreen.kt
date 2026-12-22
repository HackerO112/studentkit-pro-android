package org.studentkit.proplus.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Approval
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.studentkit.proplus.data.cache.BoundedBitmapCache
import org.studentkit.proplus.data.model.SavedExportFile
import org.studentkit.proplus.ui.components.KitButton
import org.studentkit.proplus.ui.components.KitButtonVariant
import org.studentkit.proplus.ui.components.KitCard
import org.studentkit.proplus.ui.components.KitChip
import org.studentkit.proplus.ui.components.KitEmptyState
import org.studentkit.proplus.ui.components.KitIconButton
import org.studentkit.proplus.ui.components.KitSearchField
import org.studentkit.proplus.ui.components.diaryPaperGrid
import org.studentkit.proplus.ui.theme.LocalStudentKitColors
import org.studentkit.proplus.ui.theme.ResponsiveMetrics
import org.studentkit.proplus.ui.theme.StudentKitTokens
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FilesScreen(
    exports: List<SavedExportFile>,
    onOpenToolById: (String) -> Unit,
    onOpenExport: (SavedExportFile) -> Unit,
    onShareExport: (SavedExportFile) -> Unit,
    onDeleteExport: (SavedExportFile) -> Unit,
    onRefreshExports: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalStudentKitColors.current
    var pendingDelete by remember { mutableStateOf<SavedExportFile?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(ExportFileFilter.ALL) }
    val filteredExports = remember(exports, query, filter) {
        filterExportFiles(exports, query, filter)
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
            item(key = "files_header") {
                Column(verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xxs)) {
                    Text(
                        text = "Studio & Files",
                        color = colors.textPrimary,
                        fontSize = StudentKitTokens.Type.display,
                        fontWeight = StudentKitTokens.Type.displayWeight
                    )
                    Text(
                        text = "Quick launchers and files saved in Downloads/StudentKitPro",
                        color = colors.textSecondary,
                        fontSize = StudentKitTokens.Type.body
                    )
                }
            }

            // Flagship Studio Quick Launchers
            item(key = "studios") {
                val shortcuts = listOf(
                    Triple("pdf-image-editor", "PDF & Image Editor", Icons.Rounded.EditNote),
                    Triple("stamp-studio", "Stamp Studio", Icons.Rounded.Approval),
                    Triple("practical-file", "Practical File", Icons.Rounded.MenuBook)
                )
                Column(verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)) {
                    shortcuts.forEach { (id, label, icon) ->
                        KitCard(
                            onClick = { onOpenToolById(id) },
                            contentPadding = StudentKitTokens.Space.md
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(StudentKitTokens.Radius.button))
                                            .background(colors.secondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = colors.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = label,
                                        color = colors.textPrimary,
                                        fontSize = StudentKitTokens.Type.body,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.OpenInNew,
                                    contentDescription = "Open $label",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (exports.isNotEmpty()) {
                item(key = "vault_filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xs)
                        ) {
                            KitSearchField(
                                value = query,
                                onValueChange = { query = it },
                                placeholder = "Search saved files",
                                modifier = Modifier.weight(1f)
                            )
                            KitIconButton(
                                icon = Icons.Rounded.Refresh,
                                contentDescription = "Refresh saved files",
                                onClick = onRefreshExports
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xs)
                        ) {
                            ExportFileFilter.entries.forEach { option ->
                                KitChip(
                                    label = option.label,
                                    selected = filter == option,
                                    onClick = { filter = option }
                                )
                            }
                        }
                    }
                }
            }

            item(key = "vault_hdr") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Saved Exports (${filteredExports.size})",
                        color = colors.textPrimary,
                        fontSize = StudentKitTokens.Type.title,
                        fontWeight = StudentKitTokens.Type.titleWeight
                    )
                    Text(
                        text = if (query.isNotBlank() || filter != ExportFileFilter.ALL) "Filtered" else "On device",
                        color = colors.textSecondary,
                        fontSize = StudentKitTokens.Type.caption
                    )
                }
            }

            if (exports.isEmpty()) {
                item(key = "empty_vault") {
                    KitEmptyState(
                        icon = Icons.Rounded.FolderOpen,
                        message = "No exported PDFs or files yet.",
                        ctaLabel = "Open Merge PDF",
                        onCtaClick = { onOpenToolById("merge-pdf") }
                    )
                }
            } else if (filteredExports.isEmpty()) {
                item(key = "no_filter_matches") {
                    Text(
                        text = "No saved files match your search.",
                        color = colors.textSecondary,
                        fontSize = StudentKitTokens.Type.body,
                        modifier = Modifier.padding(vertical = StudentKitTokens.Space.sm)
                    )
                }
            } else {
                items(filteredExports, key = { it.absolutePath }) { file ->
                    ExportFileRow(
                        item = file,
                        onOpen = { onOpenExport(file) },
                        onShare = { onShareExport(file) },
                        onDeleteRequest = { pendingDelete = file }
                    )
                }
            }

            item(key = "files_spacer") {
                Spacer(modifier = Modifier.height(StudentKitTokens.Space.md))
            }
        }
    }

    val toDelete = pendingDelete
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = {
                Text(
                    text = "Delete saved file?",
                    fontSize = StudentKitTokens.Type.title,
                    fontWeight = StudentKitTokens.Type.titleWeight
                )
            },
            text = {
                Text(
                    text = "Remove ${toDelete.fileName} from internal StudentKit exports?",
                    fontSize = StudentKitTokens.Type.body
                )
            },
            confirmButton = {
                KitButton(
                    text = "Delete",
                    variant = KitButtonVariant.DESTRUCTIVE,
                    onClick = {
                        onDeleteExport(toDelete)
                        pendingDelete = null
                    }
                )
            },
            dismissButton = {
                KitButton(
                    text = "Cancel",
                    onClick = { pendingDelete = null }
                )
            }
        )
    }
}

@Composable
private fun ExportFileRow(
    item: SavedExportFile,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    val colors = LocalStudentKitColors.current
    val thumb by produceState<Bitmap?>(initialValue = null, key1 = item.absolutePath) {
        value = BoundedBitmapCache.loadThumbnail(File(item.absolutePath), 140)
    }
    val dateStr = remember(item.lastModifiedMillis) {
        SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(item.lastModifiedMillis))
    }

    KitCard(
        onClick = onOpen,
        contentPadding = StudentKitTokens.Space.md
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(StudentKitTokens.Radius.card))
                    .background(colors.elevated)
                    .border(1.dp, colors.divider, RoundedCornerShape(StudentKitTokens.Radius.card)),
                contentAlignment = Alignment.Center
            ) {
                val bmp = thumb
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val icon = when {
                        item.mimeType.contains("pdf") -> Icons.Rounded.PictureAsPdf
                        item.mimeType.startsWith("video/") -> Icons.Rounded.Videocam
                        else -> Icons.Rounded.Description
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.fileName,
                    color = colors.textPrimary,
                    fontSize = StudentKitTokens.Type.body,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(StudentKitTokens.Space.xxs))
                Text(
                    text = "${formatFileSize(item.sizeBytes)} · $dateStr",
                    color = colors.textSecondary,
                    fontSize = StudentKitTokens.Type.caption
                )
            }

            KitIconButton(
                icon = Icons.Rounded.Share,
                contentDescription = "Share file",
                onClick = onShare
            )
            KitIconButton(
                icon = Icons.Rounded.DeleteOutline,
                contentDescription = "Delete file",
                onClick = onDeleteRequest
            )
        }
    }
}

enum class ExportFileFilter(val label: String) {
    ALL("All"),
    PDF("PDF"),
    IMAGES("Images"),
    VIDEO("Video"),
    OTHER("Other")
}

fun filterExportFiles(
    exports: List<SavedExportFile>,
    query: String,
    filter: ExportFileFilter
): List<SavedExportFile> {
    val normalizedQuery = query.trim().lowercase(Locale.ROOT)
    return exports.filter { item ->
        val matchesQuery = normalizedQuery.isEmpty() ||
            item.fileName.lowercase(Locale.ROOT).contains(normalizedQuery)
        matchesQuery && matchesExportFilter(item, filter)
    }
}

private fun matchesExportFilter(item: SavedExportFile, filter: ExportFileFilter): Boolean {
    val mime = item.mimeType.lowercase(Locale.ROOT)
    val ext = item.fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
    val isPdf = mime.contains("pdf") || ext == "pdf"
    val isImage = mime.startsWith("image/") || ext in setOf("png", "jpg", "jpeg", "webp", "gif")
    val isVideo = mime.startsWith("video/") || ext in setOf("mp4", "mkv", "webm", "mov")
    return when (filter) {
        ExportFileFilter.ALL -> true
        ExportFileFilter.PDF -> isPdf
        ExportFileFilter.IMAGES -> isImage
        ExportFileFilter.VIDEO -> isVideo
        ExportFileFilter.OTHER -> !isPdf && !isImage && !isVideo
    }
}

private fun formatFileSize(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
    val mb = kb / 1024.0
    return String.format(Locale.US, "%.1f MB", mb)
}
