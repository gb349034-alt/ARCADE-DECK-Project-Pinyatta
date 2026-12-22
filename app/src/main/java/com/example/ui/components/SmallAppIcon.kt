package com.example.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ShowroomSurfaceHigh
import java.io.File

@Composable
fun SmallAppIcon(
    drawable: Drawable?,
    contentDescription: String,
    size: Dp = 44.dp,
    cornerRadius: Dp = 12.dp,
    cachedIconPath: String? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val hasCachedFile = remember(cachedIconPath) {
        !cachedIconPath.isNullOrBlank() && File(cachedIconPath).exists()
    }
    val bitmap = remember(drawable, hasCachedFile) {
        if (drawable != null) {
            runCatching { drawable.toBitmap(width = 128, height = 128) }.getOrNull()?.asImageBitmap()
        } else {
            null
        }
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(ShowroomSurfaceHigh),
        contentAlignment = Alignment.Center,
    ) {
        when {
            bitmap != null -> {
                Image(
                    bitmap = bitmap,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                )
            }
            hasCachedFile -> {
                val request = remember(cachedIconPath, context) {
                    ImageRequest.Builder(context)
                        .data(File(cachedIconPath!!))
                        .crossfade(false)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = contentDescription,
                    tint = ArcadeCyan.copy(alpha = 0.75f),
                    modifier = Modifier.size(size * 0.55f),
                )
            }
        }
    }
}
