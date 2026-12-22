package org.studentkit.proplus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import org.studentkit.proplus.BuildConfig
import org.studentkit.proplus.data.cache.BoundedBitmapCache
import org.studentkit.proplus.data.model.StudentToolCatalog
import org.studentkit.proplus.data.model.ThemePreference
import org.studentkit.proplus.ui.components.KitButton
import org.studentkit.proplus.ui.components.KitButtonVariant
import org.studentkit.proplus.ui.components.KitCard
import org.studentkit.proplus.ui.components.KitSegmentedControl
import org.studentkit.proplus.ui.components.diaryPaperGrid
import org.studentkit.proplus.ui.theme.LocalStudentKitColors
import org.studentkit.proplus.ui.theme.ResponsiveMetrics
import org.studentkit.proplus.ui.theme.StudentKitTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SyncSettingsScreen(
    themePreference: ThemePreference,
    lastUpdatedMillis: Long,
    onSelectTheme: (ThemePreference) -> Unit,
    onOpenZiteCloudSync: () -> Unit,
    onBackupJson: () -> Unit,
    onRestoreJson: () -> Unit,
    onOpenSourceViewer: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalStudentKitColors.current
    var cacheKb by remember { mutableIntStateOf(BoundedBitmapCache.currentSizeKb()) }
    val lastUpdatedLabel = remember(lastUpdatedMillis) {
        if (lastUpdatedMillis <= 0L) "Not modified yet"
        else SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(lastUpdatedMillis))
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
            item(key = "set_header") {
                Column(verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xxs)) {
                    Text(
                        text = "Sync & Settings",
                        color = colors.textPrimary,
                        fontSize = StudentKitTokens.Type.display,
                        fontWeight = StudentKitTokens.Type.displayWeight
                    )
                    Text(
                        text = "Theme, Zite Cloud sync, JSON backups & memory profile",
                        color = colors.textSecondary,
                        fontSize = StudentKitTokens.Type.body
                    )
                }
            }

            // Appearance Theme Mode
            item(key = "appearance") {
                KitCard(contentPadding = StudentKitTokens.Space.md) {
                    Text(
                        text = "Appearance",
                        color = colors.textPrimary,
                        fontSize = StudentKitTokens.Type.title,
                        fontWeight = StudentKitTokens.Type.titleWeight
                    )
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xxs))
                    Text(
                        text = "Matches both native views and offline tool canvases",
                        color = colors.textSecondary,
                        fontSize = StudentKitTokens.Type.body
                    )
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.sm))
                    KitSegmentedControl(
                        options = ThemePreference.entries.map { it to it.label },
                        selected = themePreference,
                        onSelect = onSelectTheme,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Zite Cloud Sync Card
            item(key = "zite_sync") {
                KitCard(contentPadding = StudentKitTokens.Space.md) {
                    Text(
                        text = "Zite Cloud Sync",
                        color = colors.textPrimary,
                        fontSize = StudentKitTokens.Type.title,
                        fontWeight = StudentKitTokens.Type.titleWeight
                    )
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xxs))
                    Text(
                        text = "Connect your studentkit-proplus.zite.so account to sync stamps, CGPA, attendance and notes across devices.",
                        color = colors.textSecondary,
                        fontSize = StudentKitTokens.Type.body
                    )
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.md))
                    KitButton(
                        text = "Open Zite Cloud Sync",
                        leadingIcon = Icons.Rounded.CloudSync,
                        variant = KitButtonVariant.PRIMARY,
                        onClick = onOpenZiteCloudSync,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Offline JSON Backup & Restore
            item(key = "local_backup") {
                KitCard(contentPadding = StudentKitTokens.Space.md) {
                    Text(
                        text = "Device Backup & Restore",
                        color = colors.textPrimary,
                        fontSize = StudentKitTokens.Type.title,
                        fontWeight = StudentKitTokens.Type.titleWeight
                    )
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xxs))
                    Text(
                        text = "Last updated: $lastUpdatedLabel",
                        color = colors.textSecondary,
                        fontSize = StudentKitTokens.Type.caption,
                        fontWeight = StudentKitTokens.Type.labelWeight
                    )
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.md))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
                    ) {
                        KitButton(
                            text = "Export JSON",
                            leadingIcon = Icons.Rounded.Download,
                            onClick = onBackupJson,
                            modifier = Modifier.weight(1f)
                        )
                        KitButton(
                            text = "Import JSON",
                            leadingIcon = Icons.Rounded.Upload,
                            onClick = onRestoreJson,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Hardware & Memory Profile
            item(key = "hw_profile") {
                KitCard(contentPadding = StudentKitTokens.Space.md) {
                    Text(
                        text = "Performance & Cache",
                        color = colors.textPrimary,
                        fontSize = StudentKitTokens.Type.title,
                        fontWeight = StudentKitTokens.Type.titleWeight
                    )
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xs))
                    InfoRow("Version", "${BuildConfig.VERSION_NAME} (API 36)")
                    InfoRow("Offline Tools", "${StudentToolCatalog.TOOLS.size} active on-device")
                    InfoRow("Bitmap Cache", "$cacheKb KB / ${BoundedBitmapCache.maxSizeKb()} KB ceiling")
                    InfoRow("Idle Background CPU", "0% (No background polling)")
                    InfoRow("Optimization", "R8 Shrunk + ART Baseline Profile")
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.md))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
                    ) {
                        KitButton(
                            text = "Clear Cache",
                            leadingIcon = Icons.Rounded.CleaningServices,
                            onClick = {
                                BoundedBitmapCache.evictAll()
                                cacheKb = BoundedBitmapCache.currentSizeKb()
                                onShowMessage("Thumbnail cache cleared")
                            },
                            modifier = Modifier.weight(1f)
                        )
                        KitButton(
                            text = "Source Code",
                            leadingIcon = Icons.Rounded.Code,
                            onClick = onOpenSourceViewer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item(key = "set_spacer") {
                Spacer(modifier = Modifier.height(StudentKitTokens.Space.md))
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val colors = LocalStudentKitColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = StudentKitTokens.Type.body
        )
        Text(
            text = value,
            color = colors.textPrimary,
            fontSize = StudentKitTokens.Type.caption,
            fontWeight = FontWeight.Medium
        )
    }
    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xs))
}
