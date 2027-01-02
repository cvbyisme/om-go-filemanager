package me.zhanghai.android.files.filelist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.stringResource
import me.zhanghai.android.files.R
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import me.zhanghai.android.files.file.FileItem

@Composable
internal fun FileListComposePanel(
    activity: FileListActivity,
    fragment: FileListFragment,
    panelIndex: Int
) {
    var path by remember(fragment) { mutableStateOf(fragment.currentPath.toDisplayPath()) }
    var selected by remember(fragment) { mutableStateOf(fragment.selectedFiles.toSet()) }
    var files by remember(fragment) { mutableStateOf(fragment.composeVisibleItems()) }
    DisposableEffect(activity, fragment) {
        val refresh = {
            if (fragment.isAdded) {
                path = fragment.currentPath.toDisplayPath()
                files = fragment.composeVisibleItems()
                selected = fragment.selectedFiles.toSet()
            }
        }
        val unsubscribe = activity.observeComposeItems(fragment, refresh)
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) refresh() }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer); unsubscribe() }
    }
    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxSize().pointerInput(panelIndex) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.changes.any { it.pressed }) activity.onComposePanelTouched(panelIndex)
                    }
                }
            }) {
                Text(path, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), maxLines = 1)
                HorizontalDivider()
                Box(Modifier.fillMaxSize()) {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(files, key = { it.path.toString() }) { file ->
                            FileRow(file, fragment, file in selected, activity.isComposeSinglePanel()) {
                                activity.onComposePanelTouched(panelIndex)
                                if (file.isParentDirectoryItem) fragment.navigateUpFromParentRow()
                                else if (selected.isNotEmpty()) fragment.selectFile(file, file !in selected)
                                else if (file.attributes.isDirectory) fragment.navigateTo(file.path)
                                else fragment.openFile(file)
                            }
                        }
                    }

                }
            }
        }
    }
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileRow(file: FileItem, fragment: FileListFragment, selected: Boolean, singlePanel: Boolean, onClick: () -> Unit) {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth().background(if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface).combinedClickable(onClick = onClick, onLongClick = { if (!file.isParentDirectoryItem) fragment.showMtMenu(file) }).padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (selected) "✓" else if (file.attributes.isDirectory) "▰" else "▱", modifier = Modifier.clickable {
            if (singlePanel && !file.isParentDirectoryItem) fragment.selectFile(file, !selected) else onClick()
        }.padding(8.dp), style = MaterialTheme.typography.titleMedium)
        Column(Modifier.weight(1f)) {
            Text(file.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            Text(if (file.attributes.isDirectory) stringResource(R.string.file_open_as_type_directory) else android.text.format.Formatter.formatFileSize(context, file.attributes.size()), style = MaterialTheme.typography.bodySmall)
        }
    }
    HorizontalDivider()
}
