package org.studentkit.proplus.service

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.studentkit.proplus.R
import org.studentkit.proplus.StudentKitApp
import java.io.File

/**
 * Active-only screen recording service using MediaProjection.
 * Runs ONLY during an explicit recording session and stops itself immediately on Stop
 * so idle background CPU remains strictly 0%.
 */
class ScreenRecordService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var mediaRecorder: MediaRecorder? = null
    private var outputFile: File? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopRecordingAndFinish()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
                @Suppress("DEPRECATION")
                val data = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
                } else {
                    intent.getParcelableExtra(EXTRA_RESULT_DATA)
                }
                val includeMic = intent.getBooleanExtra(EXTRA_MIC, false)
                if (resultCode == Activity.RESULT_OK && data != null) {
                    startRecording(resultCode, data, includeMic)
                } else {
                    notifyState(false, null)
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun startRecording(resultCode: Int, data: Intent, includeMic: Boolean) {
        ensureNotificationChannel()
        val notif = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else {
            startForeground(NOTIF_ID, notif)
        }

        try {
            val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            val projection = mgr.getMediaProjection(resultCode, data) ?: run {
                stopSelf()
                return
            }
            mediaProjection = projection
            projection.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() {
                    stopRecordingAndFinish()
                }
            }, null)

            val metrics = resources.displayMetrics
            // Cap resolution to 720p portrait/landscape even alignment for PowerVR / Unisoc T603
            val width = 720
            val rawHeight = (metrics.heightPixels * 720f / metrics.widthPixels.coerceAtLeast(1)).toInt()
            val height = (rawHeight and 1.inv()).coerceIn(640, 1600)

            val file = File(cacheDir, "screen_rec_${System.currentTimeMillis()}.mp4")
            outputFile = file

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                if (includeMic) {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                }
                setVideoSource(MediaRecorder.VideoSource.SURFACE)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setVideoEncoder(MediaRecorder.VideoEncoder.H264)
                if (includeMic) {
                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                    setAudioEncodingBitRate(96_000)
                    setAudioSamplingRate(44_100)
                }
                setVideoSize(width, height)
                setVideoFrameRate(30)
                setVideoEncodingBitRate(3_000_000)
                setOutputFile(file.absolutePath)
                prepare()
            }
            mediaRecorder = recorder

            virtualDisplay = projection.createVirtualDisplay(
                "StudentKitScreenRec",
                width,
                height,
                metrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                recorder.surface,
                null,
                null
            )
            recorder.start()
            notifyState(true, null)
        } catch (_: Throwable) {
            notifyState(false, null)
            releaseResources()
            stopSelf()
        }
    }

    private fun stopRecordingAndFinish() {
        val temp = outputFile
        outputFile = null
        try {
            mediaRecorder?.stop()
        } catch (_: Throwable) {
        }
        releaseResources()

        if (temp != null && temp.exists() && temp.length() > 0) {
            val app = application as? StudentKitApp
            scope.launch {
                val saved = app?.repository?.registerExternalExportFile(
                    temp,
                    "screen_recording_${System.currentTimeMillis()}.mp4",
                    "video/mp4"
                )
                temp.delete()
                val url = saved?.let { "https://studentkit.local/saved/${it.fileName}" }
                notifyState(false, url)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        } else {
            temp?.delete()
            notifyState(false, null)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun releaseResources() {
        try { virtualDisplay?.release() } catch (_: Throwable) {}
        try { mediaRecorder?.reset() } catch (_: Throwable) {}
        try { mediaRecorder?.release() } catch (_: Throwable) {}
        try { mediaProjection?.stop() } catch (_: Throwable) {}
        virtualDisplay = null
        mediaRecorder = null
        mediaProjection = null
    }

    private fun notifyState(recording: Boolean, savedUrl: String?) {
        onStateChanged?.invoke(recording, savedUrl)
    }

    private fun ensureNotificationChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.screen_record_channel),
            NotificationManager.IMPORTANCE_LOW
        )
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val builder = Notification.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.screen_record_notif_title))
            .setContentText(getString(R.string.screen_record_notif_text))
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
        return builder.build()
    }

    override fun onDestroy() {
        releaseResources()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "org.studentkit.proplus.START_REC"
        const val ACTION_STOP = "org.studentkit.proplus.STOP_REC"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        const val EXTRA_MIC = "include_mic"
        private const val CHANNEL_ID = "studentkit_screen_rec"
        private const val NOTIF_ID = 4102

        @Volatile
        var onStateChanged: ((Boolean, String?) -> Unit)? = null
    }
}
