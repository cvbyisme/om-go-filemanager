package me.zhanghai.android.files.filelist

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Structural guard only; device launch and recreation still require runtime verification. */
class ComposeStartupStructureTest {
    private fun source(name: String): String {
        val relative = "src/main/java/me/zhanghai/android/files/filelist/$name.kt"
        return listOf(File(relative), File("app/$relative")).first { it.exists() }.readText()
    }

    @Test
    fun composeDoesNotDestroyLegacyViewBindings() {
        val activity = source("FileListActivity")
        val onCreate = activity.substringAfter("override fun onCreate(")
            .substringBefore("override fun onStart(")
        assertFalse(onCreate.contains("removeAllViews()"))
        assertFalse(onCreate.contains("setContent { FileListComposeRoot"))
        val postCreate = activity.substringAfter("override fun onPostCreate(")
            .substringBefore("private fun mountComposeFileList(")
        assertTrue(postCreate.contains("mountComposeFileList()"))
        assertTrue(activity.contains("mountComposePanel(createComposePanel(fragmentA, 0))"))
        assertTrue(activity.contains("mountComposePanel(createComposePanel(fragmentB, 1))"))
        assertTrue(activity.contains("DisposeOnViewTreeLifecycleDestroyed"))
    }

    @Test
    fun composeDoesNotReplaceActivityPanelCallbacks() {
        val root = source("FileListComposeRoot")
        assertFalse(root.contains("onPathOrStatsChanged ="))
        assertTrue(root.contains("observeComposeItems(fragment, refresh)"))
        assertTrue(root.contains("unsubscribe()"))
    }
}
