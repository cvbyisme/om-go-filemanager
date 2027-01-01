package me.zhanghai.android.files.filelist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FileListComposeRoot(activity: FileListActivity) {
    var path by remember { mutableStateOf(activity.activeFragment.currentPath.toDisplayPath()) }
    var files by remember { mutableStateOf(activity.activeFragment.composeVisibleItems()) }
    DisposableEffect(activity) {
        val refresh = {
            path = activity.activeFragment.currentPath.toDisplayPath()
            files = activity.activeFragment.composeVisibleItems()
        }
        activity.activeFragment.onPathOrStatsChanged = { _, _ -> refresh() }
        activity.activeFragment.observeComposeItems(refresh)
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) refresh() }
        activity.lifecycle.addObserver(observer)
        onDispose {
            activity.lifecycle.removeObserver(observer)
            activity.activeFragment.onPathOrStatsChanged = null
        }
    }
    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column {
                CenterAlignedTopAppBar(title = { Text(path, maxLines = 1) })
                HorizontalDivider()
                LazyColumn(Modifier.fillMaxSize()) { items(files, key = { it.path.toString() }) { FileRow(it) } }
            }
        }
    }
}

@Composable
private fun FileRow(file: FileItem) {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(if (file.attributes.isDirectory) "▰" else "▱", style = MaterialTheme.typography.titleMedium)
        Column(Modifier.weight(1f)) {
            Text(file.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            Text(if (file.attributes.isDirectory) "Folder" else android.text.format.Formatter.formatFileSize(context, file.attributes.size()), style = MaterialTheme.typography.bodySmall)
        }
    }
    HorizontalDivider(Modifier.padding(start = 56.dp))
}
