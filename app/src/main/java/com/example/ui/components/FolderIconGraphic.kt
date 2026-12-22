package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.FolderColorPresets
import com.example.data.FolderIconKey

/**
 * Rounded 3DS/console-style folder silhouette with a smooth top-left raised tab.
 */
fun buildFolderTabPath(width: Float, height: Float): Path {
    val path = Path()
    val tabTop = height * 0.04f
    val bodyTop = height * 0.16f
    val bodyBottom = height * 0.96f
    val left = width * 0.04f
    val right = width * 0.96f
    val bodyR = (right - left) * 0.13f
    val tabEndX = width * 0.43f
    val tabCurveEndX = width * 0.54f
    val tabCornerR = (bodyTop - tabTop) * 0.72f

    path.moveTo(left, bodyTop + bodyR)
    // Top-left edge rising to the tab
    path.lineTo(left, tabTop + tabCornerR)
    path.quadraticTo(left, tabTop, left + tabCornerR, tabTop)
    // Flat tab top
    path.lineTo(tabEndX - tabCornerR * 0.6f, tabTop)
    // Smooth S-curve descending from tab into main body top edge
    path.cubicTo(
        tabEndX + width * 0.04f, tabTop,
        tabEndX + width * 0.03f, bodyTop,
        tabCurveEndX, bodyTop,
    )
    // Main body top edge to top-right corner
    path.lineTo(right - bodyR, bodyTop)
    path.quadraticTo(right, bodyTop, right, bodyTop + bodyR)
    // Right edge
    path.lineTo(right, bodyBottom - bodyR)
    path.quadraticTo(right, bodyBottom, right - bodyR, bodyBottom)
    // Bottom edge
    path.lineTo(left + bodyR, bodyBottom)
    path.quadraticTo(left, bodyBottom, left, bodyBottom - bodyR)
    path.close()
    return path
}

class FolderTabShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        return Outline.Generic(buildFolderTabPath(size.width, size.height))
    }
}

/**
 * Full vibrant folder tile graphic (tabbed folder silhouette + white console/folder icon),
 * modeled after the top-screen handheld console folders.
 */
@Composable
fun FolderTileGraphic(
    iconKey: FolderIconKey,
    colorArgb: Long = FolderColorPresets.DEFAULT_BLUE,
    modifier: Modifier = Modifier,
) {
    val baseColor = Color(colorArgb)
    val lightColor = Color(
        red = (baseColor.red * 0.78f + 0.22f).coerceIn(0f, 1f),
        green = (baseColor.green * 0.78f + 0.22f).coerceIn(0f, 1f),
        blue = (baseColor.blue * 0.78f + 0.22f).coerceIn(0f, 1f),
        alpha = 1f,
    )
    val darkColor = Color(
        red = (baseColor.red * 0.72f).coerceIn(0f, 1f),
        green = (baseColor.green * 0.72f).coerceIn(0f, 1f),
        blue = (baseColor.blue * 0.72f).coerceIn(0f, 1f),
        alpha = 1f,
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = buildFolderTabPath(size.width, size.height)
            // Soft bottom drop fill for subtle 3D depth
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(lightColor, baseColor, darkColor),
                    startY = 0f,
                    endY = size.height,
                ),
            )
            // Crisp specular rim
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.14f),
                        Color.Black.copy(alpha = 0.16f),
                    ),
                ),
                style = Stroke(width = (size.minDimension * 0.025f).coerceAtLeast(1.dp.toPx())),
            )
            // Subtle inner crease line beneath the top tab like a real console folder
            drawLine(
                color = Color.White.copy(alpha = 0.28f),
                start = Offset(size.width * 0.08f, size.height * 0.22f),
                end = Offset(size.width * 0.92f, size.height * 0.22f),
                strokeWidth = (size.minDimension * 0.015f).coerceAtLeast(1f),
                cap = StrokeCap.Round,
            )
        }
        FolderConsoleGlyph(
            iconKey = iconKey,
            tint = Color.White,
            cutoutColor = baseColor,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 0.dp)
                .padding(horizontal = 0.dp),
        )
    }
}

/**
 * Crisp Canvas-drawn retro console / controller / handheld / folder icon.
 */
@Composable
fun FolderConsoleGlyph(
    iconKey: FolderIconKey,
    tint: Color = Color.White,
    cutoutColor: Color = Color(FolderColorPresets.DEFAULT_BLUE),
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .fillMaxSize(0.62f)
                .aspectRatio(1f),
        ) {
            when (iconKey) {
                FolderIconKey.FOLDER -> drawClassicFolderGlyph(tint)
                FolderIconKey.NES_PAD -> drawNesPadGlyph(tint, cutoutColor)
                FolderIconKey.N64_PAD -> drawN64PadGlyph(tint, cutoutColor)
                FolderIconKey.GAME_BOY -> drawGameBoyGlyph(tint, cutoutColor)
                FolderIconKey.GAMEPAD -> drawClassicGamepadGlyph(tint, cutoutColor)
                FolderIconKey.PRO_CONTROLLER -> drawProControllerGlyph(tint, cutoutColor)
                FolderIconKey.WIDE_HANDHELD -> drawWideHandheldGlyph(tint, cutoutColor)
                FolderIconKey.DUAL_PAD -> drawDualGripPadGlyph(tint, cutoutColor)
                FolderIconKey.DUAL_SCREEN -> drawDualScreenGlyph(tint, cutoutColor)
                FolderIconKey.ARCADE_STICK -> drawArcadeStickGlyph(tint, cutoutColor)
            }
        }
    }
}

private fun DrawScope.drawClassicFolderGlyph(tint: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.08f, h * 0.24f)
        quadraticTo(w * 0.08f, h * 0.16f, w * 0.17f, h * 0.16f)
        lineTo(w * 0.39f, h * 0.16f)
        lineTo(w * 0.49f, h * 0.27f)
        lineTo(w * 0.84f, h * 0.27f)
        quadraticTo(w * 0.92f, h * 0.27f, w * 0.92f, h * 0.36f)
        lineTo(w * 0.92f, h * 0.78f)
        quadraticTo(w * 0.92f, h * 0.86f, w * 0.83f, h * 0.86f)
        lineTo(w * 0.17f, h * 0.86f)
        quadraticTo(w * 0.08f, h * 0.86f, w * 0.08f, h * 0.78f)
        close()
    }
    drawPath(path, color = tint)
}

private fun DrawScope.drawNesPadGlyph(tint: Color, cut: Color) {
    val w = size.width
    val h = size.height
    val top = h * 0.30f
    val bodyH = h * 0.44f
    // Main flat rectangular shell
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.04f, top),
        size = Size(w * 0.92f, bodyH),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
    )
    // D-pad cutout on left
    val dCx = w * 0.24f
    val dCy = top + bodyH * 0.52f
    drawRoundRect(
        color = cut,
        topLeft = Offset(dCx - w * 0.038f, dCy - w * 0.11f),
        size = Size(w * 0.076f, w * 0.22f),
        cornerRadius = CornerRadius(w * 0.015f, w * 0.015f),
    )
    drawRoundRect(
        color = cut,
        topLeft = Offset(dCx - w * 0.11f, dCy - w * 0.038f),
        size = Size(w * 0.22f, w * 0.076f),
        cornerRadius = CornerRadius(w * 0.015f, w * 0.015f),
    )
    // Select / Start bars in center
    drawRoundRect(
        color = cut,
        topLeft = Offset(w * 0.41f, top + bodyH * 0.58f),
        size = Size(w * 0.085f, bodyH * 0.12f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
    )
    drawRoundRect(
        color = cut,
        topLeft = Offset(w * 0.52f, top + bodyH * 0.58f),
        size = Size(w * 0.085f, bodyH * 0.12f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
    )
    // A / B round buttons on right
    drawCircle(color = cut, radius = w * 0.056f, center = Offset(w * 0.72f, top + bodyH * 0.60f))
    drawCircle(color = cut, radius = w * 0.056f, center = Offset(w * 0.84f, top + bodyH * 0.50f))
}

private fun DrawScope.drawN64PadGlyph(tint: Color, cut: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.22f, h * 0.18f)
        quadraticTo(w * 0.50f, h * 0.12f, w * 0.78f, h * 0.18f)
        // Right wing
        cubicTo(w * 0.94f, h * 0.26f, w * 0.96f, h * 0.64f, w * 0.86f, h * 0.76f)
        cubicTo(w * 0.80f, h * 0.83f, w * 0.70f, h * 0.72f, w * 0.64f, h * 0.56f)
        // Center trident prong
        lineTo(w * 0.59f, h * 0.86f)
        quadraticTo(w * 0.50f, h * 0.95f, w * 0.41f, h * 0.86f)
        lineTo(w * 0.36f, h * 0.56f)
        // Left wing
        cubicTo(w * 0.30f, h * 0.72f, w * 0.20f, h * 0.83f, w * 0.14f, h * 0.76f)
        cubicTo(w * 0.04f, h * 0.64f, w * 0.06f, h * 0.26f, w * 0.22f, h * 0.18f)
        close()
    }
    drawPath(path, color = tint)
    // Left D-pad
    val dCx = w * 0.26f
    val dCy = h * 0.38f
    drawRoundRect(cut, Offset(dCx - w * 0.025f, dCy - w * 0.075f), Size(w * 0.05f, w * 0.15f), CornerRadius(w * 0.01f, w * 0.01f))
    drawRoundRect(cut, Offset(dCx - w * 0.075f, dCy - w * 0.025f), Size(w * 0.15f, w * 0.05f), CornerRadius(w * 0.01f, w * 0.01f))
    // Center analog stick
    drawCircle(cut, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.54f))
    // Start button
    drawCircle(cut, radius = w * 0.036f, center = Offset(w * 0.50f, h * 0.33f))
    // Right A/B & C buttons cluster
    drawCircle(cut, radius = w * 0.042f, center = Offset(w * 0.71f, h * 0.42f))
    drawCircle(cut, radius = w * 0.042f, center = Offset(w * 0.78f, h * 0.34f))
    drawCircle(cut, radius = w * 0.026f, center = Offset(w * 0.68f, h * 0.28f))
    drawCircle(cut, radius = w * 0.026f, center = Offset(w * 0.77f, h * 0.24f))
}

private fun DrawScope.drawGameBoyGlyph(tint: Color, cut: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.24f, h * 0.08f)
        lineTo(w * 0.76f, h * 0.08f)
        quadraticTo(w * 0.82f, h * 0.08f, w * 0.82f, h * 0.15f)
        lineTo(w * 0.82f, h * 0.78f)
        quadraticTo(w * 0.82f, h * 0.92f, w * 0.66f, h * 0.92f)
        lineTo(w * 0.24f, h * 0.92f)
        quadraticTo(w * 0.18f, h * 0.92f, w * 0.18f, h * 0.85f)
        lineTo(w * 0.18f, h * 0.15f)
        quadraticTo(w * 0.18f, h * 0.08f, w * 0.24f, h * 0.08f)
        close()
    }
    drawPath(path, color = tint)
    // Screen cutout
    drawRoundRect(
        color = cut,
        topLeft = Offset(w * 0.26f, h * 0.16f),
        size = Size(w * 0.48f, h * 0.33f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
    )
    // D-pad
    val dCx = w * 0.33f
    val dCy = h * 0.65f
    drawRoundRect(cut, Offset(dCx - w * 0.03f, dCy - w * 0.09f), Size(w * 0.06f, w * 0.18f), CornerRadius(w * 0.01f, w * 0.01f))
    drawRoundRect(cut, Offset(dCx - w * 0.09f, dCy - w * 0.03f), Size(w * 0.18f, w * 0.06f), CornerRadius(w * 0.01f, w * 0.01f))
    // Diagonal A/B buttons
    drawCircle(cut, radius = w * 0.048f, center = Offset(w * 0.61f, h * 0.68f))
    drawCircle(cut, radius = w * 0.048f, center = Offset(w * 0.72f, h * 0.60f))
    // Tilted Select/Start pills
    rotate(-22f, pivot = Offset(w * 0.44f, h * 0.82f)) {
        drawRoundRect(cut, Offset(w * 0.39f, h * 0.80f), Size(w * 0.10f, h * 0.035f), CornerRadius(w * 0.02f, w * 0.02f))
    }
    rotate(-22f, pivot = Offset(w * 0.58f, h * 0.82f)) {
        drawRoundRect(cut, Offset(w * 0.53f, h * 0.80f), Size(w * 0.10f, h * 0.035f), CornerRadius(w * 0.02f, w * 0.02f))
    }
}

private fun DrawScope.drawClassicGamepadGlyph(tint: Color, cut: Color) {
    val w = size.width
    val h = size.height
    // Left & right rounded lobes + center bridge
    drawCircle(color = tint, radius = w * 0.25f, center = Offset(w * 0.28f, h * 0.50f))
    drawCircle(color = tint, radius = w * 0.25f, center = Offset(w * 0.72f, h * 0.50f))
    drawRect(color = tint, topLeft = Offset(w * 0.28f, h * 0.27f), size = Size(w * 0.44f, h * 0.44f))
    // D-pad left
    val dCx = w * 0.28f
    val dCy = h * 0.50f
    drawRoundRect(cut, Offset(dCx - w * 0.035f, dCy - w * 0.10f), Size(w * 0.07f, w * 0.20f), CornerRadius(w * 0.015f, w * 0.015f))
    drawRoundRect(cut, Offset(dCx - w * 0.10f, dCy - w * 0.035f), Size(w * 0.20f, w * 0.07f), CornerRadius(w * 0.015f, w * 0.015f))
    // 4 diamond face buttons right
    val rCx = w * 0.72f
    val rCy = h * 0.50f
    val spread = w * 0.085f
    drawCircle(cut, radius = w * 0.042f, center = Offset(rCx, rCy - spread))
    drawCircle(cut, radius = w * 0.042f, center = Offset(rCx, rCy + spread))
    drawCircle(cut, radius = w * 0.042f, center = Offset(rCx - spread, rCy))
    drawCircle(cut, radius = w * 0.042f, center = Offset(rCx + spread, rCy))
    // Center pills
    drawRoundRect(cut, Offset(w * 0.43f, h * 0.55f), Size(w * 0.06f, h * 0.04f), CornerRadius(w * 0.02f, w * 0.02f))
    drawRoundRect(cut, Offset(w * 0.51f, h * 0.55f), Size(w * 0.06f, h * 0.04f), CornerRadius(w * 0.02f, w * 0.02f))
}

private fun DrawScope.drawProControllerGlyph(tint: Color, cut: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.26f, h * 0.22f)
        quadraticTo(w * 0.50f, h * 0.16f, w * 0.74f, h * 0.22f)
        cubicTo(w * 0.89f, h * 0.27f, w * 0.96f, h * 0.62f, w * 0.88f, h * 0.82f)
        cubicTo(w * 0.82f, h * 0.92f, w * 0.72f, h * 0.82f, w * 0.66f, h * 0.68f)
        quadraticTo(w * 0.50f, h * 0.62f, w * 0.34f, h * 0.68f)
        cubicTo(w * 0.28f, h * 0.82f, w * 0.18f, h * 0.92f, w * 0.12f, h * 0.82f)
        cubicTo(w * 0.04f, h * 0.62f, w * 0.11f, h * 0.27f, w * 0.26f, h * 0.22f)
        close()
    }
    drawPath(path, color = tint)
    // Left offset analog stick
    drawCircle(cut, radius = w * 0.075f, center = Offset(w * 0.29f, h * 0.40f))
    // Lower left D-pad
    val dCx = w * 0.39f
    val dCy = h * 0.56f
    drawRoundRect(cut, Offset(dCx - w * 0.022f, dCy - w * 0.065f), Size(w * 0.044f, w * 0.13f), CornerRadius(w * 0.01f, w * 0.01f))
    drawRoundRect(cut, Offset(dCx - w * 0.065f, dCy - w * 0.022f), Size(w * 0.13f, w * 0.044f), CornerRadius(w * 0.01f, w * 0.01f))
    // Lower right analog stick
    drawCircle(cut, radius = w * 0.07f, center = Offset(w * 0.62f, h * 0.56f))
    // Upper right face buttons
    val rCx = w * 0.72f
    val rCy = h * 0.39f
    val spread = w * 0.065f
    drawCircle(cut, radius = w * 0.032f, center = Offset(rCx, rCy - spread))
    drawCircle(cut, radius = w * 0.032f, center = Offset(rCx, rCy + spread))
    drawCircle(cut, radius = w * 0.032f, center = Offset(rCx - spread, rCy))
    drawCircle(cut, radius = w * 0.032f, center = Offset(rCx + spread, rCy))
    // Center home dot
    drawCircle(cut, radius = w * 0.034f, center = Offset(w * 0.50f, h * 0.32f))
}

private fun DrawScope.drawWideHandheldGlyph(tint: Color, cut: Color) {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.04f, h * 0.28f),
        size = Size(w * 0.92f, h * 0.46f),
        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
    )
    // Centered wide display cutout
    drawRoundRect(
        color = cut,
        topLeft = Offset(w * 0.27f, h * 0.35f),
        size = Size(w * 0.46f, h * 0.32f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
    )
    // Left D-pad
    val dCx = w * 0.16f
    val dCy = h * 0.51f
    drawRoundRect(cut, Offset(dCx - w * 0.022f, dCy - w * 0.065f), Size(w * 0.044f, w * 0.13f), CornerRadius(w * 0.01f, w * 0.01f))
    drawRoundRect(cut, Offset(dCx - w * 0.065f, dCy - w * 0.022f), Size(w * 0.13f, w * 0.044f), CornerRadius(w * 0.01f, w * 0.01f))
    // Right buttons
    val rCx = w * 0.84f
    val rCy = h * 0.51f
    val sp = w * 0.052f
    drawCircle(cut, radius = w * 0.026f, center = Offset(rCx, rCy - sp))
    drawCircle(cut, radius = w * 0.026f, center = Offset(rCx, rCy + sp))
    drawCircle(cut, radius = w * 0.026f, center = Offset(rCx - sp, rCy))
    drawCircle(cut, radius = w * 0.026f, center = Offset(rCx + sp, rCy))
}

private fun DrawScope.drawDualGripPadGlyph(tint: Color, cut: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.24f, h * 0.28f)
        lineTo(w * 0.76f, h * 0.28f)
        cubicTo(w * 0.92f, h * 0.28f, w * 0.96f, h * 0.68f, w * 0.86f, h * 0.78f)
        cubicTo(w * 0.78f, h * 0.85f, w * 0.70f, h * 0.68f, w * 0.64f, h * 0.62f)
        lineTo(w * 0.36f, h * 0.62f)
        cubicTo(w * 0.30f, h * 0.68f, w * 0.22f, h * 0.85f, w * 0.14f, h * 0.78f)
        cubicTo(w * 0.04f, h * 0.68f, w * 0.08f, h * 0.28f, w * 0.24f, h * 0.28f)
        close()
    }
    drawPath(path, color = tint)
    // D-pad
    val dCx = w * 0.27f
    val dCy = h * 0.44f
    drawRoundRect(cut, Offset(dCx - w * 0.025f, dCy - w * 0.072f), Size(w * 0.05f, w * 0.144f), CornerRadius(w * 0.01f, w * 0.01f))
    drawRoundRect(cut, Offset(dCx - w * 0.072f, dCy - w * 0.025f), Size(w * 0.144f, w * 0.05f), CornerRadius(w * 0.01f, w * 0.01f))
    // Dual analog sticks
    drawCircle(cut, radius = w * 0.068f, center = Offset(w * 0.40f, h * 0.54f))
    drawCircle(cut, radius = w * 0.068f, center = Offset(w * 0.60f, h * 0.54f))
    // 4 buttons
    val rCx = w * 0.73f
    val rCy = h * 0.43f
    val sp = w * 0.06f
    drawCircle(cut, radius = w * 0.029f, center = Offset(rCx, rCy - sp))
    drawCircle(cut, radius = w * 0.029f, center = Offset(rCx, rCy + sp))
    drawCircle(cut, radius = w * 0.029f, center = Offset(rCx - sp, rCy))
    drawCircle(cut, radius = w * 0.029f, center = Offset(rCx + sp, rCy))
}

private fun DrawScope.drawDualScreenGlyph(tint: Color, cut: Color) {
    val w = size.width
    val h = size.height
    // Upper shell
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.22f, h * 0.08f),
        size = Size(w * 0.56f, h * 0.39f),
        cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
    )
    // Upper screen cutout
    drawRoundRect(
        color = cut,
        topLeft = Offset(w * 0.30f, h * 0.14f),
        size = Size(w * 0.40f, h * 0.27f),
        cornerRadius = CornerRadius(w * 0.025f, w * 0.025f),
    )
    // Lower shell
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.22f, h * 0.52f),
        size = Size(w * 0.56f, h * 0.40f),
        cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
    )
    // Lower center screen cutout
    drawRoundRect(
        color = cut,
        topLeft = Offset(w * 0.36f, h * 0.58f),
        size = Size(w * 0.28f, h * 0.27f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
    )
    // Small D-pad left
    val dCx = w * 0.29f
    val dCy = h * 0.72f
    drawRoundRect(cut, Offset(dCx - w * 0.015f, dCy - w * 0.045f), Size(w * 0.03f, w * 0.09f), CornerRadius(w * 0.01f, w * 0.01f))
    drawRoundRect(cut, Offset(dCx - w * 0.045f, dCy - w * 0.015f), Size(w * 0.09f, w * 0.03f), CornerRadius(w * 0.01f, w * 0.01f))
    // Small face buttons right
    drawCircle(cut, radius = w * 0.022f, center = Offset(w * 0.71f, h * 0.67f))
    drawCircle(cut, radius = w * 0.022f, center = Offset(w * 0.71f, h * 0.77f))
}

private fun DrawScope.drawArcadeStickGlyph(tint: Color, cut: Color) {
    val w = size.width
    val h = size.height
    // Joystick ball & shaft
    drawCircle(tint, radius = w * 0.11f, center = Offset(w * 0.29f, h * 0.24f))
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.255f, h * 0.32f),
        size = Size(w * 0.07f, h * 0.26f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f),
    )
    // Arcade console deck
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.08f, h * 0.54f),
        size = Size(w * 0.84f, h * 0.32f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
    )
    // 2x2 arcade buttons cutout
    drawCircle(cut, radius = w * 0.052f, center = Offset(w * 0.56f, h * 0.65f))
    drawCircle(cut, radius = w * 0.052f, center = Offset(w * 0.72f, h * 0.65f))
    drawCircle(cut, radius = w * 0.052f, center = Offset(w * 0.62f, h * 0.76f))
    drawCircle(cut, radius = w * 0.052f, center = Offset(w * 0.78f, h * 0.76f))
}
