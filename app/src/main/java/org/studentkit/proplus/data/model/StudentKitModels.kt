package org.studentkit.proplus.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Approval
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BorderAll
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CallMerge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DataArray
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.FindReplace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FormatAlignLeft
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Http
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Monitor
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.TextFormat
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Transform
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

enum class ThemePreference(val storageValue: String, val label: String) {
    SYSTEM("system", "System"),
    DARK("dark", "Dark"),
    LIGHT("light", "Light")
}

enum class ToolCategory(val title: String) {
    ALL("All"),
    PDF("PDF"),
    DOCUMENTS("Documents"),
    PRACTICAL("Practical File"),
    STUDY("Study"),
    MATH("Math"),
    IMAGES("Images"),
    CODE("Code"),
    TEXT("Text")
}

@Immutable
data class StudentTool(
    val id: String,
    val name: String,
    val desc: String,
    val category: ToolCategory,
    val icon: ImageVector,
    val keywords: String = "",
    val requiresMic: Boolean = false
)

@Immutable
data class RecentToolUsage(
    val id: String,
    val atMillis: Long
)

@Immutable
data class SubjectAttendance(
    val id: String,
    val name: String,
    val attended: Int,
    val total: Int
)

@Immutable
data class SemesterGrade(
    val id: String,
    val name: String,
    val sgpa: Double,
    val credits: Double
)

@Immutable
data class AssignmentItem(
    val id: String,
    val title: String,
    val subject: String,
    val due: String,
    val done: Boolean,
    val priority: String
)

@Immutable
data class TimetableSlot(
    val id: String,
    val day: Int,
    val start: String,
    val end: String,
    val subject: String,
    val room: String
)

@Immutable
data class SemesterDashboardState(
    val attendanceTarget: Int = 75,
    val subjects: List<SubjectAttendance> = emptyList(),
    val cgpaScale: Int = 10,
    val semesters: List<SemesterGrade> = emptyList(),
    val assignments: List<AssignmentItem> = emptyList(),
    val timetable: List<TimetableSlot> = emptyList(),
    val pomodoroSessions: List<String> = emptyList()
)

@Immutable
data class SavedExportFile(
    val fileName: String,
    val absolutePath: String,
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
    val mimeType: String
)

object StudentToolCatalog {

    val TOOLS: List<StudentTool> = listOf(
        // PDF (14)
        StudentTool("pdf-image-editor", "PDF & Image Editor", "Edit text with matched colour, draw, whiteout, add images", ToolCategory.PDF, Icons.Rounded.EditNote, "edit modify change text color match whiteout annotate draw image photo"),
        StudentTool("merge-pdf", "Merge PDF", "Combine PDFs and images into one file", ToolCategory.PDF, Icons.Rounded.CallMerge, "join combine"),
        StudentTool("split-pdf", "Split PDF", "Extract page ranges or every page", ToolCategory.PDF, Icons.Rounded.ContentCut, "extract separate"),
        StudentTool("images-to-pdf", "Images to PDF", "Photos & screenshots to one PDF", ToolCategory.PDF, Icons.Rounded.PhotoLibrary, "jpg png photo convert"),
        StudentTool("organize-pdf", "Organize Pages", "Reorder, rotate and delete pages", ToolCategory.PDF, Icons.Rounded.GridView, "rotate delete reorder sort"),
        StudentTool("page-numbers", "Add Page Numbers", "Number every page", ToolCategory.PDF, Icons.Rounded.Tag),
        StudentTool("watermark-pdf", "Watermark PDF", "Stamp text across pages", ToolCategory.PDF, Icons.Rounded.WaterDrop),
        StudentTool("watermark-remover-pdf", "PDF Watermark Remover", "Strip watermark layers from your PDFs", ToolCategory.PDF, Icons.Rounded.CleaningServices, "remove clean"),
        StudentTool("stamp-pdf", "Stamp PDF", "Place your saved stamps on pages", ToolCategory.PDF, Icons.Rounded.Approval, "seal approve"),
        StudentTool("sign-pdf", "Sign PDF", "Draw or type a signature", ToolCategory.PDF, Icons.Rounded.Draw, "signature esign"),
        StudentTool("pdf-to-images", "PDF to Images", "Export pages as PNG or JPG", ToolCategory.PDF, Icons.Rounded.Image, "jpg png convert"),
        StudentTool("compress-pdf", "Compress PDF", "Shrink file size for portals", ToolCategory.PDF, Icons.Rounded.Compress, "reduce size smaller"),
        StudentTool("unlock-pdf", "Unlock PDF", "Remove a password you know", ToolCategory.PDF, Icons.Rounded.LockOpen, "password decrypt"),
        StudentTool("protect-pdf", "Protect PDF", "Add a password to a PDF", ToolCategory.PDF, Icons.Rounded.Lock, "password encrypt secure"),

        // Documents (3)
        StudentTool("word-to-pdf", "Word to PDF", "Convert DOCX files to PDF", ToolCategory.DOCUMENTS, Icons.Rounded.Description, "docx doc convert"),
        StudentTool("pdf-to-word", "PDF to Word", "Editable DOCX from a PDF", ToolCategory.DOCUMENTS, Icons.Rounded.PictureAsPdf, "docx convert edit"),
        StudentTool("pdf-to-text", "PDF to Text", "Copy all text out of a PDF", ToolCategory.DOCUMENTS, Icons.Rounded.TextFields, "extract txt"),

        // Practical File (6)
        StudentTool("practical-file", "Practical File Builder", "Lab file with cover, index & experiments", ToolCategory.PRACTICAL, Icons.Rounded.MenuBook, "lab record experiment"),
        StudentTool("code-to-pdf", "Code to PDF", "Programs with line numbers, print-ready", ToolCategory.PRACTICAL, Icons.Rounded.Code, "program print"),
        StudentTool("cover-page", "Cover Page Maker", "Assignment & project front pages", ToolCategory.PRACTICAL, Icons.Rounded.Title, "front title"),
        StudentTool("citation", "Citation Generator", "APA, MLA & IEEE references", ToolCategory.PRACTICAL, Icons.Rounded.FormatQuote, "reference bibliography"),
        StudentTool("index-page", "Index Page Maker", "Contents table for your file", ToolCategory.PRACTICAL, Icons.Rounded.FormatListNumbered, "contents table"),
        StudentTool("resume", "Resume Builder", "Clean A4 resume to PDF. Zety alternative", ToolCategory.PRACTICAL, Icons.Rounded.WorkOutline, "cv zety resume job internship pro"),

        // Study (12)
        StudentTool("cgpa", "CGPA Calculator", "SGPA per semester and overall CGPA", ToolCategory.STUDY, Icons.Rounded.School, "sgpa gpa grades percentage"),
        StudentTool("attendance", "Attendance Calculator", "How many you can skip or must attend", ToolCategory.STUDY, Icons.Rounded.EventAvailable, "bunk 75"),
        StudentTool("assignments", "Assignment Tracker", "Deadlines, subjects and progress", ToolCategory.STUDY, Icons.Rounded.Checklist, "deadline todo homework"),
        StudentTool("pomodoro", "Pomodoro Timer", "Focus sessions with a streak", ToolCategory.STUDY, Icons.Rounded.Timer, "focus timer"),
        StudentTool("timetable", "Timetable Maker", "Weekly class schedule", ToolCategory.STUDY, Icons.Rounded.CalendarMonth, "schedule class"),
        StudentTool("flashcards", "Flashcards", "Decks you can flip and revise", ToolCategory.STUDY, Icons.Rounded.Layers, "revise memorize"),
        StudentTool("notes", "Quick Notes", "Autosaving notes", ToolCategory.STUDY, Icons.Rounded.StickyNote2),
        StudentTool("kanban", "Kanban Board", "To do / Doing / Done. Trello alternative", ToolCategory.STUDY, Icons.Rounded.ViewColumn, "trello notion tasks board pro"),
        StudentTool("habits", "Habit Tracker", "Daily habits with streaks", ToolCategory.STUDY, Icons.Rounded.LocalFireDepartment, "streak routine pro"),
        StudentTool("exam-countdown", "Exam Countdown", "Live countdowns to every exam", ToolCategory.STUDY, Icons.Rounded.HourglassBottom, "timer exam date pro"),
        StudentTool("budget", "Student Budget Tracker", "Monthly spending & limits", ToolCategory.STUDY, Icons.Rounded.AccountBalanceWallet, "expense money finance pro"),
        StudentTool("whiteboard", "Whiteboard", "Sketch & explain. Miro alternative", ToolCategory.STUDY, Icons.Rounded.Brush, "miro draw sketch board pro"),

        // Math (9)
        StudentTool("scientific-calc", "Scientific Calculator", "Trig, logs, factorials, history", ToolCategory.MATH, Icons.Rounded.Calculate, "calculator casio pro"),
        StudentTool("graphing", "Graphing Calculator", "Plot functions. Desmos alternative", ToolCategory.MATH, Icons.Rounded.ShowChart, "desmos plot graph function pro"),
        StudentTool("equation-solver", "Equation Solver", "Quadratic & linear systems. Symbolab alternative", ToolCategory.MATH, Icons.Rounded.Functions, "symbolab photomath solve quadratic pro"),
        StudentTool("matrix", "Matrix Calculator", "Determinant, inverse, multiply", ToolCategory.MATH, Icons.Rounded.GridOn, "linear algebra pro"),
        StudentTool("statistics", "Statistics Calculator", "Mean, median, SD, quartiles", ToolCategory.MATH, Icons.Rounded.BarChart, "mean median mode standard deviation pro"),
        StudentTool("unit-converter", "Unit Converter", "10 categories of units", ToolCategory.MATH, Icons.Rounded.Scale, "convert length mass temperature pro"),
        StudentTool("percentage", "Percentage Calculator", "Percent of, change & marks", ToolCategory.MATH, Icons.Rounded.Percent, "percent marks pro"),
        StudentTool("prime-factor", "Prime Factorizer", "Factors, divisors, GCD & LCM", ToolCategory.MATH, Icons.Rounded.Numbers, "hcf lcm gcd prime pro"),
        StudentTool("truth-table", "Truth Table Generator", "Boolean logic, minterms", ToolCategory.MATH, Icons.Rounded.SettingsInputComponent, "digital logic boolean kmap pro"),

        // Images (13)
        StudentTool("image-compressor", "Image Compressor & Resizer", "Shrink photos for upload limits", ToolCategory.IMAGES, Icons.Rounded.Compress, "resize reduce kb"),
        StudentTool("image-converter", "Image Converter", "PNG, JPG and WEBP", ToolCategory.IMAGES, Icons.Rounded.Transform, "convert format"),
        StudentTool("image-watermark-remover", "Image Watermark Remover", "Brush over marks to erase them", ToolCategory.IMAGES, Icons.Rounded.CleaningServices, "remove erase clean"),
        StudentTool("stamp-studio", "Stamp Studio", "Design seals & stamps, place them anywhere", ToolCategory.IMAGES, Icons.Rounded.Approval, "seal stamp maker"),
        StudentTool("signature-maker", "Signature Maker", "Transparent PNG signature", ToolCategory.IMAGES, Icons.Rounded.Draw, "sign"),
        StudentTool("qr-code", "QR Code Generator", "Links, text and Wi-Fi QR codes", ToolCategory.IMAGES, Icons.Rounded.QrCode2),
        StudentTool("passport-photo", "Passport Photo Maker", "Crop to size and print a sheet", ToolCategory.IMAGES, Icons.Rounded.Style, "id photo"),
        StudentTool("background-remover", "Background Remover", "Remove plain backgrounds", ToolCategory.IMAGES, Icons.Rounded.AutoFixHigh, "transparent"),
        StudentTool("screen-recorder", "Screen Recorder", "Record demos, no watermark. Loom alternative", ToolCategory.IMAGES, Icons.Rounded.Monitor, "loom record screen video pro", requiresMic = true),
        StudentTool("audio-recorder", "Voice Recorder", "Record lectures & vivas", ToolCategory.IMAGES, Icons.Rounded.Mic, "audio record pro", requiresMic = true),
        StudentTool("palette", "Palette Extractor", "Pull colours from any image", ToolCategory.IMAGES, Icons.Rounded.Colorize, "colour palette coolors pro"),
        StudentTool("image-cropper", "Image Cropper", "Crop, rotate & flip", ToolCategory.IMAGES, Icons.Rounded.Crop, "crop rotate pro"),
        StudentTool("svg-to-png", "SVG to PNG", "Rasterise SVG at any scale", ToolCategory.IMAGES, Icons.Rounded.Image, "vector convert pro"),

        // Code (26)
        StudentTool("json-formatter", "JSON Formatter", "Beautify, minify and validate", ToolCategory.CODE, Icons.Rounded.DataObject),
        StudentTool("regex-tester", "Regex Tester", "Live matches and groups", ToolCategory.CODE, Icons.Rounded.FindReplace),
        StudentTool("password-generator", "Password Generator", "Strong random passwords", ToolCategory.CODE, Icons.Rounded.Password),
        StudentTool("api-tester", "API Tester", "Send HTTP requests. Postman alternative", ToolCategory.CODE, Icons.Rounded.Send, "postman rest http request insomnia pro"),
        StudentTool("code-playground", "Code Playground", "Live HTML/CSS/JS with console. CodePen alternative", ToolCategory.CODE, Icons.Rounded.Terminal, "codepen jsfiddle html css javascript run pro"),
        StudentTool("code-image", "Code Screenshot", "Beautiful code images. Carbon/ray.so alternative", ToolCategory.CODE, Icons.Rounded.CameraAlt, "carbon rayso snippet image share pro"),
        StudentTool("markdown-editor", "Markdown Editor", "Live preview, export & print. Typora alternative", ToolCategory.CODE, Icons.Rounded.Description, "typora md notes readme pro"),
        StudentTool("jwt-decoder", "JWT Decoder", "Inspect token header & payload", ToolCategory.CODE, Icons.Rounded.VpnKey, "token auth pro"),
        StudentTool("hash-generator", "Hash Generator", "SHA-1, SHA-256, SHA-512", ToolCategory.CODE, Icons.Rounded.Fingerprint, "sha checksum crypto pro"),
        StudentTool("base64", "Base64 Encode/Decode", "Unicode-safe Base64", ToolCategory.CODE, Icons.Rounded.DataArray, "encode decode pro"),
        StudentTool("url-encoder", "URL Encoder", "Encode / decode URL components", ToolCategory.CODE, Icons.Rounded.Link, "percent encode pro"),
        StudentTool("uuid-generator", "UUID Generator", "Bulk random v4 UUIDs", ToolCategory.CODE, Icons.Rounded.Tag, "guid id pro"),
        StudentTool("timestamp", "Timestamp Converter", "Unix time & human dates", ToolCategory.CODE, Icons.Rounded.Schedule, "epoch unix date pro"),
        StudentTool("base-converter", "Number Base Converter", "Binary, octal, decimal, hex", ToolCategory.CODE, Icons.Rounded.Pin, "binary hex octal pro"),
        StudentTool("text-binary", "Text to Binary", "Text to binary, hex & bytes", ToolCategory.CODE, Icons.Rounded.DataArray, "ascii utf8 pro"),
        StudentTool("color-converter", "Color Converter", "HEX, RGB, HSL & shades", ToolCategory.CODE, Icons.Rounded.ColorLens, "colour hex rgb hsl pro"),
        StudentTool("gradient", "CSS Gradient Generator", "Visual gradients, copy CSS", ToolCategory.CODE, Icons.Rounded.Gradient, "css background pro"),
        StudentTool("box-shadow", "Box Shadow Generator", "Tune shadows, copy CSS", ToolCategory.CODE, Icons.Rounded.Palette, "css shadow pro"),
        StudentTool("css-units", "CSS Unit Converter", "px to rem, vw, pt", ToolCategory.CODE, Icons.Rounded.Straighten, "rem em px pro"),
        StudentTool("sql-formatter", "SQL Formatter", "Readable SQL queries", ToolCategory.CODE, Icons.Rounded.Storage, "query dbms beautify pro"),
        StudentTool("csv-json", "CSV to JSON", "Convert data both ways", ToolCategory.CODE, Icons.Rounded.TableChart, "excel convert data pro"),
        StudentTool("json-to-ts", "JSON to TypeScript", "Generate interfaces from JSON", ToolCategory.CODE, Icons.Rounded.DataObject, "types interface pro"),
        StudentTool("cron", "Cron Explainer", "Cron expressions in plain English", ToolCategory.CODE, Icons.Rounded.Schedule, "schedule crontab pro"),
        StudentTool("chmod", "Chmod Calculator", "Linux file permissions", ToolCategory.CODE, Icons.Rounded.Security, "linux unix permission pro"),
        StudentTool("subnet", "IP Subnet Calculator", "CIDR, mask, host range", ToolCategory.CODE, Icons.Rounded.Lan, "networking cidr ip computer networks pro"),
        StudentTool("text-encrypt", "Text Encrypt / Decrypt", "AES-256 password-protected notes", ToolCategory.CODE, Icons.Rounded.EnhancedEncryption, "aes secret cipher pro"),

        // Text (10)
        StudentTool("text-compare", "Text Compare", "Line-by-line differences", ToolCategory.TEXT, Icons.Rounded.CompareArrows, "diff"),
        StudentTool("word-counter", "Word Counter", "Words, characters, reading time", ToolCategory.TEXT, Icons.Rounded.TextFields),
        StudentTool("case-converter", "Case Converter", "UPPER, lower, Title, camelCase", ToolCategory.TEXT, Icons.Rounded.TextFormat),
        StudentTool("lorem", "Lorem Ipsum Generator", "Placeholder paragraphs", ToolCategory.TEXT, Icons.Rounded.FormatAlignLeft, "dummy text pro"),
        StudentTool("slug", "Slug Generator", "URL & filename-safe text", ToolCategory.TEXT, Icons.Rounded.Link, "kebab snake pro"),
        StudentTool("morse", "Morse Code Translator", "Text to Morse with sound", ToolCategory.TEXT, Icons.Rounded.GraphicEq, "morse pro"),
        StudentTool("readability", "Readability Checker", "Grade level & clarity. Hemingway alternative", ToolCategory.TEXT, Icons.Rounded.Spellcheck, "hemingway grammarly writing score pro"),
        StudentTool("text-to-speech", "Text to Speech", "Listen to notes. NaturalReader alternative", ToolCategory.TEXT, Icons.Rounded.RecordVoiceOver, "tts read aloud speechify pro"),
        StudentTool("speech-to-text", "Speech to Text", "Dictate in many languages. Otter alternative", ToolCategory.TEXT, Icons.Rounded.Mic, "dictation voice typing transcribe otter pro", requiresMic = true),
        StudentTool("typing-test", "Typing Speed Test", "WPM & accuracy with best score", ToolCategory.TEXT, Icons.Rounded.Keyboard, "typing wpm practice pro")
    )

    private val byId = TOOLS.associateBy { it.id }

    fun findById(id: String): StudentTool? = byId[id]

    fun search(query: String, category: ToolCategory = ToolCategory.ALL): List<StudentTool> {
        val base = if (category == ToolCategory.ALL) TOOLS else TOOLS.filter { it.category == category }
        val clean = query.trim().lowercase()
        if (clean.isEmpty()) return base
        val terms = clean.split(Regex("\\s+"))
        return base.filter { tool ->
            val haystack = "${tool.name} ${tool.desc} ${tool.category.title} ${tool.keywords}".lowercase()
            terms.all { haystack.contains(it) }
        }
    }

    private val relatedIdsMap: Map<String, List<String>> = mapOf(
        "merge-pdf" to listOf("organize-pdf", "compress-pdf", "page-numbers"),
        "images-to-pdf" to listOf("image-compressor", "merge-pdf", "compress-pdf"),
        "stamp-pdf" to listOf("stamp-studio", "sign-pdf", "watermark-pdf"),
        "stamp-studio" to listOf("stamp-pdf", "signature-maker", "sign-pdf"),
        "sign-pdf" to listOf("signature-maker", "stamp-pdf", "merge-pdf"),
        "practical-file" to listOf("code-to-pdf", "cover-page", "index-page"),
        "attendance" to listOf("cgpa", "timetable", "assignments")
    )

    fun relatedFor(tool: StudentTool): List<StudentTool> {
        val preferred = relatedIdsMap[tool.id]
            ?: TOOLS.filter { it.category == tool.category && it.id != tool.id }.map { it.id }
        return preferred.take(4).mapNotNull { byId[it] }
    }
}
