/*
 * Copyright (c) 2026 OpenManager
 * All Rights Reserved.
 */

package me.zhanghai.android.files.extensions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** The MCP plugin said "Actualizar" when it was already the last version. */
class OmStoreStateTest {
    @Test
    fun onlyANewerOneIsAnUpdate() {
        assertEquals(OmStoreState.NOT_INSTALLED, OmStoreState.of("1.0.0", null))
        assertEquals(OmStoreState.INSTALLED, OmStoreState.of("1.0.0", "1.0.0"))
        assertEquals(OmStoreState.INSTALLED, OmStoreState.of("1.0.0", "1.0.1"))
        assertEquals(OmStoreState.INSTALLED, OmStoreState.of("1.0", "1.0.0"))
        assertEquals(OmStoreState.UPDATE, OmStoreState.of("1.0.10", "1.0.9"))
    }

    @Test
    fun codeOfAnotherVersionOfTheAppIsInstalledAgain() {
        assertEquals(OmStoreState.REPAIR, OmStoreState.of("1.0.0", "1.0.0", isCodeReady = false))
        assertEquals(OmStoreState.UPDATE, OmStoreState.of("1.0.1", "1.0.0", isCodeReady = false))
        assertEquals(OmStoreState.NOT_INSTALLED, OmStoreState.of("1.0.0", null, isCodeReady = false))
    }

    @Test
    fun readingTheListAgainDoesNotSayUpdate() {
        val res = File("src/main/res").takeIf { it.isDirectory } ?: File("app/src/main/res")
        for (dir in listOf("values", "values-zh-rCN", "values-zh-rCN", "values-zh-rCN", "values-zh-rCN", "values-zh-rCN", "values-zh-rCN")) {
            val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(File(res, "$dir/strings_om_extensions.xml")).getElementsByTagName("string")
            val texts = (0 until nodes.length).map { nodes.item(it) }
                .associate { it.attributes.getNamedItem("name").nodeValue to it.textContent }
            val labels = listOf("om_ext_refresh", "om_ext_update", "om_ext_reinstall", "om_ext_installed").map { texts.getValue(it) }
            assertEquals("$dir: $labels", labels.size, labels.toSet().size)
            assertNotEquals(dir, texts["om_ext_remove_confirm"], texts["om_ext_remove_service_confirm"])
        }
    }

    @Test
    fun onlyTheServerGoesOnWithoutAScreen() {
        assertTrue(OmPluginCode.hasService(OmPluginCode.MCP))
        assertFalse(OmPluginCode.hasService(OmPluginCode.KEY_ATTESTATION))
        assertFalse(OmPluginCode.hasService(""))
    }
}
