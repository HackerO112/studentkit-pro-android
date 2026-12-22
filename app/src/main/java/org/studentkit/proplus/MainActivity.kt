package org.studentkit.proplus

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.MediaRecorder
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.webkit.MimeTypeMap
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.studentkit.proplus.data.model.SavedExportFile
import org.studentkit.proplus.data.model.StudentTool
import org.studentkit.proplus.data.model.StudentToolCatalog
import org.studentkit.proplus.data.model.ThemePreference
import org.studentkit.proplus.service.ScreenRecordService
import org.studentkit.proplus.ui.components.KitIconButton
import org.studentkit.proplus.ui.components.KitSnackbarHost
import org.studentkit.proplus.ui.screens.CommandPaletteSheet
import org.studentkit.proplus.ui.screens.FilesScreen
import org.studentkit.proplus.ui.screens.SemesterScreen
import org.studentkit.proplus.ui.screens.SyncSettingsScreen
import org.studentkit.proplus.ui.screens.ToolHostScreen
import org.studentkit.proplus.ui.screens.ToolsHomeScreen
import org.studentkit.proplus.ui.screens.ZiteCloudSyncScreen
import org.studentkit.proplus.ui.theme.LocalStudentKitColors
import org.studentkit.proplus.ui.theme.ResponsiveMetrics
import org.studentkit.proplus.ui.theme.StudentKitBreakpoint
import org.studentkit.proplus.ui.theme.StudentKitTheme
import org.studentkit.proplus.ui.theme.StudentKitTokens
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class MainTab(val label: String, val icon: ImageVector) {
    TOOLS("Tools", Icons.Rounded.Build),
    SEMESTER("Semester", Icons.Rounded.School),
    FILES("Files", Icons.Rounded.Folder),
    SYNC("Sync", Icons.Rounded.CloudSync)
}

class MainActivity : ComponentActivity() {

    private val app by lazy { application as StudentKitApp }
    private val mainHandler = Handler(Looper.getMainLooper())

    private var fileChooserCallback: ValueCallback<Array<Uri>>? = null
    private lateinit var fileChooserLauncher: ActivityResultLauncher<Intent>
    private lateinit var backupSaveLauncher: ActivityResultLauncher<String>
    private lateinit var backupRestoreLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var audioPermLauncher: ActivityResultLauncher<String>
    private lateinit var screenCapLauncher: ActivityResultLauncher<Intent>

    private var activeWebView: WebView? = null
    private var pendingSpeechLang: String? = null
    private var pendingScreenRecordMic: Boolean = false
    private var pendingWebPermRequest: PermissionRequest? = null
    private var pendingNativeAudioRecord: Boolean = false
    private var nativeAudioRecorder: MediaRecorder? = null
    private var nativeAudioOutFile: File? = null
    private var textToSpeech: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var activeSnackbarHost: SnackbarHostState? = null
    private var uiScope: kotlinx.coroutines.CoroutineScope? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        registerLaunchers()
        initTtsIfNeeded()

        ScreenRecordService.onStateChanged = { recording, savedUrl ->
            mainHandler.post {
                val urlArg = if (savedUrl != null) JSONObject.quote(savedUrl) else "null"
                activeWebView?.evaluateJavascript(
                    "window.__skpOnScreenRecState && window.__skpOnScreenRecState($recording, $urlArg);",
                    null
                )
            }
        }

        setContent {
            val repo = app.repository
            val initialized by repo.initialized.collectAsStateWithLifecycle()
            val themePref by repo.theme.collectAsStateWithLifecycle()
            val pinnedIds by repo.pinnedIds.collectAsStateWithLifecycle()
            val recentTools by repo.recentTools.collectAsStateWithLifecycle()
            val semesterState by repo.semesterState.collectAsStateWithLifecycle()
            val exports by repo.exports.collectAsStateWithLifecycle()
            val lastUpdated by repo.lastUpdatedMillis.collectAsStateWithLifecycle()

            var currentTab by rememberSaveable { mutableStateOf(MainTab.TOOLS) }
            var activeToolId by rememberSaveable { mutableStateOf<String?>(null) }
            var viewingSource by rememberSaveable { mutableStateOf(false) }
            var viewingZiteSync by rememberSaveable { mutableStateOf(false) }
            var showCommandPalette by remember { mutableStateOf(false) }

            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            activeSnackbarHost = snackbarHostState
            uiScope = scope

            val showToastMsg: (String) -> Unit = { msg ->
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
                }
            }

            val openSavedFileWithIntent: (SavedExportFile) -> Unit = { saved ->
                openExportedFile(saved, showToastMsg)
            }

            val shareSavedFileWithIntent: (SavedExportFile) -> Unit = { saved ->
                shareExportedFile(saved, showToastMsg)
            }

            val launchBackup = {
                val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                backupSaveLauncher.launch("studentkit-backup-$date.json")
            }

            val launchRestore = {
                backupRestoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            }

            StudentKitTheme(themePreference = themePref) {
                val colors = LocalStudentKitColors.current
                val hostView = LocalView.current
                SideEffect {
                    if (!hostView.isInEditMode) {
                        val ctrl = WindowCompat.getInsetsController(window, hostView)
                        ctrl.isAppearanceLightStatusBars = !colors.isDark
                        ctrl.isAppearanceLightNavigationBars = !colors.isDark
                    }
                }
                val inSubOverlay = activeToolId != null || viewingSource || viewingZiteSync

                BackHandler(enabled = inSubOverlay) {
                    when {
                        viewingZiteSync -> viewingZiteSync = false
                        viewingSource -> viewingSource = false
                        else -> activeToolId = null
                    }
                }

                Scaffold(
                    containerColor = colors.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { KitSnackbarHost(hostState = snackbarHostState) },
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) { _ ->
                    when {
                        viewingZiteSync -> {
                            ZiteCloudSyncScreen(
                                repository = repo,
                                onClose = { viewingZiteSync = false },
                                onShowMessage = showToastMsg
                            )
                        }

                        viewingSource || activeToolId != null -> {
                            val selectedTool = activeToolId?.let { StudentToolCatalog.findById(it) }
                            val routePath = if (viewingSource) "/source" else "/tools/${selectedTool?.id ?: "merge-pdf"}"
                            ToolHostScreen(
                                routePath = routePath,
                                tool = selectedTool,
                                isPinned = selectedTool?.let { pinnedIds.contains(it.id) } ?: false,
                                repository = repo,
                                webViewHolder = { activeWebView = it },
                                onBack = {
                                    viewingSource = false
                                    activeToolId = null
                                },
                                onTogglePin = {
                                    selectedTool?.let {
                                        repo.togglePin(it.id)
                                        val nowPinned = !pinnedIds.contains(it.id)
                                        showToastMsg(if (nowPinned) "Pinned ${it.name}" else "Unpinned ${it.name}")
                                    }
                                },
                                onSwitchTool = { newTool ->
                                    if (newTool.requiresMic) requestAudioPermIfNeeded()
                                    activeToolId = newTool.id
                                },
                                onSavedFile = { saved ->
                                    scope.launch {
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Saved ${saved.fileName}",
                                            actionLabel = "Open",
                                            duration = SnackbarDuration.Long
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            openSavedFileWithIntent(saved)
                                        }
                                    }
                                },
                                onShowMessage = showToastMsg,
                                onLaunchFileChooser = { accept, multi, cb ->
                                    launchSystemFileChooser(accept, multi, cb)
                                },
                                onRequestWebPermission = { req -> handleWebPermissionRequest(req) },
                                onTtsSpeak = { text, rate, pitch -> speakNative(text, rate, pitch) },
                                onTtsStop = { stopNativeTts() },
                                onStartSpeechRec = { lang -> startNativeSpeechRec(lang) },
                                onStopSpeechRec = { stopNativeSpeechRec() },
                                onStartScreenRecord = { mic -> startNativeScreenCapture(mic) },
                                onStopScreenRecord = { stopNativeScreenCapture() },
                                onStartAudioRecord = { startNativeAudioCapture() },
                                onStopAudioRecord = { stopNativeAudioCapture() }
                            )
                        }

                        else -> {
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val metrics = ResponsiveMetrics.fromWidth(maxWidth)
                                val useRail = metrics.breakpoint == StudentKitBreakpoint.EXPANDED

                                Row(modifier = Modifier.fillMaxSize()) {
                                    if (useRail) {
                                        KitNavigationRail(
                                            currentTab = currentTab,
                                            onSelectTab = { currentTab = it }
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                        // Native Top App Bar (Title 20sp Medium + Search Jump + Quick Theme Switch)
                                        MainTopAppBar(
                                            onOpenSearch = { showCommandPalette = true },
                                            onCycleTheme = {
                                                val next = when (themePref) {
                                                    ThemePreference.DARK -> ThemePreference.LIGHT
                                                    ThemePreference.LIGHT -> ThemePreference.SYSTEM
                                                    ThemePreference.SYSTEM -> ThemePreference.DARK
                                                }
                                                repo.setThemePreference(next)
                                                showToastMsg("Theme: ${next.label}")
                                            }
                                        )

                                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                            when (currentTab) {
                                                MainTab.TOOLS -> ToolsHomeScreen(
                                                    initialized = initialized,
                                                    pinnedIds = pinnedIds,
                                                    recentTools = recentTools,
                                                    onOpenTool = { t ->
                                                        if (t.requiresMic) requestAudioPermIfNeeded()
                                                        activeToolId = t.id
                                                    },
                                                    onTogglePin = { id -> repo.togglePin(id) },
                                                    onOpenSemester = { currentTab = MainTab.SEMESTER }
                                                )

                                                MainTab.SEMESTER -> SemesterScreen(
                                                    initialized = initialized,
                                                    state = semesterState,
                                                    onOpenToolById = { id -> activeToolId = id },
                                                    onBackupJson = launchBackup,
                                                    onRestoreJson = launchRestore
                                                )

                                                MainTab.FILES -> FilesScreen(
                                                    exports = exports,
                                                    onOpenToolById = { id -> activeToolId = id },
                                                    onOpenExport = openSavedFileWithIntent,
                                                    onShareExport = shareSavedFileWithIntent,
                                                    onDeleteExport = { item ->
                                                        scope.launch {
                                                            if (repo.deleteExport(item)) {
                                                                showToastMsg("Deleted ${item.fileName}")
                                                            }
                                                        }
                                                    },
                                                    onRefreshExports = {
                                                        scope.launch {
                                                            repo.refreshExports()
                                                            showToastMsg("Refreshed saved files")
                                                        }
                                                    }
                                                )

                                                MainTab.SYNC -> SyncSettingsScreen(
                                                    themePreference = themePref,
                                                    lastUpdatedMillis = lastUpdated,
                                                    onSelectTheme = { repo.setThemePreference(it) },
                                                    onOpenZiteCloudSync = { viewingZiteSync = true },
                                                    onBackupJson = launchBackup,
                                                    onRestoreJson = launchRestore,
                                                    onOpenSourceViewer = { viewingSource = true },
                                                    onShowMessage = showToastMsg
                                                )
                                            }
                                        }

                                        if (!useRail) {
                                            KitBottomNavBar(
                                                currentTab = currentTab,
                                                onSelectTab = { currentTab = it }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showCommandPalette) {
                    CommandPaletteSheet(
                        onDismiss = { showCommandPalette = false },
                        onSelectTool = { t ->
                            if (t.requiresMic) requestAudioPermIfNeeded()
                            activeToolId = t.id
                        }
                    )
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        activeWebView?.onPause()
    }

    override fun onResume() {
        super.onResume()
        activeWebView?.onResume()
    }

    override fun onDestroy() {
        runCatching { nativeAudioRecorder?.release() }
        nativeAudioRecorder = null
        textToSpeech?.shutdown()
        speechRecognizer?.destroy()
        ScreenRecordService.onStateChanged = null
        super.onDestroy()
    }

    private fun registerLaunchers() {
        fileChooserLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val cb = fileChooserCallback
            fileChooserCallback = null
            if (cb == null) return@registerForActivityResult
            if (result.resultCode != RESULT_OK || result.data == null) {
                cb.onReceiveValue(null)
                return@registerForActivityResult
            }
            val data = result.data!!
            val rawUris = mutableListOf<Uri>()
            val clip = data.clipData
            if (clip != null) {
                for (i in 0 until clip.itemCount) {
                    clip.getItemAt(i)?.uri?.let { rawUris.add(it) }
                }
            } else {
                data.data?.let { rawUris.add(it) }
            }
            if (rawUris.isEmpty()) {
                cb.onReceiveValue(null)
                return@registerForActivityResult
            }
            lifecycleScope.launch(Dispatchers.IO) {
                prunePickedCache()
                val materialized = rawUris.mapIndexedNotNull { idx, uri ->
                    copyPickedUriToLocalCache(uri, idx)
                }
                withContext(Dispatchers.Main) {
                    cb.onReceiveValue(if (materialized.isEmpty()) null else materialized.toTypedArray())
                }
            }
        }

        backupSaveLauncher = registerForActivityResult(
            ActivityResultContracts.CreateDocument("application/json")
        ) { uri ->
            if (uri == null) return@registerForActivityResult
            uiScope?.launch(Dispatchers.IO) {
                try {
                    val json = app.repository.exportBackupJson()
                    contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    mainHandler.post {
                        uiScope?.launch {
                            activeSnackbarHost?.showSnackbar("Backup JSON saved")
                        }
                    }
                } catch (_: Throwable) {
                    mainHandler.post {
                        uiScope?.launch {
                            activeSnackbarHost?.showSnackbar("Backup export failed")
                        }
                    }
                }
            }
        }

        backupRestoreLauncher = registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri == null) return@registerForActivityResult
            uiScope?.launch(Dispatchers.IO) {
                try {
                    val raw = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                    val result = app.repository.importBackupJson(raw)
                    val msg = if (result.isSuccess) {
                        "Restored ${result.getOrNull()} StudentKit items"
                    } else {
                        "Not a valid StudentKit backup file"
                    }
                    mainHandler.post {
                        uiScope?.launch { activeSnackbarHost?.showSnackbar(msg) }
                    }
                } catch (_: Throwable) {
                    mainHandler.post {
                        uiScope?.launch { activeSnackbarHost?.showSnackbar("Could not read backup file") }
                    }
                }
            }
        }

        audioPermLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            val lang = pendingSpeechLang
            pendingSpeechLang = null
            if (granted && lang != null) {
                launchRecognizerInternal(lang)
            } else if (!granted && lang != null) {
                emitSpeechCallback("", "", "audio-permission-denied", true)
            }

            val webReq = pendingWebPermRequest
            pendingWebPermRequest = null
            if (webReq != null) {
                if (granted) webReq.grant(webReq.resources) else webReq.deny()
            }

            val wantsAudioRec = pendingNativeAudioRecord
            pendingNativeAudioRecord = false
            if (wantsAudioRec) {
                if (granted) beginNativeAudioRecorderInternal()
                else emitAudioRecCallback(false, null, "Microphone permission denied")
            }
        }

        screenCapLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { res ->
            if (res.resultCode == RESULT_OK && res.data != null) {
                val intent = Intent(this, ScreenRecordService::class.java).apply {
                    action = ScreenRecordService.ACTION_START
                    putExtra(ScreenRecordService.EXTRA_RESULT_CODE, res.resultCode)
                    putExtra(ScreenRecordService.EXTRA_RESULT_DATA, res.data)
                    putExtra(ScreenRecordService.EXTRA_MIC, pendingScreenRecordMic)
                }
                ContextCompat.startForegroundService(this, intent)
            } else {
                activeWebView?.evaluateJavascript(
                    "window.__skpOnScreenRecState && window.__skpOnScreenRecState(false, null);",
                    null
                )
            }
        }
    }

    private fun launchSystemFileChooser(
        acceptTypes: Array<String>,
        allowMultiple: Boolean,
        callback: ValueCallback<Array<Uri>>
    ) {
        fileChooserCallback?.onReceiveValue(null)
        fileChooserCallback = callback
        val mimeTypes = acceptTypes
            .flatMap { it.split(',') }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toTypedArray()
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, allowMultiple)
            if (mimeTypes.size == 1 && mimeTypes[0].contains('/') && !mimeTypes[0].startsWith(".")) {
                type = mimeTypes[0]
            } else {
                type = "*/*"
                if (mimeTypes.isNotEmpty()) {
                    val mapped = mimeTypes.mapNotNull { t ->
                        when {
                            t.startsWith(".") && t.equals(".pdf", true) -> "application/pdf"
                            t.startsWith(".") && t.equals(".docx", true) -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                            t.startsWith(".") && (t.equals(".png", true) || t.equals(".jpg", true) || t.equals(".jpeg", true) || t.equals(".webp", true) || t.equals(".gif", true) || t.equals(".heic", true) || t.equals(".heif", true)) -> "image/*"
                            t.startsWith(".") && t.equals(".svg", true) -> "image/svg+xml"
                            t.startsWith(".") && t.equals(".csv", true) -> "text/csv"
                            t.startsWith(".") && t.equals(".json", true) -> "application/json"
                            t.startsWith(".") && (t.equals(".txt", true) || t.equals(".md", true)) -> "text/plain"
                            t.contains('/') -> t
                            else -> null
                        }
                    }.distinct().toTypedArray()
                    if (mapped.isNotEmpty()) {
                        putExtra(Intent.EXTRA_MIME_TYPES, mapped)
                    }
                }
            }
        }
        try {
            fileChooserLauncher.launch(intent)
        } catch (_: Throwable) {
            fileChooserCallback = null
            callback.onReceiveValue(null)
        }
    }

    private fun prunePickedCache() {
        val dir = File(cacheDir, "picked")
        if (!dir.exists()) return
        val cutoff = System.currentTimeMillis() - 12L * 3600L * 1000L
        dir.listFiles()?.forEach { f ->
            if (f.isFile && f.lastModified() < cutoff) {
                runCatching { f.delete() }
            }
        }
    }

    /**
     * Copies an external content:// picker URI into app cache and exposes it through FileProvider.
     * Android 14-16 Photo Picker / DocumentsUI URIs often fail seekable File / createObjectURL()
     * reads inside WebView; local disk-backed FileProvider URIs guarantee reliable MIME + byte access.
     */
    private fun copyPickedUriToLocalCache(uri: Uri, index: Int): Uri? {
        return try {
            val dir = File(cacheDir, "picked").apply { mkdirs() }
            var displayName: String? = null
            runCatching {
                contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val col = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (col >= 0) displayName = c.getString(col)
                    }
                }
            }
            val mime = runCatching { contentResolver.getType(uri) }.getOrNull()
            val extFromName = displayName?.substringAfterLast('.', "")?.lowercase(Locale.US)?.takeIf {
                it.matches(Regex("[a-z0-9]{1,8}"))
            }
            val extFromMime = mime?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
                ?: when (mime) {
                    "image/jpeg" -> "jpg"
                    "image/png" -> "png"
                    "image/webp" -> "webp"
                    "image/gif" -> "gif"
                    "application/pdf" -> "pdf"
                    else -> null
                }
            val baseRaw = displayName?.substringBeforeLast('.')?.takeIf { it.isNotBlank() } ?: "picked"
            val safeBase = baseRaw.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(40).ifBlank { "picked" }
            val ext = extFromName ?: extFromMime ?: "bin"
            val isHeic = ext.equals("heic", true) || ext.equals("heif", true) ||
                mime.equals("image/heic", true) || mime.equals("image/heif", true)
            if (isHeic) {
                val bmp = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val src = ImageDecoder.createSource(contentResolver, uri)
                        ImageDecoder.decodeBitmap(src)
                    } else {
                        contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                    }
                }.getOrNull()
                if (bmp != null) {
                    val jpgDest = File(dir, "${System.currentTimeMillis()}_${index}_${safeBase}.jpg")
                    jpgDest.outputStream().use { out ->
                        bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
                    }
                    bmp.recycle()
                    if (jpgDest.exists() && jpgDest.length() > 0L) {
                        return FileProvider.getUriForFile(this, "${packageName}.fileprovider", jpgDest)
                    }
                }
            }
            val dest = File(dir, "${System.currentTimeMillis()}_${index}_${safeBase}.$ext")
            contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { out ->
                    input.copyTo(out, 65536)
                }
            } ?: return uri
            if (!dest.exists() || dest.length() <= 0L) {
                runCatching { dest.delete() }
                return uri
            }
            FileProvider.getUriForFile(this, "${packageName}.fileprovider", dest)
        } catch (_: Throwable) {
            uri
        }
    }

    private fun openExportedFile(item: SavedExportFile, onError: (String) -> Unit) {
        val f = File(item.absolutePath)
        if (!f.exists()) {
            onError("File not found")
            return
        }
        try {
            val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", f)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, item.mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Open ${item.fileName}"))
        } catch (_: ActivityNotFoundException) {
            shareExportedFile(item, onError)
        } catch (_: Throwable) {
            onError("Unable to open file")
        }
    }

    private fun shareExportedFile(item: SavedExportFile, onError: (String) -> Unit) {
        val f = File(item.absolutePath)
        if (!f.exists()) {
            onError("File not found")
            return
        }
        try {
            val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", f)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = item.mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Share ${item.fileName}"))
        } catch (_: Throwable) {
            onError("Unable to share file")
        }
    }

    private fun initTtsIfNeeded() {
        textToSpeech = TextToSpeech(applicationContext) { _ -> }
    }

    private fun speakNative(text: String, rate: Float, pitch: Float) {
        textToSpeech?.apply {
            setSpeechRate(rate.coerceIn(0.4f, 2.5f))
            setPitch(pitch.coerceIn(0.4f, 2.0f))
            speak(text, TextToSpeech.QUEUE_FLUSH, null, "skp_tts")
        }
    }

    private fun stopNativeTts() {
        textToSpeech?.stop()
    }

    private fun requestAudioPermIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun startNativeSpeechRec(lang: String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            pendingSpeechLang = lang
            audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        launchRecognizerInternal(lang)
    }

    private fun launchRecognizerInternal(lang: String) {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            emitSpeechCallback("", "", "Speech recognition unavailable on device", true)
            return
        }
        speechRecognizer?.destroy()
        val recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                emitSpeechCallback("", "", "Speech code $error", true)
            }
            override fun onResults(results: Bundle?) {
                val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val txt = list?.firstOrNull().orEmpty()
                emitSpeechCallback(txt, "", "", true)
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val list = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val txt = list?.firstOrNull().orEmpty()
                if (txt.isNotEmpty()) emitSpeechCallback("", txt, "", false)
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        speechRecognizer = recognizer
        recognizer.startListening(intent)
    }

    private fun stopNativeSpeechRec() {
        speechRecognizer?.stopListening()
    }

    private fun emitSpeechCallback(finalTxt: String, interimTxt: String, err: String, ended: Boolean) {
        val fQ = JSONObject.quote(finalTxt)
        val iQ = JSONObject.quote(interimTxt)
        val eQ = JSONObject.quote(err)
        mainHandler.post {
            activeWebView?.evaluateJavascript(
                "window.__skpOnSpeechResult && window.__skpOnSpeechResult($fQ, $iQ, $eQ, $ended);",
                null
            )
        }
    }

    private fun startNativeScreenCapture(includeMic: Boolean) {
        pendingScreenRecordMic = includeMic
        if (includeMic) requestAudioPermIfNeeded()
        val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        screenCapLauncher.launch(mgr.createScreenCaptureIntent())
    }

    private fun stopNativeScreenCapture() {
        val intent = Intent(this, ScreenRecordService::class.java).apply {
            action = ScreenRecordService.ACTION_STOP
        }
        startService(intent)
    }

    private fun handleWebPermissionRequest(request: PermissionRequest) {
        val resources = request.resources ?: emptyArray()
        if (resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                request.grant(resources)
            } else {
                pendingWebPermRequest?.deny()
                pendingWebPermRequest = request
                audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        } else {
            request.grant(resources)
        }
    }

    private fun startNativeAudioCapture() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            pendingNativeAudioRecord = true
            audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        beginNativeAudioRecorderInternal()
    }

    private fun beginNativeAudioRecorderInternal() {
        runCatching { nativeAudioRecorder?.release() }
        nativeAudioRecorder = null
        try {
            val tmp = File(cacheDir, "voice_${System.currentTimeMillis()}.m4a")
            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            rec.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(tmp.absolutePath)
                prepare()
                start()
            }
            nativeAudioRecorder = rec
            nativeAudioOutFile = tmp
            emitAudioRecCallback(true, null, null)
        } catch (t: Throwable) {
            runCatching { nativeAudioRecorder?.release() }
            nativeAudioRecorder = null
            emitAudioRecCallback(false, null, t.message ?: "Unable to record audio")
        }
    }

    private fun stopNativeAudioCapture() {
        val rec = nativeAudioRecorder
        val srcFile = nativeAudioOutFile
        nativeAudioRecorder = null
        nativeAudioOutFile = null
        if (rec == null) {
            emitAudioRecCallback(false, null, null)
            return
        }
        runCatching { rec.stop() }
        runCatching { rec.release() }
        if (srcFile == null || !srcFile.exists() || srcFile.length() <= 0L) {
            emitAudioRecCallback(false, null, "No audio captured")
            return
        }
        lifecycleScope.launch(Dispatchers.IO) {
            val name = "voice_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.m4a"
            val saved = app.repository.registerExternalExportFile(srcFile, name, "audio/mp4")
            runCatching { srcFile.delete() }
            val savedUrl = saved?.let { "${org.studentkit.proplus.engine.OfflineAssetClient.BASE_URL}/saved/${it.fileName}" }
            withContext(Dispatchers.Main) {
                emitAudioRecCallback(false, savedUrl, if (savedUrl == null) "Could not save audio" else null)
                if (saved != null) {
                    uiScope?.launch {
                        val res = activeSnackbarHost?.showSnackbar(
                            message = "Saved ${saved.fileName}",
                            actionLabel = "Open",
                            duration = SnackbarDuration.Long
                        )
                        if (res == SnackbarResult.ActionPerformed) {
                            openExportedFile(saved) {}
                        }
                    }
                }
            }
        }
    }

    private fun emitAudioRecCallback(recording: Boolean, savedUrl: String?, error: String?) {
        val uArg = if (savedUrl != null) JSONObject.quote(savedUrl) else "null"
        val eArg = if (error != null) JSONObject.quote(error) else "null"
        mainHandler.post {
            activeWebView?.evaluateJavascript(
                "window.__skpOnAudioRecState && window.__skpOnAudioRecState($recording, $uArg, $eArg);",
                null
            )
        }
    }
}

@Composable
private fun MainTopAppBar(
    onOpenSearch: () -> Unit,
    onCycleTheme: () -> Unit
) {
    val colors = LocalStudentKitColors.current
    Column(modifier = Modifier.fillMaxWidth().background(colors.surface)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StudentKitTokens.Space.md, vertical = StudentKitTokens.Space.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
            ) {
                Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(StudentKitTokens.Radius.button))
                            .background(colors.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "S",
                            color = colors.onPrimary,
                            fontSize = StudentKitTokens.Type.title,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(12.dp)
                            .clip(RoundedCornerShape(StudentKitTokens.Space.xs))
                            .background(colors.highlighter)
                            .border(1.5.dp, colors.surface, RoundedCornerShape(StudentKitTokens.Space.xs))
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "StudentKit",
                        color = colors.textPrimary,
                        fontSize = StudentKitTokens.Type.title,
                        fontWeight = StudentKitTokens.Type.titleWeight,
                        maxLines = 1
                    )
                    Text(
                        text = " Pro+",
                        color = colors.primary,
                        fontSize = StudentKitTokens.Type.title,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xs)) {
                KitIconButton(
                    icon = Icons.Rounded.Search,
                    contentDescription = "Quick jump tool",
                    onClick = onOpenSearch
                )
                KitIconButton(
                    icon = Icons.Rounded.Contrast,
                    contentDescription = "Switch theme",
                    onClick = onCycleTheme
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.divider)
        )
    }
}

@Composable
private fun KitBottomNavBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val colors = LocalStudentKitColors.current
    Column(modifier = Modifier.fillMaxWidth().background(colors.surface)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.divider)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StudentKitTokens.Space.xs, vertical = StudentKitTokens.Space.xxs),
            horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.xxs)
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val shape = RoundedCornerShape(StudentKitTokens.Radius.button)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(shape)
                        .background(if (selected) colors.secondaryContainer else colors.surface)
                        .border(
                            width = 1.dp,
                            color = if (selected) colors.primary else colors.surface,
                            shape = shape
                        )
                        .clickable(role = Role.Tab) { onSelectTab(tab) }
                        .padding(vertical = StudentKitTokens.Space.xxs),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) colors.primary else colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xxs))
                    Text(
                        text = tab.label,
                        color = if (selected) colors.onSecondaryContainer else colors.textSecondary,
                        fontSize = StudentKitTokens.Type.caption,
                        fontWeight = StudentKitTokens.Type.labelWeight,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun KitNavigationRail(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val colors = LocalStudentKitColors.current
    Row(modifier = Modifier.fillMaxHeight().background(colors.surface)) {
        Column(
            modifier = Modifier
                .width(88.dp)
                .fillMaxHeight()
                .padding(vertical = StudentKitTokens.Space.md, horizontal = StudentKitTokens.Space.xs),
            verticalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val shape = RoundedCornerShape(StudentKitTokens.Radius.button)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clip(shape)
                        .background(if (selected) colors.secondaryContainer else colors.surface)
                        .border(
                            width = 1.dp,
                            color = if (selected) colors.primary else colors.divider,
                            shape = shape
                        )
                        .clickable(role = Role.Tab) { onSelectTab(tab) }
                        .padding(StudentKitTokens.Space.xs),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) colors.primary else colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(StudentKitTokens.Space.xxs))
                    Text(
                        text = tab.label,
                        color = if (selected) colors.onSecondaryContainer else colors.textSecondary,
                        fontSize = StudentKitTokens.Type.caption,
                        fontWeight = StudentKitTokens.Type.labelWeight
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(colors.divider)
        )
    }
}
