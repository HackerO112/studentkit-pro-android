package org.studentkit.proplus.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JsResult
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.studentkit.proplus.data.model.SavedExportFile
import org.studentkit.proplus.data.model.StudentTool
import org.studentkit.proplus.data.model.StudentToolCatalog
import org.studentkit.proplus.data.repository.StudentKitRepository
import org.studentkit.proplus.engine.AndroidWebBridge
import org.studentkit.proplus.engine.OfflineAssetClient
import org.studentkit.proplus.ui.components.KitButton
import org.studentkit.proplus.ui.components.KitCard
import org.studentkit.proplus.ui.components.KitErrorState
import org.studentkit.proplus.ui.components.KitIconButton
import org.studentkit.proplus.ui.components.KitSkeletonRows
import org.studentkit.proplus.ui.components.diaryPaperGrid
import org.studentkit.proplus.ui.theme.LocalStudentKitColors
import org.studentkit.proplus.ui.theme.StudentKitTokens
import org.studentkit.proplus.ui.theme.categorySpineColor

/**
 * Native Compose Tool Host hosting any of the 93 offline StudentKit tools or Source Viewer.
 * - Uses structured KitSkeletonRows while loading (never circular spinners).
 * - Renders Error state card with Retry CTA if asset load fails.
 * - Tears down WebView cleanly on exit to enforce 0% idle background CPU and minimal RAM.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ToolHostScreen(
    routePath: String, // e.g. "/tools/merge-pdf" or "/source"
    tool: StudentTool?,
    isPinned: Boolean,
    repository: StudentKitRepository,
    webViewHolder: (WebView?) -> Unit,
    onBack: () -> Unit,
    onTogglePin: () -> Unit,
    onSwitchTool: (StudentTool) -> Unit,
    onSavedFile: (SavedExportFile) -> Unit,
    onShowMessage: (String) -> Unit,
    onLaunchFileChooser: (
        acceptTypes: Array<String>,
        allowMultiple: Boolean,
        callback: ValueCallback<Array<Uri>>
    ) -> Unit,
    onRequestWebPermission: (PermissionRequest) -> Unit,
    onTtsSpeak: (String, Float, Float) -> Unit,
    onTtsStop: () -> Unit,
    onStartSpeechRec: (String) -> Unit,
    onStopSpeechRec: () -> Unit,
    onStartScreenRecord: (Boolean) -> Unit,
    onStopScreenRecord: () -> Unit,
    onStartAudioRecord: () -> Unit,
    onStopAudioRecord: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = LocalStudentKitColors.current
    var isLoading by remember(routePath) { mutableStateOf(true) }
    var loadError by remember(routePath) { mutableStateOf<String?>(null) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var showRelatedSheet by remember { mutableStateOf(false) }

    var jsAlertMessage by remember { mutableStateOf<Pair<String, JsResult>?>(null) }
    var jsConfirmMessage by remember { mutableStateOf<Pair<String, JsResult>?>(null) }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val targetUrl = remember(routePath, reloadNonce) {
        "${OfflineAssetClient.BASE_URL}${routePath}"
    }

    // Keep web dark mode synchronized dynamically when user flips native theme
    LaunchedEffect(colors.isDark, webViewRef) {
        webViewRef?.evaluateJavascript(
            "window.__skpSetDark && window.__skpSetDark(${colors.isDark});",
            null
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewHolder(null)
            webViewRef?.let { wv ->
                wv.stopLoading()
                wv.onPause()
                wv.loadUrl("about:blank")
                (wv.parent as? ViewGroup)?.removeView(wv)
                wv.destroy()
            }
            webViewRef = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Native Top App Bar with 44x44dp controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface)
                .padding(horizontal = StudentKitTokens.Space.md, vertical = StudentKitTokens.Space.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
        ) {
            KitIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                onClick = onBack
            )

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(StudentKitTokens.Radius.button))
                    .background(colors.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tool?.icon ?: Icons.Rounded.Code,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tool?.name ?: "Source Code",
                    color = colors.textPrimary,
                    fontSize = StudentKitTokens.Type.title,
                    fontWeight = StudentKitTokens.Type.titleWeight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tool?.category?.title ?: "StudentKit Pro+ Repository",
                    color = colors.textSecondary,
                    fontSize = StudentKitTokens.Type.caption,
                    fontWeight = StudentKitTokens.Type.labelWeight,
                    maxLines = 1
                )
            }

            if (tool != null) {
                KitIconButton(
                    icon = if (isPinned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = if (isPinned) "Unpin" else "Pin",
                    active = isPinned,
                    onClick = onTogglePin
                )
                KitIconButton(
                    icon = Icons.Rounded.Apps,
                    contentDescription = "Related tools",
                    onClick = { showRelatedSheet = true }
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.divider)
        )

        // Canvas host container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(colors.background)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(colors.background.toArgb())
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            allowFileAccess = false
                            allowContentAccess = true
                            mediaPlaybackRequiresUserGesture = false
                            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            setSupportZoom(true)
                            builtInZoomControls = true
                            displayZoomControls = false
                        }

                        val bridge = AndroidWebBridge(
                            context = ctx,
                            repo = repository,
                            webViewProvider = { this },
                            onSavedFile = onSavedFile,
                            onStatusToast = onShowMessage,
                            onToolMountedCallback = { _ ->
                                isLoading = false
                                evaluateJavascript(
                                    "window.__skpSetDark && window.__skpSetDark(${colors.isDark});",
                                    null
                                )
                            },
                            onTtsSpeak = onTtsSpeak,
                            onTtsStop = onTtsStop,
                            onStartSpeechRecognition = onStartSpeechRec,
                            onStopSpeechRecognition = onStopSpeechRec,
                            onStartScreenRecord = onStartScreenRecord,
                            onStopScreenRecord = onStopScreenRecord,
                            onStartAudioRecord = onStartAudioRecord,
                            onStopAudioRecord = onStopAudioRecord
                        )
                        addJavascriptInterface(bridge, "AndroidBridge")

                        setDownloadListener { dlUrl, _, contentDisp, mimetype, _ ->
                            if (dlUrl.startsWith("data:") && dlUrl.contains(",")) {
                                val header = dlUrl.substring(5, dlUrl.indexOf(','))
                                val mime = header.substringBefore(';').ifBlank { mimetype.ifBlank { "application/octet-stream" } }
                                val fileName = contentDisp
                                    ?.substringAfter("filename=", "")
                                    ?.trim('"', ' ')
                                    ?.takeIf { it.isNotBlank() }
                                    ?: "studentkit_export.${mime.substringAfter('/').substringBefore('+')}"
                                val b64 = dlUrl.substring(dlUrl.indexOf(',') + 1)
                                val saveId = repository.beginFileSave(fileName, mime)
                                repository.appendFileSaveChunk(saveId, b64)
                                scope.launch {
                                    repository.finishFileSave(saveId)?.let(onSavedFile)
                                }
                            } else {
                                onShowMessage("Use the tool download button inside StudentKit")
                            }
                        }

                        webViewClient = OfflineAssetClient(
                            context = ctx,
                            exportsDir = repository.exportsDir,
                            onReady = {
                                evaluateJavascript(
                                    "window.__skpSetDark && window.__skpSetDark(${colors.isDark});",
                                    null
                                )
                                postDelayed({ isLoading = false }, 180)
                            },
                            onLoadError = { err ->
                                loadError = err
                                isLoading = false
                            }
                        )

                        webChromeClient = object : WebChromeClient() {
                            override fun onShowFileChooser(
                                webView: WebView?,
                                filePathCallback: ValueCallback<Array<Uri>>,
                                fileChooserParams: FileChooserParams
                            ): Boolean {
                                val accepts = fileChooserParams.acceptTypes
                                val allowMultiple = fileChooserParams.mode == FileChooserParams.MODE_OPEN_MULTIPLE
                                onLaunchFileChooser(accepts, allowMultiple, filePathCallback)
                                return true
                            }

                            override fun onPermissionRequest(request: PermissionRequest) {
                                onRequestWebPermission(request)
                            }

                            override fun onJsAlert(
                                view: WebView?,
                                url: String?,
                                message: String?,
                                result: JsResult
                            ): Boolean {
                                jsAlertMessage = (message ?: "") to result
                                return true
                            }

                            override fun onJsConfirm(
                                view: WebView?,
                                url: String?,
                                message: String?,
                                result: JsResult
                            ): Boolean {
                                jsConfirmMessage = (message ?: "") to result
                                return true
                            }

                            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                return true
                            }
                        }

                        webViewRef = this
                        webViewHolder(this)
                        loadUrl(targetUrl)
                    }
                },
                update = { wv ->
                    wv.setBackgroundColor(colors.background.toArgb())
                    val currentUrl = wv.url
                    if (currentUrl == null || (!currentUrl.endsWith(routePath) && currentUrl != "about:blank")) {
                        isLoading = true
                        loadError = null
                        wv.loadUrl(targetUrl)
                    }
                }
            )

            // Structured Skeleton Rows overlay while loading (zero circular spinners)
            if (isLoading && loadError == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background)
                        .diaryPaperGrid(colors, showMarginRule = false)
                ) {
                    KitSkeletonRows(rowCount = 5)
                }
            }

            // High-Contrast Error Card with Retry CTA
            val err = loadError
            if (err != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background)
                        .padding(StudentKitTokens.Space.lg),
                    contentAlignment = Alignment.Center
                ) {
                    KitErrorState(
                        title = "Tool failed to initialize",
                        explanation = err,
                        retryLabel = "Retry tool",
                        onRetry = {
                            loadError = null
                            isLoading = true
                            reloadNonce++
                            webViewRef?.loadUrl("${OfflineAssetClient.BASE_URL}$routePath")
                        }
                    )
                }
            }
        }
    }

    // Related Tools ModalBottomSheet (24dp top corners)
    if (showRelatedSheet && tool != null) {
        val related = remember(tool.id) { StudentToolCatalog.relatedFor(tool) }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showRelatedSheet = false },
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
                    .padding(horizontal = StudentKitTokens.Space.md)
                    .padding(bottom = StudentKitTokens.Space.lg),
                verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
            ) {
                Text(
                    text = "Related tools",
                    color = colors.textPrimary,
                    fontSize = StudentKitTokens.Type.title,
                    fontWeight = StudentKitTokens.Type.titleWeight
                )
                related.forEach { rel ->
                    KitCard(
                        onClick = {
                            showRelatedSheet = false
                            onSwitchTool(rel)
                        },
                        contentPadding = StudentKitTokens.Space.md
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
                                    imageVector = rel.icon,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rel.name,
                                    color = colors.textPrimary,
                                    fontSize = StudentKitTokens.Type.body,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = rel.desc,
                                    color = colors.textSecondary,
                                    fontSize = StudentKitTokens.Type.caption,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    jsAlertMessage?.let { (msg, res) ->
        AlertDialog(
            onDismissRequest = {
                res.confirm()
                jsAlertMessage = null
            },
            containerColor = colors.surface,
            title = { Text(tool?.name ?: "Notice", color = colors.textPrimary, fontSize = StudentKitTokens.Type.title) },
            text = { Text(msg, color = colors.textSecondary, fontSize = StudentKitTokens.Type.body) },
            confirmButton = {
                KitButton(text = "OK", onClick = {
                    res.confirm()
                    jsAlertMessage = null
                })
            }
        )
    }

    jsConfirmMessage?.let { (msg, res) ->
        AlertDialog(
            onDismissRequest = {
                res.cancel()
                jsConfirmMessage = null
            },
            containerColor = colors.surface,
            title = { Text(tool?.name ?: "Confirm", color = colors.textPrimary, fontSize = StudentKitTokens.Type.title) },
            text = { Text(msg, color = colors.textSecondary, fontSize = StudentKitTokens.Type.body) },
            confirmButton = {
                KitButton(text = "Confirm", onClick = {
                    res.confirm()
                    jsConfirmMessage = null
                })
            },
            dismissButton = {
                KitButton(text = "Cancel", onClick = {
                    res.cancel()
                    jsConfirmMessage = null
                })
            }
        )
    }
}
