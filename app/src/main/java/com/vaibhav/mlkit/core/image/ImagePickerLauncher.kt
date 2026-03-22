package com.vaibhav.mlkit.core.image

import android.graphics.Bitmap
import android.graphics.Rect
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Composable helper that provides an image-picker launcher backed by the
 * Photo Picker API (no storage permission required on API 33+).
 *
 * @param onBitmapReady called with the decoded + rotation-corrected [Bitmap], or null on failure.
 */
@Composable
fun rememberImagePicker(onBitmapReady: (Bitmap?) -> Unit): () -> Unit {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) {
            onBitmapReady(null)
            return@rememberLauncherForActivityResult
        }
        val bitmap = BitmapUtils.uriToBitmap(context, uri)
        onBitmapReady(bitmap?.let { BitmapUtils.scaleBitmap(it) })
    }

    return remember {
        { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    }
}

