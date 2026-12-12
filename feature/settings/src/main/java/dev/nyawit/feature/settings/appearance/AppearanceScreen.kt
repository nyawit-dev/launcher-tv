package dev.nyawit.feature.settings.appearance

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeStyleComponent
import dev.nyawit.core.ui.designsystem.Motion
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.NyawitTheme
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.core.ui.designsystem.ThemeBackdrop
import dev.nyawit.core.ui.designsystem.styleComponentOf
import dev.nyawit.domain.appearance.AppSortOrder
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.appearance.ClockStyle
import dev.nyawit.domain.appearance.HomeLayout
import dev.nyawit.domain.appearance.ThemeAppearance
import dev.nyawit.domain.appearance.ThemeStyle
import dev.nyawit.domain.appearance.ThemeStyleCategory
import dev.nyawit.domain.appearance.TileStyle
import dev.nyawit.domain.appearance.category
import dev.nyawit.domain.appearance.colorRoles
import dev.nyawit.domain.appearance.visualSpecOf
import dev.nyawit.feature.settings.R

/** One lazy-list row of the Appearance editor's left column. */
private sealed interface AppearanceListItem {
    data class Header(val category: ThemeStyleCategory, val styles: List<ThemeStyle>) : AppearanceListItem
    data class RowCards(val styles: List<ThemeStyle>) : AppearanceListItem
}

/**
 * Two-column TV Appearance Studio:
 * - Left: Dark / Light ThemeStyle selector where each card renders using THAT style's own
 *   dedicated [ThemeStyleComponent] (no shared custom style widget) + tile & clock controls.
 * - Right: Pinned live preview using [NyawitTheme] + active style trait badges.
 */
@Composable
fun AppearanceScreen(
    state: AppearanceState,
    onIntent: (AppearanceIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val appearance = state.appearance
    val currentOnIntent by rememberUpdatedState(onIntent)
    val onStyleSelected: (ThemeStyle) -> Unit = remember {
        { style -> currentOnIntent(AppearanceIntent.StyleSelected(style)) }
    }
    var selectedCategory by rememberSaveable {
        mutableStateOf<ThemeStyleCategory?>(null)
    }

    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val visibleCategories = remember(selectedCategory) {
            selectedCategory?.let(::listOf) ?: ThemeStyleCategory.entries
        }
        val categoryItems = remember(visibleCategories) {
            visibleCategories.flatMap { category ->
                val styles = ThemeStyle.entries.filter { it.category == category }
                listOf<AppearanceListItem>(AppearanceListItem.Header(category, styles)) +
                    styles.chunked(3).map { AppearanceListItem.RowCards(it) }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1.45f)
                .fillMaxHeight()
                .padding(end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "appearance-title") {
                Text(
                    text = stringResource(R.string.appearance_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            item(key = "style-chips") {
                Section(stringResource(R.string.appearance_style)) {
                    FlowRowGroup {
                        OptionChip(
                            label = "${stringResource(R.string.style_cat_all)} (${ThemeStyle.entries.size})",
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                        )
                        ThemeStyleCategory.entries.forEach { category ->
                            val count = remember(category) {
                                ThemeStyle.entries.count { it.category == category }
                            }
                            OptionChip(
                                label = "${stringResource(category.labelResource())} ($count)",
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                            )
                        }
                    }
                }
            }

            items(
                categoryItems,
                key = { item ->
                    when (item) {
                        is AppearanceListItem.Header -> "header-${item.category.name}"
                        is AppearanceListItem.RowCards -> "row-${item.styles.first().name}"
                    }
                },
            ) { item ->
                when (item) {
                    is AppearanceListItem.Header -> Text(
                        text = "${stringResource(item.category.labelResource())} (${item.styles.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    is AppearanceListItem.RowCards -> Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        item.styles.forEach { style ->
                            key(style) {
                                ThemeStyleCard(
                                    style = style,
                                    selected = appearance.theme.style == style,
                                    onStyleSelected = onStyleSelected,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "auto-theme") {
                Section(stringResource(R.string.appearance_auto_theme)) {
                FlowRowGroup {
                    OptionChip(
                        label = stringResource(
                            if (appearance.autoTheme.enabled) {
                                R.string.appearance_auto_theme_on
                            } else {
                                R.string.appearance_auto_theme_off
                            },
                        ),
                        selected = appearance.autoTheme.enabled,
                        onClick = { onIntent(AppearanceIntent.AutoThemeToggled) },
                    )
                    if (appearance.autoTheme.enabled) {
                        TraitBadge(
                            text = stringResource(
                                R.string.appearance_auto_day_badge,
                                stringResource(appearance.autoTheme.dayStyle.labelResource()),
                            ),
                            shape = RoundedCornerShape(LocalThemeVisualSpec.current.chipCornerDp.dp),
                        )
                        TraitBadge(
                            text = stringResource(
                                R.string.appearance_auto_night_badge,
                                stringResource(appearance.autoTheme.nightStyle.labelResource()),
                            ),
                            shape = RoundedCornerShape(LocalThemeVisualSpec.current.chipCornerDp.dp),
                        )
                    }
                }
                }
            }

            item(key = "home-layout") {
                Section(stringResource(R.string.appearance_home_layout)) {
                    FlowRowGroup {
                        HomeLayout.entries.forEach { layout ->
                            OptionChip(
                                label = stringResource(layout.labelResource()),
                                selected = appearance.homeLayout == layout,
                                onClick = { onIntent(AppearanceIntent.HomeLayoutSelected(layout)) },
                            )
                        }
                    }
                }
            }

            item(key = "sort-order") {
                Section(stringResource(R.string.appearance_sort_order)) {
                FlowRowGroup {
                    OptionChip(
                        label = stringResource(R.string.appearance_sort_custom),
                        selected = appearance.sortOrder == AppSortOrder.CUSTOM,
                        onClick = { onIntent(AppearanceIntent.SortOrderSelected(AppSortOrder.CUSTOM)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_sort_recent),
                        selected = appearance.sortOrder == AppSortOrder.RECENT,
                        onClick = { onIntent(AppearanceIntent.SortOrderSelected(AppSortOrder.RECENT)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_sort_name),
                        selected = appearance.sortOrder == AppSortOrder.NAME,
                        onClick = { onIntent(AppearanceIntent.SortOrderSelected(AppSortOrder.NAME)) },
                    )
                }
                }
            }

            item(key = "tile-style") {
                Section(stringResource(R.string.appearance_tile_style)) {
                FlowRowGroup {
                    OptionChip(
                        label = stringResource(R.string.appearance_tile_auto),
                        selected = appearance.tileStyle == TileStyle.AUTO,
                        onClick = { onIntent(AppearanceIntent.TileStyleSelected(TileStyle.AUTO)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_tile_icon),
                        selected = appearance.tileStyle == TileStyle.ICON_CARD,
                        onClick = { onIntent(AppearanceIntent.TileStyleSelected(TileStyle.ICON_CARD)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_tile_monogram),
                        selected = appearance.tileStyle == TileStyle.MONOGRAM,
                        onClick = { onIntent(AppearanceIntent.TileStyleSelected(TileStyle.MONOGRAM)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_tile_compact),
                        selected = appearance.tileStyle == TileStyle.COMPACT,
                        onClick = { onIntent(AppearanceIntent.TileStyleSelected(TileStyle.COMPACT)) },
                    )
                }
                }
            }

            item(key = "tile-size") {
                Section(stringResource(R.string.appearance_tile_size)) {
                FlowRowGroup {
                    TileSizeOption(Appearance.SmallTile, R.string.appearance_tile_small, appearance, onIntent)
                    TileSizeOption(Appearance.MediumTile, R.string.appearance_tile_medium, appearance, onIntent)
                    TileSizeOption(Appearance.LargeTile, R.string.appearance_tile_large, appearance, onIntent)
                }
                }
            }

            item(key = "app-names") {
                Section(stringResource(R.string.appearance_app_names)) {
                OptionChip(
                    label = stringResource(
                        if (appearance.showAppNames) R.string.appearance_app_names_on else R.string.appearance_app_names_off,
                    ),
                    selected = appearance.showAppNames,
                    onClick = { onIntent(AppearanceIntent.AppNamesToggled) },
                )
                }
            }

            item(key = "clock-style") {
                Section(stringResource(R.string.appearance_clock_style)) {
                FlowRowGroup {
                    OptionChip(
                        label = stringResource(R.string.appearance_clock_compact),
                        selected = appearance.clockStyle == ClockStyle.COMPACT,
                        onClick = { onIntent(AppearanceIntent.ClockStyleSelected(ClockStyle.COMPACT)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_clock_editorial),
                        selected = appearance.clockStyle == ClockStyle.EDITORIAL,
                        onClick = { onIntent(AppearanceIntent.ClockStyleSelected(ClockStyle.EDITORIAL)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_clock_hidden),
                        selected = appearance.clockStyle == ClockStyle.HIDDEN,
                        onClick = { onIntent(AppearanceIntent.ClockStyleSelected(ClockStyle.HIDDEN)) },
                    )
                }
            }
            }

            item(key = "icon-pack") {
                Section(stringResource(R.string.appearance_icon_pack)) {
                    FlowRowGroup {
                        OptionChip(
                            label = stringResource(R.string.appearance_icon_pack_default),
                            selected = appearance.iconPackPackage == null,
                            onClick = { onIntent(AppearanceIntent.IconPackSelected(null)) },
                        )
                        state.iconPacks.forEach { pack ->
                            key(pack.packageName) {
                                OptionChip(
                                    label = pack.label,
                                    selected = appearance.iconPackPackage == pack.packageName,
                                    onClick = { onIntent(AppearanceIntent.IconPackSelected(pack.packageName)) },
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.85f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.appearance_preview),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AppearancePreview(
                appearance = appearance,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f),
            )
            ActiveStyleTraitsRow(appearance.theme.style)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveStyleTraitsRow(style: ThemeStyle) {
    val activeSpec = LocalThemeVisualSpec.current
    val chipShape = RoundedCornerShape(activeSpec.chipCornerDp.dp)

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        TraitBadge(stringResource(style.category.labelResource()), chipShape)
        TraitBadge(stringResource(activeSpec.surfaceFinish.labelResource()), chipShape)
        TraitBadge(stringResource(activeSpec.typographyTone.labelResource()), chipShape)
        TraitBadge(stringResource(R.string.trait_corner, activeSpec.cornerDp), chipShape)
    }
}

@Composable
private fun TraitBadge(text: String, shape: RoundedCornerShape) {
    Box(
        modifier = Modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f))
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp, lineHeight = 13.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun TileSizeOption(
    sizeDp: Int,
    label: Int,
    appearance: Appearance,
    onIntent: (AppearanceIntent) -> Unit,
) {
    OptionChip(
        label = stringResource(label),
        selected = appearance.tileSizeDp == sizeDp,
        onClick = { onIntent(AppearanceIntent.TileSizeSelected(sizeDp)) },
    )
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowGroup(
    modifier: Modifier = Modifier,
    content: @Composable FlowRowScope.() -> Unit,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
        content = content,
    )
}

private typealias FlowRowScope = androidx.compose.foundation.layout.FlowRowScope

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = onClick,
        selected = selected,
        modifier = modifier.height(28.dp),
        shape = RoundedCornerShape(spec.chipCornerDp.dp),
        cornerDp = spec.chipCornerDp.dp,
    ) { focused ->
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = when {
                focused -> MaterialTheme.colorScheme.inverseOnSurface
                selected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
    }
}

