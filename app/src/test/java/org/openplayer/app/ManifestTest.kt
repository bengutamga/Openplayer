package org.openplayer.app

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/** Manifest sözleşmesi: dışarıdan hangi adreslerin/dosyaların oynatıcıya ulaşabileceği ve neyin dışa açık olduğu. */
class ManifestTest {
    private val ns = "http://schemas.android.com/apk/res/android"

    private fun manifest(): Element {
        var d: File? = File("").absoluteFile
        while (d != null) {
            for (rel in listOf("app/src/main/AndroidManifest.xml", "src/main/AndroidManifest.xml")) {
                val f = File(d, rel)
                if (f.isFile) {
                    val b = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }.newDocumentBuilder()
                    return b.parse(f).documentElement
                }
            }
            d = d.parentFile
        }
        error("AndroidManifest.xml bulunamadı")
    }

    private fun Element.kids(tag: String): List<Element> =
        (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>().filter { it.tagName == tag }

    private fun activity(name: String): Element =
        manifest().kids("application").single().kids("activity").single { it.getAttributeNS(ns, "name") == name }

    private fun viewFilters(a: Element) = a.kids("intent-filter").filter { f ->
        f.kids("action").any { it.getAttributeNS(ns, "name") == "android.intent.action.VIEW" }
    }

    private fun schemes(f: Element) = f.kids("data").map { it.getAttributeNS(ns, "scheme") }.filter { it.isNotEmpty() }.toSet()
    private fun mimes(f: Element) = f.kids("data").map { it.getAttributeNS(ns, "mimeType") }.filter { it.isNotEmpty() }.toSet()

    @Test
    fun playerOpensVideoAudioAndNetworkAddresses() {
        val filters = viewFilters(activity(".PlayerActivity"))
        assertTrue("video/* süzgeci yok", filters.any { "video/*" in mimes(it) })
        assertTrue("audio/* süzgeci yok", filters.any { "audio/*" in mimes(it) })
        val net = filters.filter { mimes(it).isEmpty() }.flatMap { schemes(it) }.toSet()
        assertTrue("rtsp/smb/ftp süzgeci yok: $net", net.containsAll(setOf("rtsp", "smb", "ftp")))
    }

    @Test
    fun filterSchemesAreAllowedByUriGuard() {
        // UriGuard'ın kabul etmediği bir şema manifestte açılmamalı (kullanıcı "açılmıyor" der).
        val allowed = setOf("content", "file", "http", "https", "rtsp", "smb", "ftp")
        val all = viewFilters(activity(".PlayerActivity")).flatMap { schemes(it) }.toSet()
        assertTrue("UriGuard'ın bilmediği şema: ${all - allowed}", allowed.containsAll(all))
    }

    @Test
    fun onlyLauncherAndPlayerAreExported() {
        val exported = manifest().kids("application").single().kids("activity")
            .filter { it.getAttributeNS(ns, "exported") == "true" }
            .map { it.getAttributeNS(ns, "name") }.sorted()
        assertEquals(listOf(".MainActivity", ".PlayerActivity"), exported)
    }
}
