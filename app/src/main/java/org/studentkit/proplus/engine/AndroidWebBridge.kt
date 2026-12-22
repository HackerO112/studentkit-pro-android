package org.studentkit.proplus.engine

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.studentkit.proplus.data.model.SavedExportFile
import org.studentkit.proplus.data.repository.StudentKitRepository

/**
 * Thread-safe JS <-> Native Android bridge for StudentKit Pro+.
 * - Uses chunked streaming for downloads so large PDFs never exhaust Binder or 3GB RAM.
 * - Offloads disk I/O to Dispatchers.IO.
 * - Dispatches Print/TTS/Speech/Toast UI work cleanly onto Main looper.
 */
class AndroidWebBridge(
    private val context: Context,
    private val repo: StudentKitRepository,
    private val webViewProvider: () -> WebView?,
    private val onSavedFile: (SavedExportFile) -> Unit,
    private val onStatusToast: (String) -> Unit,
    private val onToolMountedCallback: (String) -> Unit,
    private val onTtsSpeak: (text: String, rate: Float, pitch: Float) -> Unit,
    private val onTtsStop: () -> Unit,
    private val onStartSpeechRecognition: (lang: String) -> Unit,
    private val onStopSpeechRecognition: () -> Unit,
    private val onStartScreenRecord: (includeMic: Boolean) -> Unit,
    private val onStopScreenRecord: () -> Unit,
    private val onStartAudioRecord: () -> Unit,
    private val onStopAudioRecord: () -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var activePrintWebView: WebView? = null

    @JavascriptInterface
    fun getAllStorageJson(): String {
        return repo.getAllStorageAsJsonString()
    }

    @JavascriptInterface
    fun onStorageUpdated(key: String, rawJsonValue: String) {
        repo.onWebStorageUpdated(key, rawJsonValue)
    }

    @JavascriptInterface
    fun onStorageBulkUpdated(bulkJson: String) {
        repo.onWebStorageBulkUpdated(bulkJson)
    }

    @JavascriptInterface
    fun onToolMounted(toolId: String) {
        repo.touchRecent(toolId)
        mainHandler.post { onToolMountedCallback(toolId) }
    }

    @JavascriptInterface
    fun beginSave(fileName: String, mimeType: String): String {
        return repo.beginFileSave(fileName, mimeType)
    }

    @JavascriptInterface
    fun appendSaveChunk(saveId: String, base64Chunk: String) {
        repo.appendFileSaveChunk(saveId, base64Chunk)
    }

    @JavascriptInterface
    fun finishSave(saveId: String) {
        scope.launch {
            val saved = repo.finishFileSave(saveId)
            if (saved != null) {
                mainHandler.post { onSavedFile(saved) }
            } else {
                mainHandler.post { onStatusToast("Could not save file") }
            }
        }
    }

    @JavascriptInterface
    fun copyToClipboard(text: String) {
        mainHandler.post {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("StudentKit Pro+", text))
        }
    }

    @JavascriptInterface
    fun printCurrentPage(jobTitle: String) {
        mainHandler.post {
            val wv = webViewProvider() ?: return@post
            val pm = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            val title = jobTitle.ifBlank { "StudentKit Pro+" }
            val adapter = wv.createPrintDocumentAdapter(title)
            pm.print(title, adapter, PrintAttributes.Builder().build())
        }
    }

    @JavascriptInterface
    fun printHtml(html: String, jobTitle: String) {
        mainHandler.post {
            val wrappedHtml = if (html.contains("<html", ignoreCase = true)) html else {
                "<!doctype html><html><head><meta charset=\"utf-8\"/><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"/></head><body>$html</body></html>"
            }
            val printView = WebView(context).apply {
                settings.javaScriptEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
            }
            activePrintWebView = printView
            printView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    val pm = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                    val title = jobTitle.ifBlank { "StudentKit Document" }
                    val adapter = printView.createPrintDocumentAdapter(title)
                    pm.print(title, adapter, PrintAttributes.Builder().build())
                    activePrintWebView = null
                }
            }
            printView.loadDataWithBaseURL(OfflineAssetClient.BASE_URL, wrappedHtml, "text/html", "UTF-8", null)
        }
    }

    @JavascriptInterface
    fun ttsSpeak(text: String, rate: Float, pitch: Float) {
        mainHandler.post { onTtsSpeak(text, rate, pitch) }
    }

    @JavascriptInterface
    fun ttsStop() {
        mainHandler.post { onTtsStop() }
    }

    @JavascriptInterface
    fun startSpeechRecognition(lang: String) {
        mainHandler.post { onStartSpeechRecognition(lang) }
    }

    @JavascriptInterface
    fun stopSpeechRecognition() {
        mainHandler.post { onStopSpeechRecognition() }
    }

    @JavascriptInterface
    fun startNativeScreenRecord(includeMic: Boolean) {
        mainHandler.post { onStartScreenRecord(includeMic) }
    }

    @JavascriptInterface
    fun stopNativeScreenRecord() {
        mainHandler.post { onStopScreenRecord() }
    }

    @JavascriptInterface
    fun startNativeAudioRecord() {
        mainHandler.post { onStartAudioRecord() }
    }

    @JavascriptInterface
    fun stopNativeAudioRecord() {
        mainHandler.post { onStopAudioRecord() }
    }
}
