package me.zhanghai.android.files.filelist

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class ComposePanelStructureTest {
    private fun source(name: String): String {
        val relative = "src/main/java/me/zhanghai/android/files/filelist/$name.kt"
        return listOf(File(relative), File("app/$relative")).first { it.exists() }.readText()
    }

    @Test
    fun composeUsesBothIndependentFragmentPanelsAndPreservesPanelSizing() {
        val activity = source("FileListActivity")
        val compose = source("FileListComposeRoot")
        assertTrue(activity.contains("createComposePanel(fragmentA, 0)"))
        assertTrue(activity.contains("createComposePanel(fragmentB, 1)"))
        val fragment = source("FileListFragment")
        assertTrue(fragment.contains("binding.contentLayout.addView(panel, 0"))
        assertTrue(fragment.contains("registerAdapterDataObserver(adapterObserver)"))
        assertTrue(fragment.contains("observe(viewModel.selectedFilesLiveData)"))
        assertTrue(activity.contains("Settings.PANEL_SPLIT.putValue(PaneSplit.toPermille(panelSplit))"))
        assertTrue(activity.contains("Settings.SINGLE_PANEL.observe(this)"))
        assertTrue(compose.contains("fragment.navigateTo(file.path)"))
        assertTrue(compose.contains("fragment.openFile(file)"))
        assertTrue(compose.contains("fragment.navigateUpFromParentRow()"))
    }
}