package dev.nyawit.feature.home

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.nyawit.core.ui.designsystem.AppIconBadge
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.domain.apps.AppCustomization
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.apps.HomeApp
import dev.nyawit.domain.security.ParentalControlConfig

@Composable
internal fun TileMenuDialog(
    menu: TileMenuState,
    app: HomeApp?,
    customization: AppCustomization?,
    security: ParentalControlConfig,
    iconPackPackage: String?,
    loadAppIcon: suspend (String, String) -> Bitmap?,
    loadAppArtwork: (suspend (String, String, String?, String?, String?) -> Pair<Bitmap?, Bitmap?>)? = null,
    onAction: (TileAction) -> Unit,
    onDismiss: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val icon by produceState<Bitmap?>(
        initialValue = null,
        menu.appKey,
        customization?.customIconPath,
        customization?.customBannerPath,
        iconPackPackage,
        loadAppArtwork,
    ) {
        value = app?.let { target ->
            if (loadAppArtwork != null) {
                loadAppArtwork(
                    target.app.packageName,
                    target.app.activityName,
                    customization?.customIconPath,
                    customization?.customBannerPath,
                    iconPackPackage,
                ).first
            } else {
                loadAppIcon(target.app.packageName, target.app.activityName)
            }
        }
    }

    val isShortcut = app?.app?.shortcut != null
    val hasCustomArtwork = customization?.customIconPath != null || customization?.customBannerPath != null
    val isLocked = app?.key in security.lockedAppKeys
    val actions = remember(isShortcut, hasCustomArtwork, security.hasPin) {
        TileAction.entries.filter { action ->
            when (action) {
                TileAction.APP_INFO -> !isShortcut
                TileAction.CLEAR_CUSTOM_ARTWORK -> hasCustomArtwork
                TileAction.TOGGLE_LOCK -> security.hasPin
                else -> true
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val first = remember { FocusRequester() }
        LaunchedEffect(menu) { runCatching { first.requestFocus() } }

        StyledPanel(modifier = Modifier.width(300.dp)) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 4.dp),
                ) {
                    AppIconBadge(
                        label = menu.appName,
                        iconBitmap = icon,
                        focused = true,
                        size = 30.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = menu.appName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (app != null) {
                            Text(
                                text = app.app.shortcut?.target ?: app.app.packageName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                actions.forEachIndexed { index, action ->
                    val labelRes = when {
                        action == TileAction.PIN && app?.pinned == true -> R.string.tile_menu_unpin
                        action == TileAction.TOGGLE_LOCK && isLocked -> R.string.tile_menu_unlock
                        action == TileAction.TOGGLE_LOCK -> R.string.tile_menu_lock
                        action == TileAction.UNINSTALL && isShortcut -> R.string.tile_menu_remove_shortcut
                        else -> action.label()
                    }
                    FocusableTile(
                        onClick = { onAction(action) },
                        modifier = if (index == 0) {
                            Modifier.fillMaxWidth().height(34.dp).focusRequester(first)
                        } else {
                            Modifier.fillMaxWidth().height(34.dp)
                        },
                        shape = RoundedCornerShape(minOf(spec.cornerDp, 10).dp),
                    ) { focused ->
                        val tint = when {
                            focused -> MaterialTheme.colorScheme.inverseOnSurface
                            action == TileAction.UNINSTALL -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = action.icon(),
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.bodyLarge,
                                color = tint,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun RenameDialog(
    rename: RenameState,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current

    Dialog(onDismissRequest = onDismiss) {
        var name by remember(rename) { mutableStateOf(rename.name) }
        val field = remember { FocusRequester() }
        LaunchedEffect(rename) { runCatching { field.requestFocus() } }

        StyledPanel(modifier = Modifier.width(380.dp)) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.rename_title, rename.name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(field),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                ) {
                    FocusableTile(
                        onClick = onDismiss,
                        modifier = Modifier.height(36.dp),
                        shape = RoundedCornerShape(spec.chipCornerDp.dp),
                    ) { focused ->
                        Text(
                            text = stringResource(R.string.action_cancel),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        )
                    }
                    FocusableTile(
                        onClick = { onSubmit(name) },
                        selected = true,
                        modifier = Modifier.height(36.dp),
                        shape = RoundedCornerShape(spec.chipCornerDp.dp),
                    ) { focused ->
                        Text(
                            text = stringResource(R.string.action_save),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CategoryPickerDialog(
    picker: CategoryPickerState,
    onSelect: (Category?) -> Unit,
    onDismiss: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val options: List<Pair<Category?, Int>> = listOf(
        null to R.string.category_auto,
        Category.TV to R.string.home_tv,
        Category.GAMES to R.string.home_games,
        Category.MEDIA to R.string.home_media,
        Category.OTHER to R.string.home_other,
    )

    Dialog(onDismissRequest = onDismiss) {
        val first = remember { FocusRequester() }
        LaunchedEffect(picker) { runCatching { first.requestFocus() } }

        StyledPanel(modifier = Modifier.width(300.dp)) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.category_picker_title, picker.appName),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                options.forEachIndexed { index, (cat, labelRes) ->
                    val selected = picker.current == cat
                    FocusableTile(
                        onClick = { onSelect(cat) },
                        selected = selected,
                        modifier = if (index == 0) {
                            Modifier.fillMaxWidth().height(36.dp).focusRequester(first)
                        } else {
                            Modifier.fillMaxWidth().height(36.dp)
                        },
                        shape = RoundedCornerShape(minOf(spec.cornerDp, 10).dp),
                    ) { focused ->
                        val tint = when {
                            focused -> MaterialTheme.colorScheme.inverseOnSurface
                            selected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.bodyLarge,
                                color = tint,
                            )
                            if (selected) {
                                Icon(
                                    imageVector = AppIcons.Check,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun TileAction.label(): Int = when (this) {
    TileAction.OPEN -> R.string.tile_menu_open
    TileAction.PIN -> R.string.tile_menu_pin
    TileAction.MOVE -> R.string.tile_menu_move
    TileAction.CATEGORY -> R.string.tile_menu_category
    TileAction.RENAME -> R.string.tile_menu_rename
    TileAction.SET_CUSTOM_ICON -> R.string.tile_menu_set_custom_icon
    TileAction.SET_CUSTOM_BANNER -> R.string.tile_menu_set_custom_banner
    TileAction.CLEAR_CUSTOM_ARTWORK -> R.string.tile_menu_clear_custom_artwork
    TileAction.TOGGLE_LOCK -> R.string.tile_menu_lock
    TileAction.HIDE -> R.string.tile_menu_hide
    TileAction.APP_INFO -> R.string.tile_menu_app_info
    TileAction.UNINSTALL -> R.string.tile_menu_uninstall
}

private fun TileAction.icon() = when (this) {
    TileAction.OPEN -> AppIcons.Open
    TileAction.PIN -> AppIcons.Pin
    TileAction.MOVE -> AppIcons.Move
    TileAction.CATEGORY -> AppIcons.Tag
    TileAction.RENAME -> AppIcons.Edit
    TileAction.SET_CUSTOM_ICON -> AppIcons.Wallpaper
    TileAction.SET_CUSTOM_BANNER -> AppIcons.Wallpaper
    TileAction.CLEAR_CUSTOM_ARTWORK -> AppIcons.EyeOff
    TileAction.TOGGLE_LOCK -> AppIcons.Lock
    TileAction.HIDE -> AppIcons.EyeOff
    TileAction.APP_INFO -> AppIcons.Info
    TileAction.UNINSTALL -> AppIcons.Trash
}

