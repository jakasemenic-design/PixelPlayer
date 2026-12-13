package com.theveloper.pixelplay.presentation.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val COVER_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp")

private fun findCoverFile(folderPath: String): File? =
    File(folderPath).listFiles()?.firstOrNull {
        it.isFile &&
            it.nameWithoutExtension.equals("cover", ignoreCase = true) &&
            it.extension.lowercase() in COVER_EXTENSIONS
    }

/** Android 13+ needs a separate permission to read image files. Asks for it if missing. */
@Composable
fun rememberCoverImageAccess(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true

    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted = it }

    LaunchedEffect(Unit) {
        if (!granted) launcher.launch(Manifest.permission.READ_MEDIA_IMAGES)
    }
    return granted
}

/** Shows the folder's "cover" image, or [fallback] if it has none. */
@Composable
fun FolderArt(
    folderPath: String,
    hasImageAccess: Boolean,
    modifier: Modifier = Modifier,
    fallback: @Composable () -> Unit
) {
    val cover by produceState<File?>(null, folderPath, hasImageAccess) {
        value = withContext(Dispatchers.IO) { findCoverFile(folderPath) }
    }

    val file = cover
    if (file == null) {
        fallback()
    } else {
        AsyncImage(
            model = file,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(12.dp))
        )
    }
}
