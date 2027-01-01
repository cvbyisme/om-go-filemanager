package me.zhanghai.android.files.filelist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import me.zhanghai.android.files.R

/** Initial Compose host for the file-list screen; existing file operations remain Activity-owned. */
@Composable
internal fun FileListComposeRoot() {
    val preview = LocalInspectionMode.current
    val context = LocalContext.current
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = if (preview) "OpenManager" else context.getString(R.string.om_loading_dots), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
