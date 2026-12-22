package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.InstalledApp
import com.example.data.LauncherPrefs
import com.example.ui.components.ShowroomBackdrop
import com.example.ui.components.SmallAppIcon
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeSuccess
import com.example.ui.theme.ShowroomBgBottom
import com.example.ui.theme.ShowroomMuted
import com.example.ui.theme.ShowroomOutline
import com.example.ui.theme.ShowroomSubtle
import com.example.ui.theme.ShowroomSurface
import com.example.ui.theme.ShowroomSurfaceHigh
import com.example.ui.theme.ShowroomWhite

@Composable
fun SetupScreen(
    installedApps: List<InstalledApp>,
    initialSelectedPackages: List<String>,
    initialArcadeMode: Boolean,
    initialArcadeLimit: Int,
    isDefaultLauncher: Boolean,
    onRequestDefaultLauncher: () -> Unit,
    onCompleteSetup: (selectedPackages: List<String>, arcadeMode: Boolean, arcadeLimit: Int) -> Unit,
) {
    var arcadeMode by remember { mutableStateOf(initialArcadeMode) }
    var arcadeLimit by remember {
        mutableIntStateOf(initialArcadeLimit.coerceIn(LauncherPrefs.ARCADE_MIN_TILES, LauncherPrefs.ARCADE_MAX_TILES))
    }
    var searchQuery by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    val selectedPackages = remember {
        mutableStateListOf<String>().apply {
            addAll(initialSelectedPackages.distinct())
        }
    }

    val filteredApps = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) installedApps
        else installedApps.filter {
            it.label.contains(searchQuery, ignoreCase = true) ||
                it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    val maxReached = false

    ShowroomBackdrop {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Left pane: branding, mode toggle, 1-8 limit selector, default launcher & Enter Arcade button
            Column(
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.setup_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ShowroomWhite,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.setup_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShowroomMuted,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SetupModeChip(
                            title = "Arcade Grid",
                            icon = Icons.Rounded.GridView,
                            selected = arcadeMode,
                            onClick = { arcadeMode = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("setup_mode_arcade_button"),
                        )
                        SetupModeChip(
                            title = "All Apps",
                            icon = Icons.Rounded.ViewModule,
                            selected = !arcadeMode,
                            onClick = { arcadeMode = false },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("setup_mode_all_button"),
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDefaultLauncher) ArcadeSuccess.copy(alpha = 0.12f) else ShowroomSurface,
                        border = BorderStroke(
                            1.dp,
                            if (isDefaultLauncher) ArcadeSuccess.copy(alpha = 0.5f) else ShowroomOutline,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isDefaultLauncher, onClick = onRequestDefaultLauncher)
                            .testTag("setup_default_launcher_card"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (isDefaultLauncher) Icons.Rounded.CheckCircle else Icons.Rounded.Home,
                                contentDescription = null,
                                tint = if (isDefaultLauncher) ArcadeSuccess else ArcadeCyan,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(
                                    if (isDefaultLauncher) R.string.setup_default_active else R.string.setup_set_default,
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isDefaultLauncher) ArcadeSuccess else ShowroomWhite,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${selectedPackages.size} selected",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (selectedPackages.isNotEmpty()) ArcadeCyan else ShowroomMuted,
                    )
                    Button(
                        onClick = {
                            if (!isSubmitting) {
                                isSubmitting = true
                                onCompleteSetup(selectedPackages.distinct(), arcadeMode, arcadeLimit)
                            }
                        },
                        enabled = selectedPackages.isNotEmpty() && !isSubmitting,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArcadeCyan,
                            contentColor = ShowroomBgBottom,
                            disabledContainerColor = ShowroomSurfaceHigh,
                            disabledContentColor = ShowroomSubtle,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("setup_continue_button"),
                    ) {
                        Text(
                            text = if (selectedPackages.isEmpty()) "Select at least 1 app"
                            else stringResource(R.string.setup_continue),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            // Right pane: searchable installed apps picker
            Column(
                modifier = Modifier
                    .weight(0.55f)
                    .fillMaxHeight(),
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_apps_hint),
                            color = ShowroomSubtle,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ShowroomMuted,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArcadeCyan,
                        unfocusedBorderColor = ShowroomOutline,
                        focusedContainerColor = ShowroomSurface,
                        unfocusedContainerColor = ShowroomSurface,
                        focusedTextColor = ShowroomWhite,
                        unfocusedTextColor = ShowroomWhite,
                        cursorColor = ArcadeCyan,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("setup_search_input"),
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (filteredApps.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.no_apps_found),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ShowroomMuted,
                                )
                            }
                        }
                    } else {
                        items(filteredApps, key = { it.packageName }) { app ->
                            val isSelected = app.packageName in selectedPackages
                            val canSelect = isSelected || !maxReached
                            SetupAppRow(
                                app = app,
                                isSelected = isSelected,
                                enabled = canSelect,
                                onClick = {
                                    if (isSelected) {
                                        selectedPackages.remove(app.packageName)
                                    } else if (canSelect) {
                                        selectedPackages.add(app.packageName)
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GridLimitSelectorRow(
    selectedLimit: Int,
    onSelectLimit: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        (LauncherPrefs.ARCADE_MIN_TILES..LauncherPrefs.ARCADE_MAX_TILES).forEach { count ->
            val selected = count == selectedLimit
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) ArcadeCyan else ShowroomSurfaceHigh,
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) ArcadeCyan else ShowroomOutline,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable { onSelectLimit(count) }
                    .testTag("grid_limit_$count"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (selected) ShowroomBgBottom else ShowroomWhite,
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupModeChip(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) ArcadeCyan.copy(alpha = 0.16f) else ShowroomSurface,
        label = "mode_bg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) ArcadeCyan else ShowroomOutline,
        label = "mode_border",
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, border),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) ArcadeCyan else ShowroomMuted,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) ShowroomWhite else ShowroomMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SetupAppRow(
    app: InstalledApp,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) ArcadeCyan.copy(alpha = 0.14f) else ShowroomSurface,
        border = BorderStroke(
            width = if (isSelected) 1.4.dp else 1.dp,
            color = if (isSelected) ArcadeCyan.copy(alpha = 0.78f) else ShowroomOutline.copy(alpha = 0.65f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("setup_app_${app.packageName}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallAppIcon(
                drawable = app.icon,
                cachedIconPath = app.cachedIconPath,
                contentDescription = app.label,
                size = 40.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) ShowroomWhite else ShowroomSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) ArcadeCyan else ShowroomSurfaceHigh),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.cd_selected),
                        tint = ShowroomBgBottom,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
