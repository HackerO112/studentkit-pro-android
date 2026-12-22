package org.studentkit.proplus

import org.junit.Assert.assertEquals
import org.junit.Test
import org.studentkit.proplus.data.model.SavedExportFile
import org.studentkit.proplus.ui.screens.ExportFileFilter
import org.studentkit.proplus.ui.screens.filterExportFiles

class ExportFileFilterTest {

    private val files = listOf(
        SavedExportFile("notes.pdf", "/tmp/notes.pdf", 100, 1, "application/pdf"),
        SavedExportFile("photo.JPG", "/tmp/photo.JPG", 200, 2, "image/jpeg"),
        SavedExportFile("lecture.mp4", "/tmp/lecture.mp4", 300, 3, "video/mp4"),
        SavedExportFile("backup.txt", "/tmp/backup.txt", 400, 4, "text/plain"),
        SavedExportFile("result_pdf_notes.png", "/tmp/result_pdf_notes.png", 500, 5, "image/png")
    )

    @Test
    fun filterByTypeUsesMimeAndExtension() {
        assertEquals(listOf("notes.pdf"), filterExportFiles(files, "", ExportFileFilter.PDF).map { it.fileName })
        assertEquals(listOf("photo.JPG", "result_pdf_notes.png"), filterExportFiles(files, "", ExportFileFilter.IMAGES).map { it.fileName })
        assertEquals(listOf("lecture.mp4"), filterExportFiles(files, "", ExportFileFilter.VIDEO).map { it.fileName })
        assertEquals(listOf("backup.txt"), filterExportFiles(files, "", ExportFileFilter.OTHER).map { it.fileName })
    }

    @Test
    fun searchMatchesFileNameCaseInsensitivelyWithinFilter() {
        assertEquals(listOf("result_pdf_notes.png"), filterExportFiles(files, "PDF", ExportFileFilter.IMAGES).map { it.fileName })
        assertEquals(emptyList<String>(), filterExportFiles(files, "missing", ExportFileFilter.ALL).map { it.fileName })
        assertEquals(files, filterExportFiles(files, "   ", ExportFileFilter.ALL))
    }
}
