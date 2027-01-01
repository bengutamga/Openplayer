package org.openplayer.app

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SubtitleExportTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun readsLanguageFromFileName() {
        assertEquals("tr", SubtitleExport.languageOf("Film.tr.srt"))
        assertEquals("zh-CN", SubtitleExport.languageOf("Film.zh-CN.srt"))
        assertEquals("en", SubtitleExport.languageOf("Film_en_12345.srt"))
        assertNull(SubtitleExport.languageOf("import_123_altyazi.srt"))
    }

    @Test
    fun neverOverwritesAnExistingFile() {
        val dir = tmp.newFolder()
        File(dir, "Film.tr.srt").writeText("eski")
        val out = SubtitleExport.copyInto(dir, "Film", "tr", "srt", "yeni".toByteArray())!!
        assertEquals("Film.tr.2.srt", out.name)
        assertEquals("eski", File(dir, "Film.tr.srt").readText())
        assertEquals("yeni", out.readText())
    }

    @Test
    fun sameContentIsNotDuplicated() {
        val dir = tmp.newFolder()
        val first = SubtitleExport.copyInto(dir, "Film", null, "srt", "a".toByteArray())!!
        val second = SubtitleExport.copyInto(dir, "Film", null, "srt", "a".toByteArray())!!
        assertEquals(first, second)
        assertEquals(1, dir.list()!!.size)
    }

    @Test
    fun unwritableFolderReturnsNull() {
        val notADir = tmp.newFile("dosya")
        assertNull(SubtitleExport.copyInto(notADir, "Film", "tr", "srt", "a".toByteArray()))
    }
}
