package com.example.ui.components

import android.content.Context
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.graphics.drawable.Drawable
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Icon
import com.example.data.FolderColorPresets
import com.example.data.FolderIconKey
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.example.data.BackgroundConfig
import com.example.data.BackgroundMode
import com.example.data.GlowConfig
import com.example.data.TileMediaType
import com.example.data.WatermarkConfig
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ShowroomBgBottom
import com.example.ui.theme.ShowroomBgCenter
import com.example.ui.theme.ShowroomBgTop
import com.example.ui.theme.ShowroomShelfEdge
import com.example.ui.theme.ShowroomSurfaceHigh
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin

class SquircleShape(private val exponent: Float = 4.6f) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        return Outline.Generic(buildSquirclePath(size.width, size.height, exponent))
    }
}

private fun buildSquirclePath(width: Float, height: Float, exponent: Float): Path {
    val path = Path()
    val a = width / 2f
    val b = height / 2f
    val cx = a
    val cy = b
    val invExp = 2f / exponent
    val steps = 96
    for (i in 0..steps) {
        val theta = (2.0 * PI * i) / steps
        val cosT = cos(theta).toFloat()
        val sinT = sin(theta).toFloat()
        val x = cx + sign(cosT) * abs(cosT).pow(invExp) * a
        val y = cy + sign(sinT) * abs(sinT).pow(invExp) * b
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

@Composable
fun rememberArcadeImageLoader(): ImageLoader {
    val context = LocalContext.current
    return remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .crossfade(true)
            .build()
    }
}

@Composable
fun ShowroomBackdrop(
    modifier: Modifier = Modifier,
    showShelfHint: Boolean = false,
    backgroundConfig: BackgroundConfig = BackgroundConfig(),
    imageLoader: ImageLoader? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val fileExists = remember(backgroundConfig.mediaPath) {
        !backgroundConfig.mediaPath.isNullOrBlank() && File(backgroundConfig.mediaPath).exists()
    }
    val customColor = remember(backgroundConfig.colorArgb) { Color(backgroundConfig.colorArgb) }
    val activeImageLoader = imageLoader ?: if (backgroundConfig.mode == BackgroundMode.IMAGE && fileExists) {
        rememberArcadeImageLoader()
    } else null

    val baseBrush = remember(backgroundConfig.mode, customColor, showShelfHint) {
        if (backgroundConfig.mode == BackgroundMode.COLOR) {
            val top = Color(
                red = (customColor.red * 1.15f + 0.04f).coerceIn(0f, 1f),
                green = (customColor.green * 1.15f + 0.04f).coerceIn(0f, 1f),
                blue = (customColor.blue * 1.15f + 0.04f).coerceIn(0f, 1f),
                alpha = 1f,
            )
            val bottom = Color(
                red = (customColor.red * 0.72f).coerceIn(0f, 1f),
                green = (customColor.green * 0.72f).coerceIn(0f, 1f),
                blue = (customColor.blue * 0.72f).coerceIn(0f, 1f),
                alpha = 1f,
            )
            Brush.verticalGradient(
                0.0f to top,
                0.55f to customColor,
                1.0f to bottom,
            )
        } else {
            Brush.verticalGradient(
                0.0f to ShowroomBgTop,
                0.48f to ShowroomBgCenter,
                0.86f to ShowroomBgBottom,
                1.0f to if (showShelfHint) ShowroomShelfEdge else ShowroomBgBottom,
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBrush),
    ) {
        when {
            backgroundConfig.mode == BackgroundMode.VIDEO && fileExists -> {
                key(backgroundConfig.mediaPath) {
                    LoopingMutedVideoView(
                        videoPath = backgroundConfig.mediaPath!!,
                        waitEnabled = false,
                        volume = backgroundConfig.effectiveVideoVolume,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x38000000)),
                )
            }
            backgroundConfig.mode == BackgroundMode.IMAGE && fileExists && activeImageLoader != null -> {
                val context = LocalContext.current
                val request = remember(backgroundConfig.mediaPath, context) {
                    ImageRequest.Builder(context)
                        .data(File(backgroundConfig.mediaPath!!))
                        .crossfade(true)
                        .build()
                }
                AsyncImage(
                    model = request,
                    imageLoader = activeImageLoader,
                    contentDescription = "Wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x30000000)),
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0x16FFFFFF),
                                        Color(0x05FFFFFF),
                                        Color.Transparent,
                                    ),
                                    center = Offset(size.width * 0.5f, size.height * 0.14f),
                                    radius = size.width * 0.72f,
                                ),
                                radius = size.width * 0.72f,
                                center = Offset(size.width * 0.5f, size.height * 0.14f),
                            )
                            if (showShelfHint && backgroundConfig.mode == BackgroundMode.DEFAULT) {
                                val shelfY = size.height * 0.90f
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x00000000),
                                            Color(0x38000000),
                                            Color(0x55000000),
                                        ),
                                        startY = shelfY - 36f,
                                        endY = size.height,
                                    ),
                                    topLeft = Offset(0f, shelfY - 36f),
                                    size = Size(size.width, size.height - (shelfY - 36f)),
                                )
                                drawLine(
                                    color = Color(0x1AFFFFFF),
                                    start = Offset(0f, shelfY),
                                    end = Offset(size.width, shelfY),
                                    strokeWidth = 1.5f,
                                )
                            }
                        },
                )
            }
        }
        content()
    }
}

/**
 * Floating squircle tile with fully customizable glow (color, strength, spread, or disabled completely!).
 */
@Composable
fun ArcadeSquircleTile(
    mediaType: TileMediaType,
    mediaPath: String?,
    appIcon: Drawable?,
    contentDescription: String,
    glowConfig: GlowConfig,
    isFocused: Boolean,
    isPressed: Boolean = false,
    videoWaitEnabled: Boolean = false,
    videoWaitSeconds: Int = 3,
    iconPath: String? = null,
    fallbackIconPath: String? = null,
    isWebsite: Boolean = false,
    isAppDrawer: Boolean = false,
    folderIcon: FolderIconKey? = null,
    folderColorArgb: Long = FolderColorPresets.DEFAULT_BLUE,
    imageLoader: ImageLoader = rememberArcadeImageLoader(),
    modifier: Modifier = Modifier,
) {
    val squircleShape = remember { SquircleShape(exponent = 4.6f) }
    val glowColor = remember(glowConfig.colorArgb) { Color(glowConfig.colorArgb) }
    val glowBright = remember(glowColor) {
        Color(
            red = (glowColor.red * 0.45f + 0.55f).coerceIn(0f, 1f),
            green = (glowColor.green * 0.45f + 0.55f).coerceIn(0f, 1f),
            blue = (glowColor.blue * 0.45f + 0.55f).coerceIn(0f, 1f),
            alpha = 1f,
        )
    }

    val targetScale = when {
        isPressed -> 0.94f
        isFocused -> 1.075f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "tile_scale",
    )
    val focusBoost by animateFloatAsState(
        targetValue = if (isFocused) 1.5f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tile_glow_boost",
    )

    val glowMult = glowConfig.strength * focusBoost
    val spreadMult = glowConfig.spread
    val fileExists = remember(mediaPath) {
        !mediaPath.isNullOrBlank() && File(mediaPath).exists()
    }
    val savedIconExists = remember(iconPath) {
        !iconPath.isNullOrBlank() && File(iconPath).exists()
    }
    val fallbackIconExists = remember(fallbackIconPath) {
        !fallbackIconPath.isNullOrBlank() && File(fallbackIconPath).exists()
    }
    val showTabbedFolder = folderIcon != null &&
        mediaType == TileMediaType.APP_ICON &&
        !fileExists &&
        !savedIconExists

    if (showTabbedFolder) {
        val folderColor = remember(folderColorArgb) { Color(folderColorArgb) }
        Box(
            modifier = modifier
                .aspectRatio(1f)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .drawBehind {
                    val tabPath = buildFolderTabPath(size.width, size.height)
                    // Soft contact shadow shaped like the folder tab
                    translate(left = 0f, top = 6.dp.toPx()) {
                        drawPath(path = tabPath, color = Color(0x45000000))
                    }
                    if (isFocused) {
                        val haloColor = if (glowConfig.enabled) folderColor else Color.White
                        drawPath(
                            path = tabPath,
                            color = haloColor.copy(alpha = 0.28f),
                            style = Stroke(width = 12.dp.toPx()),
                        )
                        drawPath(
                            path = tabPath,
                            color = Color.White.copy(alpha = 0.90f),
                            style = Stroke(width = 3.2.dp.toPx()),
                        )
                    } else if (glowConfig.enabled) {
                        drawPath(
                            path = tabPath,
                            color = folderColor.copy(alpha = (0.24f * glowConfig.strength).coerceAtMost(0.55f)),
                            style = Stroke(width = 7.dp.toPx() * spreadMult.coerceAtMost(1.4f)),
                        )
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            FolderTileGraphic(
                iconKey = folderIcon!!,
                colorArgb = folderColorArgb,
                modifier = Modifier.fillMaxSize(),
            )
        }
        return
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                // Soft dark contact shadow stays subtle for floating depth
                val shadowPath = buildSquirclePath(size.width * 1.02f, size.height * 1.02f, 4.6f)
                translate(left = -size.width * 0.01f, top = 6.dp.toPx()) {
                    drawPath(
                        path = shadowPath,
                        color = Color(0x40000000),
                    )
                }

                if (glowConfig.enabled) {
                    val baseAlpha = (0.34f * glowMult).coerceAtMost(0.95f)
                    val haloRadius = maxOf(size.width, size.height) * (0.72f * spreadMult) * (if (isFocused) 1.12f else 1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = (0.36f * baseAlpha).coerceAtMost(0.55f)),
                                glowColor.copy(alpha = (0.14f * baseAlpha).coerceAtMost(0.28f)),
                                Color.Transparent,
                            ),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = haloRadius,
                        ),
                        radius = haloRadius,
                        center = Offset(size.width / 2f, size.height / 2f),
                    )

                    val outlinePath = buildSquirclePath(size.width, size.height, 4.6f)
                    val glowStrokes = listOf(
                        (18.dp.toPx() * spreadMult) to 0.045f * baseAlpha,
                        (11.dp.toPx() * spreadMult) to 0.11f * baseAlpha,
                        (6.dp.toPx() * spreadMult) to 0.28f * baseAlpha,
                        (3.dp.toPx() * spreadMult.coerceAtMost(1.35f)) to 0.62f * baseAlpha,
                    )
                    glowStrokes.forEach { (strokeWidth, alpha) ->
                        drawPath(
                            path = outlinePath,
                            color = if (isFocused) {
                                glowBright.copy(alpha = alpha.coerceAtMost(0.95f))
                            } else {
                                glowColor.copy(alpha = alpha.coerceAtMost(0.85f))
                            },
                            style = Stroke(width = strokeWidth),
                        )
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (glowConfig.enabled) (if (isFocused) 2.5.dp else 1.8.dp) else 1.dp)
                .clip(squircleShape)
                .background(ShowroomSurfaceHigh),
            contentAlignment = Alignment.Center,
        ) {
            when {
                mediaType == TileMediaType.VIDEO && fileExists -> {
                    LoopingMutedVideoView(
                        videoPath = mediaPath!!,
                        waitEnabled = videoWaitEnabled,
                        waitSeconds = videoWaitSeconds,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                (mediaType == TileMediaType.GIF || mediaType == TileMediaType.IMAGE) && fileExists -> {
                    val context = LocalContext.current
                    val request = remember(mediaPath, context) {
                        ImageRequest.Builder(context)
                            .data(File(mediaPath!!))
                            .crossfade(true)
                            .build()
                    }
                    AsyncImage(
                        model = request,
                        imageLoader = imageLoader,
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                else -> {
                    when {
                        savedIconExists -> {
                            val context = LocalContext.current
                            val request = remember(iconPath, context) {
                                ImageRequest.Builder(context)
                                    .data(File(iconPath!!))
                                    .crossfade(true)
                                    .build()
                            }
                            AsyncImage(
                                model = request,
                                imageLoader = imageLoader,
                                contentDescription = contentDescription,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        appIcon == null && fallbackIconExists -> {
                            val context = LocalContext.current
                            val request = remember(fallbackIconPath, context) {
                                ImageRequest.Builder(context)
                                    .data(File(fallbackIconPath!!))
                                    .crossfade(false)
                                    .build()
                            }
                            AsyncImage(
                                model = request,
                                imageLoader = imageLoader,
                                contentDescription = contentDescription,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        else -> {
                            AppIconFill(
                                appIcon = appIcon,
                                contentDescription = contentDescription,
                                isWebsite = isWebsite,
                                isAppDrawer = isAppDrawer,
                                accentColor = glowColor,
                            )
                        }
                    }
                }
            }
        }

        // Rim highlight: glowing acrylic when enabled, or clean minimal focus hairline when disabled
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val bezelPath = buildSquirclePath(size.width, size.height, 4.6f)
                    when {
                        glowConfig.enabled -> {
                            drawPath(
                                path = bezelPath,
                                brush = Brush.linearGradient(
                                    colors = if (isFocused) {
                                        listOf(Color.White, glowBright, Color.White.copy(alpha = 0.92f), glowColor)
                                    } else {
                                        listOf(glowBright.copy(alpha = 0.95f), glowColor.copy(alpha = 0.72f), glowBright.copy(alpha = 0.88f))
                                    },
                                    start = Offset.Zero,
                                    end = Offset(size.width, size.height),
                                ),
                                style = Stroke(width = if (isFocused) 3.4.dp.toPx() else 2.2.dp.toPx()),
                            )
                        }
                        isFocused -> {
                            // Subtle crisp white controller focus ring when glow is turned off
                            drawPath(
                                path = bezelPath,
                                color = Color.White.copy(alpha = 0.92f),
                                style = Stroke(width = 3.dp.toPx()),
                            )
                        }
                        else -> {
                            drawPath(
                                path = bezelPath,
                                color = Color.White.copy(alpha = 0.14f),
                                style = Stroke(width = 1.dp.toPx()),
                            )
                        }
                    }
                },
        )
    }
}

/**
 * Optional floating watermark overlay (OFF by default).
 * Supports Image, animated GIF, or muted looping Video placed in any corner or anywhere via posX/posY.
 */
@Composable
fun WatermarkOverlay(
    watermark: WatermarkConfig,
    imageLoader: ImageLoader = rememberArcadeImageLoader(),
    modifier: Modifier = Modifier,
) {
    val fileExists = remember(watermark.path) {
        !watermark.path.isNullOrBlank() && File(watermark.path).exists()
    }
    if (!watermark.enabled || !fileExists) return

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val wmSize = watermark.sizeDp.dp
        val maxWpx = with(density) { (maxWidth - wmSize).coerceAtLeast(0.dp).toPx() }
        val maxHpx = with(density) { (maxHeight - wmSize).coerceAtLeast(0.dp).toPx() }
        val xPx = (watermark.posX * maxWpx).roundToInt()
        val yPx = (watermark.posY * maxHpx).roundToInt()

        Box(
            modifier = Modifier
                .offset { IntOffset(xPx, yPx) }
                .size(wmSize)
                .alpha(watermark.alpha)
                .clip(RoundedCornerShape(10.dp)),
        ) {
            when (watermark.mediaType) {
                TileMediaType.VIDEO -> {
                    LoopingMutedVideoView(
                        videoPath = watermark.path!!,
                        waitEnabled = watermark.videoWaitEnabled,
                        waitSeconds = watermark.videoWaitSeconds,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                TileMediaType.GIF, TileMediaType.IMAGE -> {
                    val context = LocalContext.current
                    val request = remember(watermark.path, context) {
                        ImageRequest.Builder(context)
                            .data(File(watermark.path!!))
                            .crossfade(true)
                            .build()
                    }
                    AsyncImage(
                        model = request,
                        imageLoader = imageLoader,
                        contentDescription = "Watermark",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                TileMediaType.APP_ICON -> Unit
            }
        }
    }
}

@Composable
private fun AppIconFill(
    appIcon: Drawable?,
    contentDescription: String,
    isWebsite: Boolean = false,
    isAppDrawer: Boolean = false,
    accentColor: Color = ArcadeCyan,
) {
    val bitmap = remember(appIcon) {
        appIcon?.let {
            runCatching { it.toBitmap(width = 256, height = 256) }.getOrNull()?.asImageBitmap()
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = when {
                        isAppDrawer -> listOf(Color(0xFF15344A), Color(0xFF0E1420))
                        isWebsite -> listOf(Color(0xFF0D4B63), Color(0xFF0C1826))
                        else -> listOf(Color(0xFF1E222B), Color(0xFF0E1014))
                    },
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        when {
            bitmap != null -> {
                Image(
                    bitmap = bitmap,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            isAppDrawer -> {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = contentDescription,
                    tint = accentColor,
                    modifier = Modifier.fillMaxSize(0.56f),
                )
            }
            isWebsite -> {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = contentDescription,
                    tint = ArcadeCyan,
                    modifier = Modifier.fillMaxSize(0.54f),
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = contentDescription,
                    tint = ArcadeCyan.copy(alpha = 0.7f),
                    modifier = Modifier.size(44.dp),
                )
            }
        }
    }
}

private class VideoPlayerHolder {
    var mediaPlayer: MediaPlayer? = null
    var surface: Surface? = null
    var isReleased: Boolean = false
    var isPrepared: Boolean = false

    fun release() {
        if (isReleased) return
        isReleased = true
        isPrepared = false
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            runCatching { mp.setOnPreparedListener(null) }
            runCatching { mp.setOnCompletionListener(null) }
            runCatching { mp.setOnErrorListener(null) }
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.reset() }
            runCatching { mp.release() }
        }
        val surf = surface
        surface = null
        if (surf != null) {
            runCatching { surf.release() }
        }
    }
}

@Composable
fun LoopingMutedVideoView(
    videoPath: String,
    waitEnabled: Boolean = false,
    waitSeconds: Int = 3,
    volume: Float = 0f,
    modifier: Modifier = Modifier,
) {
    // Keying the entire player subtree by videoPath ensures switching between
    // global video and per-app focus video NEVER races on the same TextureView,
    // SurfaceTexture, Surface, or MediaPlayer reference.
    key(videoPath) {
        KeyedLoopingMutedVideoView(
            videoPath = videoPath,
            waitEnabled = waitEnabled,
            waitSeconds = waitSeconds,
            volume = volume,
            modifier = modifier,
        )
    }
}

@Composable
private fun KeyedLoopingMutedVideoView(
    videoPath: String,
    waitEnabled: Boolean,
    waitSeconds: Int,
    volume: Float,
    modifier: Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val holder = remember(videoPath) { VideoPlayerHolder() }
    var isResumed by remember { mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    var isWaitingToRestart by remember(videoPath) { mutableStateOf(false) }

    val latestWaitEnabled by androidx.compose.runtime.rememberUpdatedState(waitEnabled)
    val latestWaitSeconds by androidx.compose.runtime.rememberUpdatedState(waitSeconds)
    val latestVolume by androidx.compose.runtime.rememberUpdatedState(volume.coerceIn(0f, 1f))
    val latestResumed by androidx.compose.runtime.rememberUpdatedState(isResumed)

    val restartRunnable = remember(videoPath, holder) {
        Runnable {
            isWaitingToRestart = false
            val mp = holder.mediaPlayer
            if (!holder.isReleased && holder.isPrepared && mp != null && latestResumed) {
                runCatching {
                    mp.seekTo(0)
                    mp.start()
                }
            }
        }
    }

    LaunchedEffect(holder, volume) {
        val mp = holder.mediaPlayer ?: return@LaunchedEffect
        if (holder.isReleased || !holder.isPrepared) return@LaunchedEffect
        val v = volume.coerceIn(0f, 1f)
        runCatching { mp.setVolume(v, v) }
    }

    LaunchedEffect(holder, waitEnabled, waitSeconds) {
        val mp = holder.mediaPlayer ?: return@LaunchedEffect
        if (holder.isReleased || !holder.isPrepared) return@LaunchedEffect
        runCatching {
            mp.isLooping = !waitEnabled
            if (!waitEnabled && isWaitingToRestart) {
                mainHandler.removeCallbacks(restartRunnable)
                isWaitingToRestart = false
                if (isResumed) {
                    mp.seekTo(0)
                    mp.start()
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner, holder) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isResumed = true
                    if (!isWaitingToRestart && !holder.isReleased && holder.isPrepared) {
                        runCatching { holder.mediaPlayer?.takeIf { !it.isPlaying }?.start() }
                    }
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isResumed = false
                    mainHandler.removeCallbacks(restartRunnable)
                    isWaitingToRestart = false
                    if (!holder.isReleased && holder.isPrepared) {
                        runCatching { holder.mediaPlayer?.takeIf { it.isPlaying }?.pause() }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(holder) {
        onDispose {
            mainHandler.removeCallbacks(restartRunnable)
            isWaitingToRestart = false
            holder.release()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx: Context ->
            TextureView(ctx).apply {
                isOpaque = true
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                        if (holder.isReleased) return
                        startVideo(
                            holder = holder,
                            textureView = this@apply,
                            surfaceTexture = surfaceTexture,
                            videoPath = videoPath,
                            initialWaitEnabled = latestWaitEnabled,
                            initialVolume = latestVolume,
                            shouldPlay = { latestResumed && !holder.isReleased },
                            onCompleted = { mp ->
                                if (holder.isReleased) return@startVideo
                                if (latestWaitEnabled) {
                                    isWaitingToRestart = true
                                    mainHandler.removeCallbacks(restartRunnable)
                                    val delayMs = (latestWaitSeconds.coerceIn(1, 30)) * 1000L
                                    mainHandler.postDelayed(restartRunnable, delayMs)
                                } else if (latestResumed) {
                                    runCatching {
                                        mp.seekTo(0)
                                        mp.start()
                                    }
                                }
                            },
                        )
                    }

                    override fun onSurfaceTextureSizeChanged(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                        val mp = holder.mediaPlayer ?: return
                        if (!holder.isReleased && holder.isPrepared) {
                            runCatching {
                                applyCenterCropTransform(this@apply, width, height, mp.videoWidth, mp.videoHeight)
                            }
                        }
                    }

                    override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                        mainHandler.removeCallbacks(restartRunnable)
                        isWaitingToRestart = false
                        holder.release()
                        return true
                    }

                    override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                }
            }
        },
        update = { textureView ->
            // Re-apply transform if size became ready after prepare
            val mp = holder.mediaPlayer
            if (mp != null && !holder.isReleased && holder.isPrepared && textureView.width > 0 && textureView.height > 0) {
                runCatching {
                    applyCenterCropTransform(
                        textureView,
                        textureView.width,
                        textureView.height,
                        mp.videoWidth,
                        mp.videoHeight,
                    )
                }
            }
        },
    )
}

private fun startVideo(
    holder: VideoPlayerHolder,
    textureView: TextureView,
    surfaceTexture: SurfaceTexture,
    videoPath: String,
    initialWaitEnabled: Boolean,
    initialVolume: Float,
    shouldPlay: () -> Boolean,
    onCompleted: (MediaPlayer) -> Unit,
) {
    if (holder.isReleased) return
    val surface = runCatching { Surface(surfaceTexture) }.getOrNull() ?: return
    holder.surface = surface
    val player = MediaPlayer()
    holder.mediaPlayer = player
    runCatching {
        player.setSurface(surface)
        player.setDataSource(videoPath)
        player.isLooping = !initialWaitEnabled
        val v = initialVolume.coerceIn(0f, 1f)
        player.setVolume(v, v)
        player.setOnPreparedListener { mp ->
            if (holder.isReleased || holder.mediaPlayer !== mp) {
                return@setOnPreparedListener
            }
            holder.isPrepared = true
            val vw = if (textureView.width > 0) textureView.width else 0
            val vh = if (textureView.height > 0) textureView.height else 0
            runCatching {
                applyCenterCropTransform(textureView, vw, vh, mp.videoWidth, mp.videoHeight)
            }
            if (shouldPlay()) {
                runCatching { mp.start() }
            }
        }
        player.setOnCompletionListener { mp ->
            if (!holder.isReleased && holder.mediaPlayer === mp) {
                onCompleted(mp)
            }
        }
        player.setOnErrorListener { mp, _, _ ->
            if (holder.mediaPlayer === mp) {
                holder.isPrepared = false
            }
            true
        }
        player.prepareAsync()
    }.onFailure {
        holder.release()
    }
}

private fun applyCenterCropTransform(
    textureView: TextureView,
    viewWidth: Int,
    viewHeight: Int,
    videoWidth: Int,
    videoHeight: Int,
) {
    if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) return
    val scaleX = videoWidth.toFloat() / viewWidth.toFloat()
    val scaleY = videoHeight.toFloat() / viewHeight.toFloat()
    val maxScale = maxOf(scaleX, scaleY)
    val scaledX = scaleX / maxScale
    val scaledY = scaleY / maxScale
    val pivotX = viewWidth / 2f
    val pivotY = viewHeight / 2f
    val matrix = Matrix()
    matrix.setScale(1f / scaledX, 1f / scaledY, pivotX, pivotY)
    textureView.setTransform(matrix)
}
