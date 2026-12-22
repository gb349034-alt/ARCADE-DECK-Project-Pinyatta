package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.TileMediaType
import com.example.data.TileType
import com.example.ui.SearchDrawerEntry
import com.example.ui.components.SmallAppIcon
import com.example.ui.components.rememberArcadeImageLoader
import java.io.File
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ShowroomBgBottom
import com.example.ui.theme.ShowroomMuted
import com.example.ui.theme.ShowroomOutline
import com.example.ui.theme.ShowroomSubtle
import com.example.ui.theme.ShowroomSurface
import com.example.ui.theme.ShowroomSurfaceHigh
import com.example.ui.theme.ShowroomWhite

private val ALPHABET_BUTTONS: List<String> = listOf("ALL", "#") + ('A'..'Z').map { it.toString() }
private val SIDEBAR_ALPHA_FLAT: List<String> = listOf("All") + ('A'..'Z').map { it.toString() } + listOf("#")
private val SIDEBAR_ALPHA_ROWS: List<List<String>> = listOf(
    listOf("All", "A", "B", "C"),
    listOf("D", "E", "F", "G"),
    listOf("H", "I", "J", "K"),
    listOf("L", "M", "N", "O"),
    listOf("P", "Q", "R", "S"),
    listOf("T", "U", "V", "W"),
    listOf("X", "Y", "Z", "#"),
)
private val ConsoleBlue = Color(0xFF3B82F6)

private enum class SearchFocusZone {
    CLOSE,
    ALPHA,
    WEB,
    KEYBOARD,
    BANNER,
    GRID,
}

/**
 * Bridge connecting Activity-level dispatchKeyEvent / onGenericMotionEvent directly
 * to the in-window Search overlay so D-pad and analog joysticks always work 100% reliably.
 */
class SearchOverlayController {
    internal var onMove: ((deltaRow: Int, deltaCol: Int) -> Unit)? = null
    internal var onCycleLetter: ((delta: Int) -> Unit)? = null
    internal var onConfirm: (() -> Unit)? = null
    internal var onToggleKeyboard: (() -> Unit)? = null
    internal var onTriggerWebSearch: (() -> Unit)? = null
    internal var onHoldFocusedApp: (() -> Unit)? = null
    internal var onClearInputFocus: (() -> Unit)? = null
    internal var isInputFocused: Boolean = false

    fun move(deltaRow: Int, deltaCol: Int) {
        onMove?.invoke(deltaRow, deltaCol)
    }

    fun cycleLetter(delta: Int) {
        onCycleLetter?.invoke(delta)
    }

    fun confirm() {
        onConfirm?.invoke()
    }

    fun toggleKeyboard() {
        onToggleKeyboard?.invoke()
    }

    fun triggerWebSearch() {
        onTriggerWebSearch?.invoke()
    }

    fun holdFocusedApp() {
        onHoldFocusedApp?.invoke()
    }

    fun clearInputFocus() {
        onClearInputFocus?.invoke()
    }

    fun isTyping(): Boolean = isInputFocused

    internal fun clear() {
        onMove = null
        onCycleLetter = null
        onConfirm = null
        onToggleKeyboard = null
        onTriggerWebSearch = null
        onHoldFocusedApp = null
        onClearInputFocus = null
        isInputFocused = false
    }
}

/**
 * Draws a smooth, layered neon halo behind any focused or selected control.
 * Uses pure Compose Canvas drawBehind so it renders sharply across all Android API levels.
 */
private fun Modifier.searchHaloGlow(
    active: Boolean,
    color: Color,
    cornerRadius: Dp = 14.dp,
    intensity: Float = 1f,
    isSelectedSoft: Boolean = false,
): Modifier = drawBehind {
    if (!active && !isSelectedSoft) return@drawBehind
    val cr = cornerRadius.toPx()
    val alphaMul = if (active) intensity else intensity * 0.48f
    val layers = if (active) {
        listOf(
            14.dp.toPx() to 0.10f * alphaMul,
            8.dp.toPx() to 0.18f * alphaMul,
            4.dp.toPx() to 0.30f * alphaMul,
        )
    } else {
        listOf(
            8.dp.toPx() to 0.14f * alphaMul,
            3.5.dp.toPx() to 0.24f * alphaMul,
        )
    }
    layers.forEach { (spread, alpha) ->
        drawRoundRect(
            color = color.copy(alpha = alpha.coerceIn(0f, 1f)),
            topLeft = Offset(-spread, -spread),
            size = Size(size.width + spread * 2f, size.height + spread * 2f),
            cornerRadius = CornerRadius(cr + spread, cr + spread),
        )
    }
    if (active) {
        drawRoundRect(
            color = Color.White.copy(alpha = 0.38f),
            topLeft = Offset(-1.dp.toPx(), -1.dp.toPx()),
            size = Size(size.width + 2.dp.toPx(), size.height + 2.dp.toPx()),
            cornerRadius = CornerRadius(cr + 1.dp.toPx(), cr + 1.dp.toPx()),
            style = Stroke(width = 1.6.dp.toPx()),
        )
    }
}

/**
 * Optional Home Widgets Search overlay (rendered directly inside MainActivity's window — NOT a Dialog —
 * so D-pad, hat-switch, both analog joysticks, A/B/X/Y, and LB/RB all work seamlessly).
 */
@Composable
fun SearchWidgetOverlay(
    entries: List<SearchDrawerEntry>,
    useNewSearchStyle: Boolean,
    webSearchEnabled: Boolean,
    glowColor: Color = ArcadeCyan,
    tapToFocusEnabled: Boolean = false,
    controller: SearchOverlayController? = null,
    onLaunchEntry: (SearchDrawerEntry) -> Unit,
    onHoldEntry: (SearchDrawerEntry) -> Unit = {},
    onSearchWeb: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)
    val imageLoader = rememberArcadeImageLoader()
    if (useNewSearchStyle) {
        ConsoleGridSearchOverlay(
            entries = entries,
            webSearchEnabled = webSearchEnabled,
            glowColor = glowColor,
            tapToFocusEnabled = tapToFocusEnabled,
            imageLoader = imageLoader,
            controller = controller,
            onLaunchEntry = onLaunchEntry,
            onHoldEntry = onHoldEntry,
            onSearchWeb = onSearchWeb,
            onDismiss = onDismiss,
        )
    } else {
        ClassicSearchWidgetOverlay(
            entries = entries,
            webSearchEnabled = webSearchEnabled,
            glowColor = glowColor,
            tapToFocusEnabled = tapToFocusEnabled,
            imageLoader = imageLoader,
            controller = controller,
            onLaunchEntry = onLaunchEntry,
            onHoldEntry = onHoldEntry,
            onSearchWeb = onSearchWeb,
            onDismiss = onDismiss,
        )
    }
}

@Composable
internal fun SyncedDrawerIcon(
    entry: SearchDrawerEntry,
    size: Dp,
    imageLoader: ImageLoader? = null,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val useCustomMedia = (entry.mediaType == TileMediaType.IMAGE || entry.mediaType == TileMediaType.GIF) &&
        !entry.mediaPath.isNullOrBlank()
    val customMediaExists = remember(entry.mediaPath, useCustomMedia) {
        useCustomMedia && File(entry.mediaPath!!).exists()
    }
    val customIconExists = remember(entry.iconPath) {
        !entry.iconPath.isNullOrBlank() && File(entry.iconPath).exists()
    }
    when {
        customMediaExists -> {
            val activeLoader = imageLoader ?: rememberArcadeImageLoader()
            val req = remember(entry.mediaPath, context) {
                ImageRequest.Builder(context)
                    .data(File(entry.mediaPath!!))
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = req,
                imageLoader = activeLoader,
                contentDescription = entry.label,
                contentScale = ContentScale.Crop,
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(cornerRadius)),
            )
        }
        customIconExists -> {
            val req = remember(entry.iconPath, context) {
                ImageRequest.Builder(context)
                    .data(File(entry.iconPath!!))
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = req,
                contentDescription = entry.label,
                contentScale = ContentScale.Crop,
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(cornerRadius)),
            )
        }
        entry.tileType == TileType.WEBSITE -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(ShowroomSurfaceHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = entry.label,
                    tint = ArcadeCyan,
                    modifier = Modifier.size(size * 0.56f),
                )
            }
        }
        else -> {
            SmallAppIcon(
                drawable = entry.appIcon,
                cachedIconPath = if (entry.iconPackPackage.isNullOrBlank()) entry.cachedIconPath else null,
                contentDescription = entry.label,
                size = size,
                cornerRadius = cornerRadius,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun WebSearchActionBanner(
    query: String,
    accentColor: Color,
    isFocused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1.0f,
        animationSpec = tween(120),
        label = "webBannerScale",
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isFocused) accentColor.copy(alpha = 0.34f) else accentColor.copy(alpha = 0.18f),
        border = BorderStroke(
            width = if (isFocused) 2.2.dp else 1.2.dp,
            color = if (isFocused) Color.White else accentColor.copy(alpha = 0.7f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (isFocused) 4f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .searchHaloGlow(active = isFocused, color = accentColor, cornerRadius = 14.dp, intensity = 1.1f)
            .clickable(onClick = onClick)
            .testTag("search_web_banner_button"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = if (isFocused) 0.55f else 0.28f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = "Search web",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = if (query.isBlank()) "Search the web" else "Search web for \"$query\"",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isFocused) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.92f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun GlowingConsolePill(
    label: String,
    isFocused: Boolean,
    isActive: Boolean,
    accentColor: Color,
    leadingIcon: @Composable (() -> Unit)? = null,
    height: Dp = 46.dp,
    fillMaxWidth: Boolean = false,
    testTag: String,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1.0f,
        animationSpec = tween(120),
        label = "pillScale",
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused -> accentColor.copy(alpha = 0.85f)
            isActive -> accentColor.copy(alpha = 0.36f)
            else -> Color.White.copy(alpha = 0.09f)
        },
        animationSpec = tween(120),
        label = "pillBg",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused -> Color.White
            isActive -> accentColor
            else -> Color.White.copy(alpha = 0.16f)
        },
        animationSpec = tween(120),
        label = "pillBorder",
    )
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = bgColor,
        border = BorderStroke(width = if (isFocused) 2.dp else 1.dp, color = borderColor),
        modifier = Modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .height(height)
            .zIndex(if (isFocused) 5f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .searchHaloGlow(
                active = isFocused,
                isSelectedSoft = isActive && !isFocused,
                color = accentColor,
                cornerRadius = 13.dp,
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isFocused || isActive) FontWeight.Bold else FontWeight.SemiBold,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ConsoleGridSearchOverlay(
    entries: List<SearchDrawerEntry>,
    webSearchEnabled: Boolean,
    glowColor: Color,
    tapToFocusEnabled: Boolean,
    imageLoader: ImageLoader,
    controller: SearchOverlayController?,
    onLaunchEntry: (SearchDrawerEntry) -> Unit,
    onHoldEntry: (SearchDrawerEntry) -> Unit,
    onSearchWeb: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var showKeyboardBar by remember { mutableStateOf(false) }
    var selectedLetter by remember { mutableStateOf("All") }
    var focusZone by remember { mutableStateOf(SearchFocusZone.GRID) }
    var focusedAlphaIndex by remember { mutableIntStateOf(0) }
    var focusedGridIndex by remember { mutableIntStateOf(0) }
    var inputFocused by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val gridState = rememberLazyGridState()
    val alphaStripScroll = rememberScrollState()
    val accent = remember(glowColor) {
        if (glowColor == Color.Transparent) ArcadeCyan else glowColor
    }

    val filteredApps = remember(entries, query, selectedLetter) {
        entries.filter { app ->
            val matchesLetter = when (selectedLetter) {
                "All" -> true
                "#" -> app.label.firstOrNull()?.isLetter() != true
                else -> app.label.startsWith(selectedLetter, ignoreCase = true)
            }
            val matchesQuery = query.isBlank() ||
                app.label.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
            matchesLetter && matchesQuery
        }
    }

    val clampedGridIndex = if (filteredApps.isEmpty()) 0 else focusedGridIndex.coerceIn(0, filteredApps.lastIndex)
    val focusedApp = filteredApps.getOrNull(clampedGridIndex)

    LaunchedEffect(filteredApps.size, selectedLetter, query) {
        focusedGridIndex = 0
        if (filteredApps.isEmpty() && focusZone == SearchFocusZone.GRID) {
            focusZone = SearchFocusZone.ALPHA
        }
    }

    LaunchedEffect(clampedGridIndex, focusZone, filteredApps.size) {
        if (focusZone == SearchFocusZone.GRID && filteredApps.isNotEmpty()) {
            runCatching { gridState.animateScrollToItem(clampedGridIndex) }
        }
    }

    LaunchedEffect(focusedAlphaIndex, focusZone) {
        if (focusZone == SearchFocusZone.ALPHA && alphaStripScroll.maxValue > 0) {
            val ratio = focusedAlphaIndex.toFloat() / (SIDEBAR_ALPHA_FLAT.lastIndex).coerceAtLeast(1)
            runCatching { alphaStripScroll.animateScrollTo((alphaStripScroll.maxValue * ratio).toInt()) }
        }
    }

    fun selectLetterAt(index: Int) {
        val safeIdx = index.coerceIn(0, SIDEBAR_ALPHA_FLAT.lastIndex)
        focusedAlphaIndex = safeIdx
        val letter = SIDEBAR_ALPHA_FLAT[safeIdx]
        selectedLetter = letter
        if (letter != "All") query = ""
    }

    DisposableEffect(controller) {
        onDispose { controller?.clear() }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xEB0B0F1A), Color(0xF2111624)),
                ),
            )
            .clickable(enabled = false) {}
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("search_widget_new_overlay"),
    ) {
        val isPortrait = maxWidth < 560.dp
        val gridColumns = if (isPortrait) 4 else 6
        val hasBanner = webSearchEnabled && query.isNotBlank()

        SideEffect {
            if (controller != null) {
                controller.isInputFocused = inputFocused
                controller.onClearInputFocus = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
                controller.onCycleLetter = { delta ->
                    selectLetterAt((focusedAlphaIndex + delta).mod(SIDEBAR_ALPHA_FLAT.size))
                    focusZone = SearchFocusZone.ALPHA
                }
                controller.onToggleKeyboard = {
                    showKeyboardBar = !showKeyboardBar
                    focusZone = SearchFocusZone.KEYBOARD
                    if (showKeyboardBar) {
                        runCatching { searchFocusRequester.requestFocus() }
                        keyboardController?.show()
                    } else {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                }
                controller.onTriggerWebSearch = {
                    if (webSearchEnabled) {
                        if (query.isNotBlank()) onSearchWeb(query)
                        else {
                            showKeyboardBar = true
                            focusZone = SearchFocusZone.WEB
                            runCatching { searchFocusRequester.requestFocus() }
                            keyboardController?.show()
                        }
                    }
                }
                controller.onHoldFocusedApp = {
                    if (focusZone == SearchFocusZone.GRID) {
                        focusedApp?.let(onHoldEntry)
                    } else {
                        focusedApp?.let(onHoldEntry)
                    }
                }
                controller.onConfirm = {
                    when (focusZone) {
                        SearchFocusZone.CLOSE -> onDismiss()
                        SearchFocusZone.ALPHA -> selectLetterAt(focusedAlphaIndex)
                        SearchFocusZone.WEB -> {
                            if (query.isNotBlank()) onSearchWeb(query)
                            else {
                                showKeyboardBar = true
                                runCatching { searchFocusRequester.requestFocus() }
                                keyboardController?.show()
                            }
                        }
                        SearchFocusZone.KEYBOARD -> {
                            showKeyboardBar = !showKeyboardBar
                            if (showKeyboardBar) {
                                runCatching { searchFocusRequester.requestFocus() }
                                keyboardController?.show()
                            } else {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            }
                        }
                        SearchFocusZone.BANNER -> onSearchWeb(query)
                        SearchFocusZone.GRID -> focusedApp?.let(onLaunchEntry)
                    }
                }
                controller.onMove = { deltaRow, deltaCol ->
                    if (deltaCol < 0) {
                        if (isPortrait) {
                            when (focusZone) {
                                SearchFocusZone.GRID -> {
                                    if (clampedGridIndex > 0) focusedGridIndex = clampedGridIndex - 1
                                    else focusedGridIndex = filteredApps.lastIndex.coerceAtLeast(0)
                                }
                                SearchFocusZone.ALPHA -> selectLetterAt((focusedAlphaIndex - 1).mod(SIDEBAR_ALPHA_FLAT.size))
                                SearchFocusZone.KEYBOARD -> focusZone = if (webSearchEnabled) SearchFocusZone.WEB else SearchFocusZone.CLOSE
                                SearchFocusZone.WEB -> focusZone = SearchFocusZone.CLOSE
                                else -> Unit
                            }
                        } else {
                            when (focusZone) {
                                SearchFocusZone.GRID -> {
                                    if (clampedGridIndex % gridColumns == 0) {
                                        focusZone = SearchFocusZone.ALPHA
                                    } else {
                                        focusedGridIndex = clampedGridIndex - 1
                                    }
                                }
                                SearchFocusZone.ALPHA -> {
                                    if (focusedAlphaIndex % 4 > 0) focusedAlphaIndex -= 1
                                }
                                else -> Unit
                            }
                        }
                    } else if (deltaCol > 0) {
                        if (isPortrait) {
                            when (focusZone) {
                                SearchFocusZone.GRID -> {
                                    if (filteredApps.isNotEmpty()) focusedGridIndex = (clampedGridIndex + 1).mod(filteredApps.size)
                                }
                                SearchFocusZone.ALPHA -> selectLetterAt((focusedAlphaIndex + 1).mod(SIDEBAR_ALPHA_FLAT.size))
                                SearchFocusZone.CLOSE -> focusZone = if (webSearchEnabled) SearchFocusZone.WEB else SearchFocusZone.KEYBOARD
                                SearchFocusZone.WEB -> focusZone = SearchFocusZone.KEYBOARD
                                else -> Unit
                            }
                        } else {
                            when (focusZone) {
                                SearchFocusZone.GRID -> {
                                    if (clampedGridIndex < filteredApps.lastIndex) focusedGridIndex = clampedGridIndex + 1
                                }
                                SearchFocusZone.ALPHA -> {
                                    if (focusedAlphaIndex % 4 < 3 && focusedAlphaIndex < SIDEBAR_ALPHA_FLAT.lastIndex) {
                                        focusedAlphaIndex += 1
                                    } else if (filteredApps.isNotEmpty()) {
                                        focusZone = SearchFocusZone.GRID
                                    }
                                }
                                SearchFocusZone.CLOSE,
                                SearchFocusZone.WEB,
                                SearchFocusZone.KEYBOARD -> {
                                    if (filteredApps.isNotEmpty()) focusZone = SearchFocusZone.GRID
                                }
                                else -> Unit
                            }
                        }
                    } else if (deltaRow < 0) {
                        if (isPortrait) {
                            when (focusZone) {
                                SearchFocusZone.GRID -> {
                                    if (clampedGridIndex >= gridColumns) focusedGridIndex = clampedGridIndex - gridColumns
                                    else focusZone = SearchFocusZone.ALPHA
                                }
                                SearchFocusZone.ALPHA -> focusZone = if (hasBanner) SearchFocusZone.BANNER else SearchFocusZone.CLOSE
                                SearchFocusZone.BANNER -> focusZone = SearchFocusZone.CLOSE
                                else -> Unit
                            }
                        } else {
                            when (focusZone) {
                                SearchFocusZone.GRID -> {
                                    if (clampedGridIndex >= gridColumns) focusedGridIndex = clampedGridIndex - gridColumns
                                    else if (hasBanner) focusZone = SearchFocusZone.BANNER
                                }
                                SearchFocusZone.ALPHA -> {
                                    if (focusedAlphaIndex >= 4) focusedAlphaIndex -= 4
                                    else focusZone = SearchFocusZone.CLOSE
                                }
                                SearchFocusZone.WEB -> {
                                    focusedAlphaIndex = SIDEBAR_ALPHA_FLAT.lastIndex
                                    focusZone = SearchFocusZone.ALPHA
                                }
                                SearchFocusZone.KEYBOARD -> {
                                    if (webSearchEnabled) focusZone = SearchFocusZone.WEB
                                    else {
                                        focusedAlphaIndex = SIDEBAR_ALPHA_FLAT.lastIndex
                                        focusZone = SearchFocusZone.ALPHA
                                    }
                                }
                                else -> Unit
                            }
                        }
                    } else if (deltaRow > 0) {
                        if (isPortrait) {
                            when (focusZone) {
                                SearchFocusZone.CLOSE,
                                SearchFocusZone.WEB,
                                SearchFocusZone.KEYBOARD -> focusZone = if (hasBanner) SearchFocusZone.BANNER else SearchFocusZone.ALPHA
                                SearchFocusZone.BANNER -> focusZone = SearchFocusZone.ALPHA
                                SearchFocusZone.ALPHA -> if (filteredApps.isNotEmpty()) focusZone = SearchFocusZone.GRID
                                SearchFocusZone.GRID -> {
                                    val next = clampedGridIndex + gridColumns
                                    if (next <= filteredApps.lastIndex) focusedGridIndex = next
                                }
                            }
                        } else {
                            when (focusZone) {
                                SearchFocusZone.CLOSE -> {
                                    focusedAlphaIndex = 0
                                    focusZone = SearchFocusZone.ALPHA
                                }
                                SearchFocusZone.ALPHA -> {
                                    if (focusedAlphaIndex + 4 <= SIDEBAR_ALPHA_FLAT.lastIndex) {
                                        focusedAlphaIndex += 4
                                    } else {
                                        focusZone = if (webSearchEnabled) SearchFocusZone.WEB else SearchFocusZone.KEYBOARD
                                    }
                                }
                                SearchFocusZone.WEB -> focusZone = SearchFocusZone.KEYBOARD
                                SearchFocusZone.BANNER -> if (filteredApps.isNotEmpty()) focusZone = SearchFocusZone.GRID
                                SearchFocusZone.GRID -> {
                                    val next = clampedGridIndex + gridColumns
                                    if (next <= filteredApps.lastIndex) focusedGridIndex = next
                                }
                                else -> Unit
                            }
                        }
                    }
                }
            }
        }

        if (isPortrait) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val closeFocused = focusZone == SearchFocusZone.CLOSE
                    val closeScale by animateFloatAsState(
                        targetValue = if (closeFocused) 1.06f else 1.0f,
                        animationSpec = tween(120),
                        label = "pCloseScale",
                    )
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = ConsoleBlue,
                        border = if (closeFocused) BorderStroke(2.2.dp, Color.White) else null,
                        modifier = Modifier
                            .height(48.dp)
                            .graphicsLayer {
                                scaleX = closeScale
                                scaleY = closeScale
                            }
                            .searchHaloGlow(active = closeFocused, color = ConsoleBlue, cornerRadius = 24.dp)
                            .clickable(onClick = onDismiss)
                            .testTag("search_widget_close_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("B", color = ConsoleBlue, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Close", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    if (webSearchEnabled) {
                        GlowingConsolePill(
                            label = "Web",
                            isFocused = focusZone == SearchFocusZone.WEB,
                            isActive = query.isNotBlank(),
                            accentColor = ConsoleBlue,
                            height = 48.dp,
                            leadingIcon = {
                                Icon(Icons.Rounded.Language, contentDescription = "Search Web", tint = Color.White, modifier = Modifier.size(18.dp))
                            },
                            testTag = "search_web_button",
                            onClick = {
                                focusZone = SearchFocusZone.WEB
                                if (query.isNotBlank()) onSearchWeb(query)
                                else {
                                    showKeyboardBar = true
                                    runCatching { searchFocusRequester.requestFocus() }
                                    keyboardController?.show()
                                }
                            },
                        )
                    }
                    GlowingConsolePill(
                        label = "Type",
                        isFocused = focusZone == SearchFocusZone.KEYBOARD,
                        isActive = showKeyboardBar,
                        accentColor = accent,
                        height = 48.dp,
                        leadingIcon = {
                            Icon(Icons.Rounded.Keyboard, contentDescription = "Keyboard Search", tint = Color.White, modifier = Modifier.size(18.dp))
                        },
                        testTag = "search_keyboard_button",
                        onClick = {
                            focusZone = SearchFocusZone.KEYBOARD
                            showKeyboardBar = !showKeyboardBar
                            if (showKeyboardBar) {
                                runCatching { searchFocusRequester.requestFocus() }
                                keyboardController?.show()
                            } else {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            }
                        },
                    )
                }

                if (showKeyboardBar) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            if (it.isNotBlank() && selectedLetter != "All") selectedLetter = "All"
                        },
                        placeholder = {
                            Text(
                                if (webSearchEnabled) "Search apps or web…" else "Search apps…",
                                color = ShowroomSubtle,
                            )
                        },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = accent) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = Color.White)
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                val first = filteredApps.firstOrNull()
                                when {
                                    first != null -> onLaunchEntry(first)
                                    webSearchEnabled && query.isNotBlank() -> onSearchWeb(query)
                                }
                            },
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedContainerColor = Color(0xCC1A1F2E),
                            unfocusedContainerColor = Color(0xCC1A1F2E),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = accent,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .searchHaloGlow(active = inputFocused, color = accent, cornerRadius = 14.dp, intensity = 0.85f)
                            .onFocusChanged { inputFocused = it.isFocused }
                            .focusRequester(searchFocusRequester)
                            .testTag("search_widget_input"),
                    )
                }

                if (hasBanner) {
                    WebSearchActionBanner(
                        query = query,
                        accentColor = ConsoleBlue,
                        isFocused = focusZone == SearchFocusZone.BANNER,
                        onClick = { onSearchWeb(query) },
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(alphaStripScroll)
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SIDEBAR_ALPHA_FLAT.forEachIndexed { idx, letter ->
                        val selected = selectedLetter == letter
                        val isFocused = focusZone == SearchFocusZone.ALPHA && focusedAlphaIndex == idx
                        val letterScale by animateFloatAsState(
                            targetValue = if (isFocused) 1.12f else if (selected) 1.05f else 1.0f,
                            animationSpec = tween(110),
                            label = "pAlphaScale",
                        )
                        Surface(
                            shape = RoundedCornerShape(11.dp),
                            color = when {
                                isFocused -> accent
                                selected -> ConsoleBlue
                                else -> Color(0xD91A1F2E)
                            },
                            border = BorderStroke(
                                width = if (isFocused) 2.dp else 1.dp,
                                color = when {
                                    isFocused -> Color.White
                                    selected -> accent.copy(alpha = 0.85f)
                                    else -> Color.White.copy(alpha = 0.14f)
                                },
                            ),
                            modifier = Modifier
                                .height(44.dp)
                                .zIndex(if (isFocused) 5f else if (selected) 2f else 0f)
                                .graphicsLayer {
                                    scaleX = letterScale
                                    scaleY = letterScale
                                }
                                .searchHaloGlow(
                                    active = isFocused,
                                    isSelectedSoft = selected && !isFocused,
                                    color = if (isFocused) accent else ConsoleBlue,
                                    cornerRadius = 11.dp,
                                    intensity = 1.05f,
                                )
                                .clickable {
                                    focusZone = SearchFocusZone.ALPHA
                                    selectLetterAt(idx)
                                }
                                .testTag("search_alpha_${letter.uppercase()}"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = if (letter == "All") 14.dp else 13.dp),
                            ) {
                                Text(
                                    text = letter,
                                    color = if (isFocused) ShowroomBgBottom else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected || isFocused) FontWeight.ExtraBold else FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                if (filteredApps.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No apps found", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.7f))
                    }
                } else {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(filteredApps, key = { _, it -> it.uniqueKey }) { index, app ->
                            val isFocused = focusZone == SearchFocusZone.GRID && index == clampedGridIndex
                            GlowingConsoleAppTile(
                                entry = app,
                                isFocused = isFocused,
                                accentColor = accent,
                                imageLoader = imageLoader,
                                onClick = {
                                    if (tapToFocusEnabled && !isFocused) {
                                        focusZone = SearchFocusZone.GRID
                                        focusedGridIndex = index
                                    } else {
                                        focusZone = SearchFocusZone.GRID
                                        focusedGridIndex = index
                                        onLaunchEntry(app)
                                    }
                                },
                                onLongClick = {
                                    focusZone = SearchFocusZone.GRID
                                    focusedGridIndex = index
                                    onHoldEntry(app)
                                },
                            )
                        }
                    }

                    if (focusedApp != null) {
                        FocusedAppBadge(
                            label = focusedApp.label,
                            accentColor = accent,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                    }
                }
            }
        } else {
            // Landscape console handheld layout with luminous sidebar & glowing app grid
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(
                    modifier = Modifier
                        .width(204.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xD6141926))
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val closeFocused = focusZone == SearchFocusZone.CLOSE
                    val closeScale by animateFloatAsState(
                        targetValue = if (closeFocused) 1.05f else 1.0f,
                        animationSpec = tween(120),
                        label = "lCloseScale",
                    )
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = ConsoleBlue,
                        border = if (closeFocused) BorderStroke(2.2.dp, Color.White) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .zIndex(if (closeFocused) 5f else 0f)
                            .graphicsLayer {
                                scaleX = closeScale
                                scaleY = closeScale
                            }
                            .searchHaloGlow(active = closeFocused, color = ConsoleBlue, cornerRadius = 24.dp, intensity = 1.05f)
                            .clickable(onClick = onDismiss)
                            .testTag("search_widget_close_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("B", color = ConsoleBlue, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Close", color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        var flatIdx = 0
                        SIDEBAR_ALPHA_ROWS.forEach { rowLetters ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                rowLetters.forEach { letter ->
                                    val thisIdx = flatIdx++
                                    val selected = selectedLetter == letter
                                    val isFocused = focusZone == SearchFocusZone.ALPHA && focusedAlphaIndex == thisIdx
                                    val lScale by animateFloatAsState(
                                        targetValue = if (isFocused) 1.12f else if (selected) 1.04f else 1.0f,
                                        animationSpec = tween(110),
                                        label = "lAlphaScale",
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .zIndex(if (isFocused) 5f else if (selected) 2f else 0f)
                                            .graphicsLayer {
                                                scaleX = lScale
                                                scaleY = lScale
                                            }
                                            .searchHaloGlow(
                                                active = isFocused,
                                                isSelectedSoft = selected && !isFocused,
                                                color = if (isFocused) accent else ConsoleBlue,
                                                cornerRadius = 9.dp,
                                                intensity = 0.95f,
                                            )
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(
                                                when {
                                                    isFocused -> accent
                                                    selected -> ConsoleBlue
                                                    else -> Color.White.copy(alpha = 0.05f)
                                                },
                                            )
                                            .border(
                                                width = if (isFocused) 1.8.dp else if (selected) 1.dp else 0.dp,
                                                color = when {
                                                    isFocused -> Color.White
                                                    selected -> accent.copy(alpha = 0.85f)
                                                    else -> Color.Transparent
                                                },
                                                shape = RoundedCornerShape(9.dp),
                                            )
                                            .clickable {
                                                focusZone = SearchFocusZone.ALPHA
                                                selectLetterAt(thisIdx)
                                            }
                                            .testTag("search_alpha_${letter.uppercase()}"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = letter,
                                            color = when {
                                                isFocused -> ShowroomBgBottom
                                                selected -> Color.White
                                                else -> Color.White.copy(alpha = 0.85f)
                                            },
                                            fontSize = if (letter == "All") 11.5.sp else 13.sp,
                                            fontWeight = if (selected || isFocused) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (webSearchEnabled) {
                        GlowingConsolePill(
                            label = "Search Web",
                            isFocused = focusZone == SearchFocusZone.WEB,
                            isActive = query.isNotBlank(),
                            accentColor = ConsoleBlue,
                            fillMaxWidth = true,
                            height = 44.dp,
                            leadingIcon = {
                                Icon(Icons.Rounded.Language, contentDescription = "Search Web", tint = Color.White, modifier = Modifier.size(18.dp))
                            },
                            testTag = "search_web_button",
                            onClick = {
                                focusZone = SearchFocusZone.WEB
                                if (query.isNotBlank()) onSearchWeb(query)
                                else {
                                    showKeyboardBar = true
                                    runCatching { searchFocusRequester.requestFocus() }
                                    keyboardController?.show()
                                }
                            },
                        )
                    }

                    GlowingConsolePill(
                        label = "Keyboard",
                        isFocused = focusZone == SearchFocusZone.KEYBOARD,
                        isActive = showKeyboardBar,
                        accentColor = accent,
                        fillMaxWidth = true,
                        height = 44.dp,
                        leadingIcon = {
                            Icon(Icons.Rounded.Keyboard, contentDescription = "Keyboard Search", tint = Color.White, modifier = Modifier.size(18.dp))
                        },
                        testTag = "search_keyboard_button",
                        onClick = {
                            focusZone = SearchFocusZone.KEYBOARD
                            showKeyboardBar = !showKeyboardBar
                            if (showKeyboardBar) {
                                runCatching { searchFocusRequester.requestFocus() }
                                keyboardController?.show()
                            } else {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            }
                        },
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    if (showKeyboardBar) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = {
                                query = it
                                if (it.isNotBlank() && selectedLetter != "All") selectedLetter = "All"
                            },
                            placeholder = {
                                Text(
                                    if (webSearchEnabled) "Search apps or web…" else "Search apps…",
                                    color = ShowroomSubtle,
                                )
                            },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = accent) },
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(onClick = { query = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = Color.White)
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    val first = filteredApps.firstOrNull()
                                    when {
                                        first != null -> onLaunchEntry(first)
                                        webSearchEnabled && query.isNotBlank() -> onSearchWeb(query)
                                    }
                                },
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedContainerColor = Color(0xCC1A1F2E),
                                unfocusedContainerColor = Color(0xCC1A1F2E),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = accent,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .searchHaloGlow(active = inputFocused, color = accent, cornerRadius = 14.dp, intensity = 0.85f)
                                .onFocusChanged { inputFocused = it.isFocused }
                                .focusRequester(searchFocusRequester)
                                .testTag("search_widget_input"),
                        )
                    }

                    if (hasBanner) {
                        WebSearchActionBanner(
                            query = query,
                            accentColor = ConsoleBlue,
                            isFocused = focusZone == SearchFocusZone.BANNER,
                            onClick = { onSearchWeb(query) },
                            modifier = Modifier.padding(bottom = 10.dp),
                        )
                    }

                    if (filteredApps.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No apps found", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.7f))
                        }
                    } else {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            LazyVerticalGrid(
                                state = gridState,
                                columns = GridCells.Fixed(6),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                itemsIndexed(filteredApps, key = { _, it -> it.uniqueKey }) { index, app ->
                                    val isFocused = focusZone == SearchFocusZone.GRID && index == clampedGridIndex
                                    GlowingConsoleAppTile(
                                        entry = app,
                                        isFocused = isFocused,
                                        accentColor = accent,
                                        imageLoader = imageLoader,
                                        onClick = {
                                            if (tapToFocusEnabled && !isFocused) {
                                                focusZone = SearchFocusZone.GRID
                                                focusedGridIndex = index
                                            } else {
                                                focusZone = SearchFocusZone.GRID
                                                focusedGridIndex = index
                                                onLaunchEntry(app)
                                            }
                                        },
                                        onLongClick = {
                                            focusZone = SearchFocusZone.GRID
                                            focusedGridIndex = index
                                            onHoldEntry(app)
                                        },
                                    )
                                }
                            }
                        }

                        if (focusedApp != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            FocusedAppBadge(
                                label = focusedApp.label,
                                accentColor = accent,
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GlowingConsoleAppTile(
    entry: SearchDrawerEntry,
    isFocused: Boolean,
    accentColor: Color,
    imageLoader: ImageLoader,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.11f else 1.0f,
        animationSpec = tween(120),
        label = "consoleTileScale",
    )
    BoxWithConstraints(
        modifier = Modifier
            .aspectRatio(1f)
            .zIndex(if (isFocused) 6f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .searchHaloGlow(
                active = isFocused,
                color = accentColor,
                cornerRadius = 14.dp,
                intensity = 1.2f,
            )
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isFocused) Color(0xFF28344E) else Color(0xCC1C2435),
            )
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .testTag("search_result_${entry.uniqueKey}"),
        contentAlignment = Alignment.Center,
    ) {
        SyncedDrawerIcon(
            entry = entry,
            size = (maxWidth * 0.72f).coerceIn(36.dp, 76.dp),
            imageLoader = imageLoader,
        )
    }
}

@Composable
private fun FocusedAppBadge(
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = Color(0xE6141926),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.85f)),
        modifier = modifier
            .searchHaloGlow(active = false, isSelectedSoft = true, color = accentColor, cornerRadius = 24.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .widthIn(max = 320.dp)
                .padding(horizontal = 18.dp, vertical = 7.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ClassicSearchWidgetOverlay(
    entries: List<SearchDrawerEntry>,
    webSearchEnabled: Boolean,
    glowColor: Color,
    tapToFocusEnabled: Boolean,
    imageLoader: ImageLoader,
    controller: SearchOverlayController?,
    onLaunchEntry: (SearchDrawerEntry) -> Unit,
    onHoldEntry: (SearchDrawerEntry) -> Unit,
    onSearchWeb: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selectedLetter by remember { mutableStateOf("ALL") }
    var focusZone by remember { mutableStateOf(SearchFocusZone.GRID) }
    var focusedAlphaIndex by remember { mutableIntStateOf(0) }
    var focusedGridIndex by remember { mutableIntStateOf(0) }
    var inputFocused by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val gridState = rememberLazyGridState()
    val alphaScroll = rememberScrollState()
    val accent = remember(glowColor) {
        if (glowColor == Color.Transparent) ArcadeCyan else glowColor
    }

    val filteredApps = remember(entries, query, selectedLetter) {
        entries.filter { app ->
            val matchesLetter = when (selectedLetter) {
                "ALL" -> true
                "#" -> app.label.firstOrNull()?.isLetter() != true
                else -> app.label.startsWith(selectedLetter, ignoreCase = true)
            }
            val matchesQuery = query.isBlank() ||
                app.label.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
            matchesLetter && matchesQuery
        }
    }

    val clampedGridIndex = if (filteredApps.isEmpty()) 0 else focusedGridIndex.coerceIn(0, filteredApps.lastIndex)

    LaunchedEffect(filteredApps.size, selectedLetter, query) {
        focusedGridIndex = 0
        if (filteredApps.isEmpty() && focusZone == SearchFocusZone.GRID) {
            focusZone = SearchFocusZone.ALPHA
        }
    }

    LaunchedEffect(clampedGridIndex, focusZone, filteredApps.size) {
        if (focusZone == SearchFocusZone.GRID && filteredApps.isNotEmpty()) {
            runCatching { gridState.animateScrollToItem(clampedGridIndex) }
        }
    }

    LaunchedEffect(focusedAlphaIndex, focusZone) {
        if (focusZone == SearchFocusZone.ALPHA && alphaScroll.maxValue > 0) {
            val ratio = focusedAlphaIndex.toFloat() / (ALPHABET_BUTTONS.lastIndex).coerceAtLeast(1)
            runCatching { alphaScroll.animateScrollTo((alphaScroll.maxValue * ratio).toInt()) }
        }
    }

    fun selectLetterAt(idx: Int) {
        val safeIdx = idx.coerceIn(0, ALPHABET_BUTTONS.lastIndex)
        focusedAlphaIndex = safeIdx
        val letter = ALPHABET_BUTTONS[safeIdx]
        selectedLetter = letter
        if (letter != "ALL") query = ""
    }

    DisposableEffect(controller) {
        onDispose { controller?.clear() }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC2090B10))
            .clickable(onClick = onDismiss)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        val isPortrait = maxWidth < 560.dp
        val gridColumns = if (isPortrait) 3 else 5
        val hasBanner = webSearchEnabled && query.isNotBlank()

        SideEffect {
            if (controller != null) {
                controller.isInputFocused = inputFocused
                controller.onClearInputFocus = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
                controller.onCycleLetter = { delta ->
                    selectLetterAt((focusedAlphaIndex + delta).mod(ALPHABET_BUTTONS.size))
                    focusZone = SearchFocusZone.ALPHA
                }
                controller.onToggleKeyboard = {
                    focusZone = SearchFocusZone.KEYBOARD
                    runCatching { searchFocusRequester.requestFocus() }
                    keyboardController?.show()
                }
                controller.onTriggerWebSearch = {
                    if (webSearchEnabled) onSearchWeb(query)
                }
                controller.onHoldFocusedApp = {
                    filteredApps.getOrNull(clampedGridIndex)?.let(onHoldEntry)
                }
                controller.onConfirm = {
                    when (focusZone) {
                        SearchFocusZone.CLOSE -> onDismiss()
                        SearchFocusZone.ALPHA -> selectLetterAt(focusedAlphaIndex)
                        SearchFocusZone.WEB -> onSearchWeb(query)
                        SearchFocusZone.KEYBOARD -> {
                            runCatching { searchFocusRequester.requestFocus() }
                            keyboardController?.show()
                        }
                        SearchFocusZone.BANNER -> onSearchWeb(query)
                        SearchFocusZone.GRID -> filteredApps.getOrNull(clampedGridIndex)?.let(onLaunchEntry)
                    }
                }
                controller.onMove = { deltaRow, deltaCol ->
                    if (deltaCol < 0) {
                        when (focusZone) {
                            SearchFocusZone.GRID -> {
                                if (filteredApps.isNotEmpty()) focusedGridIndex = (clampedGridIndex - 1).mod(filteredApps.size)
                            }
                            SearchFocusZone.ALPHA -> selectLetterAt((focusedAlphaIndex - 1).mod(ALPHABET_BUTTONS.size))
                            SearchFocusZone.CLOSE -> focusZone = SearchFocusZone.KEYBOARD
                            SearchFocusZone.KEYBOARD -> if (webSearchEnabled) focusZone = SearchFocusZone.WEB
                            else -> Unit
                        }
                    } else if (deltaCol > 0) {
                        when (focusZone) {
                            SearchFocusZone.GRID -> {
                                if (filteredApps.isNotEmpty()) focusedGridIndex = (clampedGridIndex + 1).mod(filteredApps.size)
                            }
                            SearchFocusZone.ALPHA -> selectLetterAt((focusedAlphaIndex + 1).mod(ALPHABET_BUTTONS.size))
                            SearchFocusZone.WEB -> focusZone = SearchFocusZone.KEYBOARD
                            SearchFocusZone.KEYBOARD -> focusZone = SearchFocusZone.CLOSE
                            else -> Unit
                        }
                    } else if (deltaRow < 0) {
                        when (focusZone) {
                            SearchFocusZone.GRID -> {
                                if (clampedGridIndex >= gridColumns) focusedGridIndex = clampedGridIndex - gridColumns
                                else focusZone = SearchFocusZone.ALPHA
                            }
                            SearchFocusZone.ALPHA -> focusZone = if (hasBanner) SearchFocusZone.BANNER else SearchFocusZone.KEYBOARD
                            SearchFocusZone.BANNER -> focusZone = SearchFocusZone.KEYBOARD
                            else -> Unit
                        }
                    } else if (deltaRow > 0) {
                        when (focusZone) {
                            SearchFocusZone.WEB,
                            SearchFocusZone.KEYBOARD,
                            SearchFocusZone.CLOSE -> focusZone = if (hasBanner) SearchFocusZone.BANNER else SearchFocusZone.ALPHA
                            SearchFocusZone.BANNER -> focusZone = SearchFocusZone.ALPHA
                            SearchFocusZone.ALPHA -> if (filteredApps.isNotEmpty()) focusZone = SearchFocusZone.GRID
                            SearchFocusZone.GRID -> {
                                val next = clampedGridIndex + gridColumns
                                if (next <= filteredApps.lastIndex) focusedGridIndex = next
                            }
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ShowroomSurface.copy(alpha = 0.97f),
            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth(if (isPortrait) 0.98f else 0.92f)
                .widthIn(max = 780.dp)
                .heightIn(max = if (isPortrait) 620.dp else 390.dp)
                .fillMaxHeight(if (isPortrait) 0.84f else 0.92f)
                .clickable(enabled = false) {}
                .testTag("search_widget_overlay"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isPortrait) 14.dp else 20.dp, vertical = 14.dp),
            ) {
                if (isPortrait) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = {
                                query = it
                                if (it.isNotBlank() && selectedLetter != "ALL") selectedLetter = "ALL"
                            },
                            placeholder = {
                                Text(
                                    if (webSearchEnabled) "Search apps or web…" else "Search apps…",
                                    color = ShowroomSubtle,
                                )
                            },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = accent) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    val first = filteredApps.firstOrNull()
                                    when {
                                        first != null -> onLaunchEntry(first)
                                        webSearchEnabled && query.isNotBlank() -> onSearchWeb(query)
                                    }
                                },
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = ShowroomOutline,
                                focusedContainerColor = ShowroomSurfaceHigh,
                                unfocusedContainerColor = ShowroomSurfaceHigh,
                                focusedTextColor = ShowroomWhite,
                                unfocusedTextColor = ShowroomWhite,
                                cursorColor = accent,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .searchHaloGlow(active = inputFocused, color = accent, cornerRadius = 14.dp, intensity = 0.8f)
                                .onFocusChanged { inputFocused = it.isFocused }
                                .focusRequester(searchFocusRequester)
                                .testTag("search_widget_input"),
                        )
                        val closeFocused = focusZone == SearchFocusZone.CLOSE
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .searchHaloGlow(active = closeFocused, color = accent, cornerRadius = 24.dp)
                                .clip(CircleShape)
                                .background(if (closeFocused) accent.copy(alpha = 0.25f) else Color.Transparent)
                                .testTag("search_widget_close_button"),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Search", tint = ShowroomWhite)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val kbFocused = focusZone == SearchFocusZone.KEYBOARD
                        Button(
                            onClick = {
                                focusZone = SearchFocusZone.KEYBOARD
                                runCatching { searchFocusRequester.requestFocus() }
                                keyboardController?.show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = if (kbFocused) BorderStroke(2.dp, Color.White) else null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = ShowroomBgBottom,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .searchHaloGlow(active = kbFocused, color = accent, cornerRadius = 12.dp)
                                .testTag("search_keyboard_button"),
                        ) {
                            Icon(Icons.Rounded.Keyboard, contentDescription = "Open Keyboard", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Keyboard", style = MaterialTheme.typography.labelLarge)
                        }
                        if (webSearchEnabled) {
                            val webFocused = focusZone == SearchFocusZone.WEB
                            Button(
                                onClick = {
                                    focusZone = SearchFocusZone.WEB
                                    onSearchWeb(query)
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = if (webFocused) BorderStroke(2.dp, Color.White) else null,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ConsoleBlue,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .searchHaloGlow(active = webFocused, color = ConsoleBlue, cornerRadius = 12.dp)
                                    .testTag("search_web_button"),
                            ) {
                                Icon(Icons.Rounded.Language, contentDescription = "Search Web", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Search Web", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = {
                                query = it
                                if (it.isNotBlank() && selectedLetter != "ALL") selectedLetter = "ALL"
                            },
                            placeholder = {
                                Text(
                                    if (webSearchEnabled) "Search apps or web…" else "Search apps…",
                                    color = ShowroomSubtle,
                                )
                            },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = accent) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    val first = filteredApps.firstOrNull()
                                    when {
                                        first != null -> onLaunchEntry(first)
                                        webSearchEnabled && query.isNotBlank() -> onSearchWeb(query)
                                    }
                                },
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = ShowroomOutline,
                                focusedContainerColor = ShowroomSurfaceHigh,
                                unfocusedContainerColor = ShowroomSurfaceHigh,
                                focusedTextColor = ShowroomWhite,
                                unfocusedTextColor = ShowroomWhite,
                                cursorColor = accent,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .searchHaloGlow(active = inputFocused, color = accent, cornerRadius = 14.dp, intensity = 0.8f)
                                .onFocusChanged { inputFocused = it.isFocused }
                                .focusRequester(searchFocusRequester)
                                .testTag("search_widget_input"),
                        )

                        if (webSearchEnabled) {
                            val webFocused = focusZone == SearchFocusZone.WEB
                            Button(
                                onClick = {
                                    focusZone = SearchFocusZone.WEB
                                    onSearchWeb(query)
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = if (webFocused) BorderStroke(2.dp, Color.White) else null,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ConsoleBlue,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .height(52.dp)
                                    .searchHaloGlow(active = webFocused, color = ConsoleBlue, cornerRadius = 14.dp)
                                    .testTag("search_web_button"),
                            ) {
                                Icon(Icons.Rounded.Language, contentDescription = "Search Web", modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Web", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        val kbFocused = focusZone == SearchFocusZone.KEYBOARD
                        Button(
                            onClick = {
                                focusZone = SearchFocusZone.KEYBOARD
                                runCatching { searchFocusRequester.requestFocus() }
                                keyboardController?.show()
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = if (kbFocused) BorderStroke(2.dp, Color.White) else null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = ShowroomBgBottom,
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .searchHaloGlow(active = kbFocused, color = accent, cornerRadius = 14.dp)
                                .testTag("search_keyboard_button"),
                        ) {
                            Icon(Icons.Rounded.Keyboard, contentDescription = "Open Keyboard", modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Keyboard", style = MaterialTheme.typography.labelLarge)
                        }

                        val closeFocused = focusZone == SearchFocusZone.CLOSE
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .searchHaloGlow(active = closeFocused, color = accent, cornerRadius = 24.dp)
                                .clip(CircleShape)
                                .background(if (closeFocused) accent.copy(alpha = 0.25f) else Color.Transparent)
                                .testTag("search_widget_close_button"),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Search", tint = ShowroomWhite)
                        }
                    }
                }

                if (hasBanner) {
                    Spacer(modifier = Modifier.height(8.dp))
                    WebSearchActionBanner(
                        query = query,
                        accentColor = ConsoleBlue,
                        isFocused = focusZone == SearchFocusZone.BANNER,
                        onClick = { onSearchWeb(query) },
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(alphaScroll)
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ALPHABET_BUTTONS.forEachIndexed { idx, letter ->
                        val selected = selectedLetter == letter
                        val isFocused = focusZone == SearchFocusZone.ALPHA && focusedAlphaIndex == idx
                        val lScale by animateFloatAsState(
                            targetValue = if (isFocused) 1.11f else if (selected) 1.05f else 1.0f,
                            animationSpec = tween(110),
                            label = "cAlphaScale",
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isFocused -> accent
                                selected -> accent.copy(alpha = 0.85f)
                                else -> ShowroomSurfaceHigh
                            },
                            border = BorderStroke(
                                width = if (isFocused) 2.2.dp else 1.dp,
                                color = when {
                                    isFocused -> Color.White
                                    selected -> accent
                                    else -> ShowroomOutline
                                },
                            ),
                            modifier = Modifier
                                .height(46.dp)
                                .zIndex(if (isFocused) 5f else if (selected) 2f else 0f)
                                .graphicsLayer {
                                    scaleX = lScale
                                    scaleY = lScale
                                }
                                .searchHaloGlow(
                                    active = isFocused,
                                    isSelectedSoft = selected && !isFocused,
                                    color = accent,
                                    cornerRadius = 12.dp,
                                    intensity = 1.0f,
                                )
                                .clickable {
                                    focusZone = SearchFocusZone.ALPHA
                                    selectLetterAt(idx)
                                }
                                .testTag("search_alpha_$letter"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = if (letter == "ALL") 14.dp else 13.dp),
                            ) {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected || isFocused) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    ),
                                    color = if (selected || isFocused) ShowroomBgBottom else ShowroomWhite,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (filteredApps.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No apps found", style = MaterialTheme.typography.bodyMedium, color = ShowroomMuted)
                    }
                } else {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(gridColumns),
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(filteredApps, key = { _, it -> it.uniqueKey }) { index, app ->
                            val isFocused = focusZone == SearchFocusZone.GRID && index == clampedGridIndex
                            val cardScale by animateFloatAsState(
                                targetValue = if (isFocused) 1.08f else 1.0f,
                                animationSpec = tween(120),
                                label = "classicTileScale",
                            )
                            Surface(
                                shape = RoundedCornerShape(15.dp),
                                color = if (isFocused) ShowroomSurfaceHigh.copy(alpha = 1f) else ShowroomSurfaceHigh.copy(alpha = 0.86f),
                                border = BorderStroke(
                                    width = if (isFocused) 2.2.dp else 1.dp,
                                    color = if (isFocused) Color.White else ShowroomOutline.copy(alpha = 0.7f),
                                ),
                                modifier = Modifier
                                    .zIndex(if (isFocused) 6f else 0f)
                                    .graphicsLayer {
                                        scaleX = cardScale
                                        scaleY = cardScale
                                    }
                                    .searchHaloGlow(
                                        active = isFocused,
                                        color = accent,
                                        cornerRadius = 15.dp,
                                        intensity = 1.15f,
                                    )
                                    .combinedClickable(
                                        onClick = {
                                            if (tapToFocusEnabled && !isFocused) {
                                                focusZone = SearchFocusZone.GRID
                                                focusedGridIndex = index
                                            } else {
                                                focusZone = SearchFocusZone.GRID
                                                focusedGridIndex = index
                                                onLaunchEntry(app)
                                            }
                                        },
                                        onLongClick = {
                                            focusZone = SearchFocusZone.GRID
                                            focusedGridIndex = index
                                            onHoldEntry(app)
                                        },
                                    )
                                    .testTag("search_result_${app.uniqueKey}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    SyncedDrawerIcon(
                                        entry = app,
                                        size = 44.dp,
                                        imageLoader = imageLoader,
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal,
                                        ),
                                        color = if (isFocused) Color.White else ShowroomWhite.copy(alpha = 0.9f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
