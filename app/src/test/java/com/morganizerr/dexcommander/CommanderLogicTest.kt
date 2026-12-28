package com.morganizerr.dexcommander

import com.morganizerr.dexcommander.core.FileOperations
import com.morganizerr.dexcommander.core.Formatters
import com.morganizerr.dexcommander.model.FileCategory
import com.morganizerr.dexcommander.model.FileEntry
import com.morganizerr.dexcommander.model.SortField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommanderLogicTest {
    @Test
    fun formatSize_handlesUnits() {
        assertEquals("0 B", Formatters.formatSize(0))
        assertEquals("512 B", Formatters.formatSize(512))
        assertEquals("1.0 KB", Formatters.formatSize(1024))
        assertEquals("1.0 MB", Formatters.formatSize(1024 * 1024))
    }

    @Test
    fun categoryOf_detectsTypes() {
        assertEquals(FileCategory.ZIP, Formatters.categoryOf("backup.zip", false))
        assertEquals(FileCategory.APK, Formatters.categoryOf("app-debug.apk", false))
        assertEquals(FileCategory.IMAGE, Formatters.categoryOf("photo.JPG", false))
        assertEquals(FileCategory.CODE, Formatters.categoryOf("MainActivity.kt", false))
        assertEquals(FileCategory.DIR, Formatters.categoryOf("Download", true))
    }

    @Test
    fun sortEntries_keepsDirectoriesFirst() {
        val entries = listOf(
            FileEntry("zebra.txt", "/zebra.txt", false, 10, 1, "txt", FileCategory.CODE),
            FileEntry("alpha", "/alpha", true, 0, 1, "DIR", FileCategory.DIR),
            FileEntry("apple.txt", "/apple.txt", false, 5, 1, "txt", FileCategory.CODE)
        )
        val sorted = FileOperations.sortEntries(entries, SortField.NAME, true)
        assertTrue(sorted.first().isDirectory)
        assertEquals("alpha", sorted[0].name)
        assertEquals("apple.txt", sorted[1].name)
        assertEquals("zebra.txt", sorted[2].name)
    }
}
