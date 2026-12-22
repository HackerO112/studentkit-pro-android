package org.studentkit.proplus.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.launch
import org.studentkit.proplus.data.repository.StudentKitRepository
import org.studentkit.proplus.ui.components.KitButton
import org.studentkit.proplus.ui.components.KitButtonVariant
import org.studentkit.proplus.ui.components.KitErrorState
import org.studentkit.proplus.ui.components.KitIconButton
import org.studentkit.proplus.ui.components.KitSkeletonRows
import org.studentkit.proplus.ui.theme.LocalStudentKitColors
import org.studentkit.proplus.ui.theme.StudentKitTokens

/**
 * Integrated Zite Cloud Sync screen targeting https://student-kit-proplus.zite.so
 * so authenticated users can pull/push study data (skp:*) bidirectionally.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ZiteCloudSyncScreen(
    repository: StudentKitRepository,
    onClose: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalStudentKitColors.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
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
                onClick = onClose
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Zite Cloud Sync",
                    color = colors.textPrimary,
                    fontSize = StudentKitTokens.Type.title,
                    fontWeight = StudentKitTokens.Type.titleWeight
                )
                Text(
                    text = "student-kit-proplus.zite.so",
                    color = colors.textSecondary,
                    fontSize = StudentKitTokens.Type.caption
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.elevated)
                .padding(horizontal = StudentKitTokens.Space.md, vertical = StudentKitTokens.Space.xs),
            horizontalArrangement = Arrangement.spacedBy(StudentKitTokens.Space.sm)
        ) {
            KitButton(
                text = "Pull to Phone",
                leadingIcon = Icons.Rounded.CloudDownload,
                onClick = {
                    val wv = webViewRef ?: return@KitButton
                    val js = """
                        (function() {
                          var out = {};
                          for (var i = 0; i < localStorage.length; i++) {
                            var k = localStorage.key(i);
                            if (k && k.indexOf('skp:') === 0 && k.indexOf('skp:__') !== 0) {
                              try { out[k.slice(4)] = JSON.parse(localStorage.getItem(k)); } catch (e) {}
                            }
                          }
                          return JSON.stringify({ data: out });
                        })();
                    """.trimIndent()
                    wv.evaluateJavascript(js) { rawResult ->
                        scope.launch {
                            try {
                                val unwrapped = unwrapJsString(rawResult)
                                val res = repository.importBackupJson(unwrapped)
                                if (res.isSuccess) {
                                    onShowMessage("Synced ${res.getOrNull()} records from Zite to device")
                                } else {
                                    onShowMessage("No cloud data found yet — sign in below first")
                                }
                            } catch (_: Throwable) {
                                onShowMessage("Sign in on Zite below first to pull cloud data")
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            )
            KitButton(
                text = "Push to Zite",
                leadingIcon = Icons.Rounded.CloudUpload,
                variant = KitButtonVariant.PRIMARY,
                onClick = {
                    val wv = webViewRef ?: return@KitButton
                    val payload = repository.getAllStorageAsJsonString()
                    val quotedPayload = org.json.JSONObject.quote(payload)
                    val js = """
                        (function() {
                          try {
                            var obj = JSON.parse($quotedPayload);
                            Object.keys(obj).forEach(function(k) {
                              localStorage.setItem('skp:' + k, JSON.stringify(obj[k]));
                            });
                            localStorage.setItem('skp:__updatedAt', String(Date.now()));
                            window.location.reload();
                            return 'ok';
                          } catch (e) { return 'err:' + e; }
                        })();
                    """.trimIndent()
                    wv.evaluateJavascript(js) {
                        onShowMessage("Pushed device data to Zite cloud session")
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(colors.background.toArgb())
                        CookieManager.getInstance().setAcceptCookie(true)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            javaScriptCanOpenWindowsAutomatically = true
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    loadError = error?.description?.toString() ?: "Internet connection required for Zite Cloud Sync"
                                    isLoading = false
                                }
                            }
                        }
                        webViewRef = this
                        loadUrl("https://student-kit-proplus.zite.so/semester")
                    }
                }
            )

            if (isLoading && loadError == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background)
                ) {
                    KitSkeletonRows(rowCount = 4)
                }
            }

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
                        title = "Zite Cloud unreachable",
                        explanation = "$err. Offline tools continue working normally.",
                        retryLabel = "Retry connection",
                        onRetry = {
                            loadError = null
                            isLoading = true
                            webViewRef?.loadUrl("https://student-kit-proplus.zite.so/semester")
                        }
                    )
                }
            }
        }
    }
}

private fun unwrapJsString(raw: String?): String {
    if (raw == null || raw == "null") return "{}"
    return try {
        org.json.JSONObject("{\"v\":$raw}").getString("v")
    } catch (_: Throwable) {
        raw
    }
}
