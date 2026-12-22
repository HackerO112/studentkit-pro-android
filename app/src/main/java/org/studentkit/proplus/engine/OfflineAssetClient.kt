package org.studentkit.proplus.engine

import android.content.Context
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.File
import java.io.FileInputStream

/**
 * Serves the bundled offline StudentKit Pro+ web application from APK assets
 * over `https://studentkit.local/` so WebCrypto AES-256, ES modules, and
 * PDF.js `.mjs` workers run inside a secure context with zero network dependency.
 */
class OfflineAssetClient(
    private val context: Context,
    private val exportsDir: File,
    private val onReady: () -> Unit,
    private val onLoadError: (String) -> Unit
) : WebViewClient() {

    companion object {
        const val APP_HOST = "studentkit.local"
        const val BASE_URL = "https://$APP_HOST"
    }

    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
        val uri: Uri = request.url
        if (uri.host != APP_HOST) {
            return null // Allow external API Tester & Zite Cloud Sync requests through normally
        }

        val rawPath = (uri.path ?: "/").trimStart('/')
        if (rawPath.startsWith("saved/")) {
            val filename = rawPath.removePrefix("saved/").substringAfterLast('/')
            val file = File(exportsDir, filename)
            if (file.exists() && file.canonicalPath.startsWith(exportsDir.canonicalPath)) {
                return WebResourceResponse(
                    mimeTypeFor(filename),
                    "UTF-8",
                    200,
                    "OK",
                    corsHeaders(),
                    FileInputStream(file)
                )
            }
        }

        val assetPath = resolveAssetPath(rawPath)
        return try {
            val input = context.assets.open("webapp/$assetPath")
            WebResourceResponse(
                mimeTypeFor(assetPath),
                "UTF-8",
                200,
                "OK",
                corsHeaders(),
                input
            )
        } catch (_: Throwable) {
            null
        }
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        onReady()
    }

    override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: android.webkit.WebResourceError?
    ) {
        super.onReceivedError(view, request, error)
        if (request?.isForMainFrame == true) {
            onLoadError(error?.description?.toString() ?: "Unable to open tool offline")
        }
    }

    private fun resolveAssetPath(rawPath: String): String {
        if (rawPath.isEmpty()) return "index.html"
        if (rawPath.startsWith("assets/")) return rawPath
        return try {
            context.assets.open("webapp/$rawPath").close()
            rawPath
        } catch (_: Throwable) {
            "index.html" // SPA client-side route fallback
        }
    }

    private fun mimeTypeFor(name: String): String {
        val ext = name.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "html" -> "text/html"
            "js", "mjs" -> "application/javascript"
            "css" -> "text/css"
            "json" -> "application/json"
            "svg" -> "image/svg+xml"
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            "webp" -> "image/webp"
            "wasm" -> "application/wasm"
            "mp4" -> "video/mp4"
            "webm" -> "video/webm"
            "m4a" -> "audio/mp4"
            "aac" -> "audio/aac"
            "wav" -> "audio/wav"
            else -> "application/octet-stream"
        }
    }

    private fun corsHeaders(): Map<String, String> = mapOf(
        "Access-Control-Allow-Origin" to "*",
        "Cross-Origin-Resource-Policy" to "cross-origin"
    )
}
