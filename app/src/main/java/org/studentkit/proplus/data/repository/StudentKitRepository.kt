package org.studentkit.proplus.data.repository

import android.content.ContentValues
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.studentkit.proplus.data.model.AssignmentItem
import org.studentkit.proplus.data.model.RecentToolUsage
import org.studentkit.proplus.data.model.SavedExportFile
import org.studentkit.proplus.data.model.SemesterDashboardState
import org.studentkit.proplus.data.model.SemesterGrade
import org.studentkit.proplus.data.model.SubjectAttendance
import org.studentkit.proplus.data.model.ThemePreference
import org.studentkit.proplus.data.model.TimetableSlot
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Single source of truth for StudentKit Pro+ data & exported files.
 * Zero Main-thread Disk/Binder I/O: initialization & writes run on Dispatchers.IO
 * backed by an in-memory ConcurrentHashMap snapshot for instantaneous Compose & JS reads.
 */
class StudentKitRepository(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // In-memory store keyed by raw skp key without prefix (e.g. "pinned", "attendance", "cgpa", "theme")
    private val store = ConcurrentHashMap<String, String>()
    private val inFlightSaves = ConcurrentHashMap<String, InFlightSave>()

    private data class InFlightSave(
        val fileName: String,
        val mimeType: String,
        val tempFile: File,
        val stream: BufferedOutputStream
    )

    private val _initialized = MutableStateFlow(false)
    val initialized: StateFlow<Boolean> = _initialized.asStateFlow()

    private val _theme = MutableStateFlow(ThemePreference.DARK)
    val theme: StateFlow<ThemePreference> = _theme.asStateFlow()

    private val _pinnedIds = MutableStateFlow(listOf("attendance", "cgpa"))
    val pinnedIds: StateFlow<List<String>> = _pinnedIds.asStateFlow()

    private val _recentTools = MutableStateFlow<List<RecentToolUsage>>(emptyList())
    val recentTools: StateFlow<List<RecentToolUsage>> = _recentTools.asStateFlow()

    private val _semesterState = MutableStateFlow(SemesterDashboardState())
    val semesterState: StateFlow<SemesterDashboardState> = _semesterState.asStateFlow()

    private val _exports = MutableStateFlow<List<SavedExportFile>>(emptyList())
    val exports: StateFlow<List<SavedExportFile>> = _exports.asStateFlow()

    private val _lastUpdatedMillis = MutableStateFlow(0L)
    val lastUpdatedMillis: StateFlow<Long> = _lastUpdatedMillis.asStateFlow()

    val exportsDir: File
        get() = File(context.filesDir, "exports").apply { if (!exists()) mkdirs() }

    private fun prefs(): SharedPreferences =
        context.getSharedPreferences("studentkit_skp_store", Context.MODE_PRIVATE)

    fun initializeAsync() {
        scope.launch {
            val sp = prefs()
            val all = sp.all
            for ((k, v) in all) {
                if (k.startsWith(KEY_PREFIX) && v is String) {
                    store[k.removePrefix(KEY_PREFIX)] = v
                }
            }
            if (!store.containsKey("pinned")) {
                store["pinned"] = JSONArray(listOf("attendance", "cgpa")).toString()
            }
            if (!store.containsKey("theme")) {
                store["theme"] = JSONObject.quote("system")
            }
            _lastUpdatedMillis.value = sp.getLong(STAMP_KEY, 0L)
            rebuildDerivedStates()
            refreshExportsInternal()
            _initialized.value = true
        }
    }

    fun getAllStorageAsJsonString(): String {
        val root = JSONObject()
        for ((k, rawJson) in store.entries) {
            try {
                root.put(k, parseJsonValue(rawJson))
            } catch (_: Throwable) {
                // Skip corrupt entry
            }
        }
        return root.toString()
    }

    fun onWebStorageUpdated(key: String, rawJsonValue: String) {
        if (key == "__updatedAt") return
        store[key] = rawJsonValue
        val now = System.currentTimeMillis()
        _lastUpdatedMillis.value = now
        rebuildDerivedStates()
        scope.launch {
            prefs().edit()
                .putString(KEY_PREFIX + key, rawJsonValue)
                .putLong(STAMP_KEY, now)
                .apply()
        }
    }

    fun onWebStorageBulkUpdated(bulkJson: String) {
        scope.launch {
            try {
                val obj = JSONObject(bulkJson)
                val editor = prefs().edit()
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val encoded = encodeJsonValue(obj.get(k))
                    store[k] = encoded
                    editor.putString(KEY_PREFIX + k, encoded)
                }
                val now = System.currentTimeMillis()
                editor.putLong(STAMP_KEY, now).apply()
                _lastUpdatedMillis.value = now
                rebuildDerivedStates()
            } catch (_: Throwable) {
            }
        }
    }

    fun togglePin(toolId: String) {
        val current = _pinnedIds.value.toMutableList()
        if (current.contains(toolId)) current.remove(toolId) else current.add(toolId)
        val encoded = JSONArray(current).toString()
        onWebStorageUpdated("pinned", encoded)
    }

    fun touchRecent(toolId: String) {
        val now = System.currentTimeMillis()
        val updated = (listOf(RecentToolUsage(toolId, now)) +
            _recentTools.value.filterNot { it.id == toolId }).take(12)
        val arr = JSONArray()
        updated.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id)
                put("at", r.atMillis)
            })
        }
        onWebStorageUpdated("recent", arr.toString())
    }

    fun setThemePreference(pref: ThemePreference) {
        _theme.value = pref
        onWebStorageUpdated("theme", JSONObject.quote(pref.storageValue))
    }

    fun exportBackupJson(): String {
        val dataObj = JSONObject(getAllStorageAsJsonString())
        val wrapper = JSONObject()
        wrapper.put("app", "studentkit-pro")
        wrapper.put("exportedAt", System.currentTimeMillis())
        wrapper.put("data", dataObj)
        return wrapper.toString(2)
    }

    suspend fun importBackupJson(rawText: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(rawText)
            val dataObj = if (root.has("data") && root.get("data") is JSONObject) {
                root.getJSONObject("data")
            } else {
                root
            }
            val editor = prefs().edit()
            var count = 0
            val keys = dataObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val rawKey = if (k.startsWith("skp:")) k.removePrefix("skp:") else k
                val encoded = encodeJsonValue(dataObj.get(k))
                store[rawKey] = encoded
                editor.putString(KEY_PREFIX + rawKey, encoded)
                count++
            }
            val now = System.currentTimeMillis()
            editor.putLong(STAMP_KEY, now).apply()
            _lastUpdatedMillis.value = now
            rebuildDerivedStates()
            Result.success(count)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun beginFileSave(fileName: String, mimeType: String): String {
        val safeName = sanitizeFilename(fileName)
        val id = UUID.randomUUID().toString()
        val temp = File(context.cacheDir, "dl_$id.tmp")
        val stream = BufferedOutputStream(FileOutputStream(temp))
        inFlightSaves[id] = InFlightSave(safeName, mimeType, temp, stream)
        return id
    }

    fun appendFileSaveChunk(id: String, base64Chunk: String) {
        val entry = inFlightSaves[id] ?: return
        try {
            val bytes = Base64.decode(base64Chunk, Base64.DEFAULT)
            entry.stream.write(bytes)
        } catch (_: Throwable) {
        }
    }

    suspend fun finishFileSave(id: String): SavedExportFile? = withContext(Dispatchers.IO) {
        val entry = inFlightSaves.remove(id) ?: return@withContext null
        try {
            entry.stream.flush()
            entry.stream.close()
            val target = uniqueExportFile(entry.fileName)
            entry.tempFile.copyTo(target, overwrite = true)
            entry.tempFile.delete()
            copyToPublicDownloads(target, entry.mimeType)
            refreshExportsInternal()
            toSavedExport(target)
        } catch (_: Throwable) {
            entry.tempFile.delete()
            null
        }
    }

    suspend fun registerExternalExportFile(sourceFile: File, desiredName: String, mimeType: String): SavedExportFile? =
        withContext(Dispatchers.IO) {
            if (!sourceFile.exists()) return@withContext null
            val target = uniqueExportFile(sanitizeFilename(desiredName))
            sourceFile.copyTo(target, overwrite = true)
            copyToPublicDownloads(target, mimeType)
            refreshExportsInternal()
            toSavedExport(target)
        }

    suspend fun refreshExports() = withContext(Dispatchers.IO) {
        refreshExportsInternal()
    }

    suspend fun deleteExport(file: SavedExportFile): Boolean = withContext(Dispatchers.IO) {
        val f = File(file.absolutePath)
        val ok = f.exists() && f.delete()
        refreshExportsInternal()
        ok
    }

    private fun refreshExportsInternal() {
        val list = exportsDir.listFiles()
            ?.filter { it.isFile }
            ?.sortedByDescending { it.lastModified() }
            ?.map { toSavedExport(it) }
            ?: emptyList()
        _exports.value = list
    }

    private fun toSavedExport(file: File): SavedExportFile {
        val ext = file.extension.lowercase()
        val mime = when (ext) {
            "pdf" -> "application/pdf"
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            "webp" -> "image/webp"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "zip" -> "application/zip"
            "json" -> "application/json"
            "csv" -> "text/csv"
            "md", "txt" -> "text/plain"
            "html" -> "text/html"
            "mp4" -> "video/mp4"
            "webm" -> "video/webm"
            "m4a" -> "audio/mp4"
            "aac" -> "audio/aac"
            "wav" -> "audio/wav"
            else -> "application/octet-stream"
        }
        return SavedExportFile(
            fileName = file.name,
            absolutePath = file.absolutePath,
            sizeBytes = file.length(),
            lastModifiedMillis = file.lastModified(),
            mimeType = mime
        )
    }

    private fun uniqueExportFile(name: String): File {
        var candidate = File(exportsDir, name)
        if (!candidate.exists()) return candidate
        val dot = name.lastIndexOf('.')
        val stem = if (dot > 0) name.substring(0, dot) else name
        val ext = if (dot > 0) name.substring(dot) else ""
        var i = 1
        while (candidate.exists()) {
            candidate = File(exportsDir, "${stem}_$i$ext")
            i++
        }
        return candidate
    }

    private fun copyToPublicDownloads(file: File, mimeType: String) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, file.name)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/StudentKitPro")
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return
                resolver.openOutputStream(uri)?.use { out ->
                    file.inputStream().use { input -> input.copyTo(out) }
                }
            }
        } catch (_: Throwable) {
            // Internal vault still holds the file safely
        }
    }

    private fun sanitizeFilename(raw: String): String {
        val clean = raw.replace(Regex("[^a-zA-Z0-9._-]"), "_").trim('_')
        return clean.ifEmpty { "studentkit_export_${System.currentTimeMillis()}" }
    }

    private fun rebuildDerivedStates() {
        // Theme
        parseStringOrNull(store["theme"])?.let { s ->
            _theme.value = when (s) {
                "light" -> ThemePreference.LIGHT
                "dark" -> ThemePreference.DARK
                else -> ThemePreference.SYSTEM
            }
        }

        // Pinned
        store["pinned"]?.let { raw ->
            try {
                val arr = JSONArray(raw)
                _pinnedIds.value = List(arr.length()) { arr.getString(it) }
            } catch (_: Throwable) {
            }
        }

        // Recent
        store["recent"]?.let { raw ->
            try {
                val arr = JSONArray(raw)
                val recents = mutableListOf<RecentToolUsage>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    recents.add(RecentToolUsage(o.getString("id"), o.optLong("at", 0L)))
                }
                _recentTools.value = recents
            } catch (_: Throwable) {
            }
        }

        // Attendance
        var attTarget = 75
        val subjects = mutableListOf<SubjectAttendance>()
        store["attendance"]?.let { raw ->
            try {
                val o = JSONObject(raw)
                attTarget = o.optInt("target", 75)
                val arr = o.optJSONArray("subjects") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val s = arr.getJSONObject(i)
                    subjects.add(
                        SubjectAttendance(
                            id = s.optString("id"),
                            name = s.optString("name"),
                            attended = s.optInt("attended"),
                            total = s.optInt("total")
                        )
                    )
                }
            } catch (_: Throwable) {
            }
        }

        // CGPA
        var cgpaScale = 10
        val semesters = mutableListOf<SemesterGrade>()
        store["cgpa"]?.let { raw ->
            try {
                val o = JSONObject(raw)
                cgpaScale = o.optInt("scale", 10)
                val arr = o.optJSONArray("semesters") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val s = arr.getJSONObject(i)
                    semesters.add(
                        SemesterGrade(
                            id = s.optString("id"),
                            name = s.optString("name"),
                            sgpa = s.optDouble("sgpa", 0.0),
                            credits = s.optDouble("credits", 0.0)
                        )
                    )
                }
            } catch (_: Throwable) {
            }
        }

        // Assignments
        val assignments = mutableListOf<AssignmentItem>()
        store["assignments"]?.let { raw ->
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val t = arr.getJSONObject(i)
                    assignments.add(
                        AssignmentItem(
                            id = t.optString("id"),
                            title = t.optString("title"),
                            subject = t.optString("subject"),
                            due = t.optString("due"),
                            done = t.optBoolean("done", false),
                            priority = t.optString("priority", "medium")
                        )
                    )
                }
            } catch (_: Throwable) {
            }
        }

        // Timetable
        val timetable = mutableListOf<TimetableSlot>()
        store["timetable"]?.let { raw ->
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val s = arr.getJSONObject(i)
                    timetable.add(
                        TimetableSlot(
                            id = s.optString("id"),
                            day = s.optInt("day", 0),
                            start = s.optString("start"),
                            end = s.optString("end"),
                            subject = s.optString("subject"),
                            room = s.optString("room")
                        )
                    )
                }
            } catch (_: Throwable) {
            }
        }

        // Pomodoro
        val pomos = mutableListOf<String>()
        store["pomodoro"]?.let { raw ->
            try {
                val o = JSONObject(raw)
                val arr = o.optJSONArray("sessions") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    pomos.add(arr.getString(i))
                }
            } catch (_: Throwable) {
            }
        }

        _semesterState.value = SemesterDashboardState(
            attendanceTarget = attTarget,
            subjects = subjects,
            cgpaScale = cgpaScale,
            semesters = semesters,
            assignments = assignments,
            timetable = timetable,
            pomodoroSessions = pomos
        )
    }

    private fun parseStringOrNull(rawJson: String?): String? {
        if (rawJson == null) return null
        return try {
            val wrapped = JSONObject("{\"v\":$rawJson}")
            wrapped.optString("v")
        } catch (_: Throwable) {
            rawJson.trim('"')
        }
    }

    private fun parseJsonValue(raw: String): Any {
        val wrapped = JSONObject("{\"v\":$raw}")
        return wrapped.get("v")
    }

    private fun encodeJsonValue(value: Any?): String {
        return when (value) {
            null, JSONObject.NULL -> "null"
            is String -> JSONObject.quote(value)
            is Number, is Boolean -> value.toString()
            is JSONObject -> value.toString()
            is JSONArray -> value.toString()
            else -> JSONObject.quote(value.toString())
        }
    }

    companion object {
        private const val KEY_PREFIX = "skp:"
        private const val STAMP_KEY = "skp:__updatedAt"
    }
}
