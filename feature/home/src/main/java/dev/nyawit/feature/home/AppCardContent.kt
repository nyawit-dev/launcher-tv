package dev.nyawit.feature.home

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.Motion
import dev.nyawit.core.ui.designsystem.TvCenterCarousel
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.appearance.TileStyle
import dev.nyawit.domain.apps.AppCustomization
import dev.nyawit.domain.apps.HomeApp
import dev.nyawit.domain.shortcuts.ShortcutKind

@Composable
internal fun AppCardContent(
    app: HomeApp,
    isFocused: Boolean,
    isLocked: Boolean,
    showLabel: Boolean,
    tileStyle: TileStyle,
    metrics: AppCardMetrics,
    caches: AppArtworkCaches,
    customIconPath: String?,
    customBannerPath: String?,
    iconPackPackage: String?,
    loadAppIcon: suspend (String, String) -> Bitmap?,
    loadAppBanner: suspend (String, String) -> Bitmap?,
    loadAppArtwork: (suspend (String, String, String?, String?, String?) -> Pair<Bitmap?, Bitmap?>)? = null,
) {
    val spec = LocalThemeVisualSpec.current
    val cachedIcon = caches.icons[app.key]
    val cachedBanner = caches.banners[app.key]
    val shortcut = app.app.shortcut

    LaunchedEffect(app.key, customIconPath, customBannerPath, iconPackPackage, tileStyle, loadAppArtwork) {
        caches.ensureLoaded(
            app = app,
            customIconPath = customIconPath,
            customBannerPath = customBannerPath,
            iconPackPackage = iconPackPackage,
            tileStyle = tileStyle,
            loadAppIcon = loadAppIcon,
            loadAppBanner = loadAppBanner,
            loadAppArtwork = loadAppArtwork,
        )
    }

    val textColor by animateColorAsState(
        targetValue = if (isFocused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface,
        animationSpec = Motion.colorSpring,
        label = "cardText",
    )

    val shortcutVector: ImageVector? = shortcut?.let {
        if (it.kind == ShortcutKind.TV_INPUT) AppIcons.TvInput else AppIcons.Link
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (tileStyle == TileStyle.COMPACT) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = metrics.horizontalPadding, vertical = metrics.verticalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(metrics.spacing),
            ) {
                CachedAppBadge(
                    label = app.name,
                    iconBitmap = cachedIcon,
                    shortcutIcon = shortcutVector,
                    focused = isFocused,
                    size = metrics.compactBadgeSize,
                )
                if (showLabel) {
                    Text(
                        text = app.name,
                        style = metrics.textStyle,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = metrics.horizontalPadding, vertical = metrics.verticalPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val preferIconOverBanner = tileStyle == TileStyle.ICON_CARD ||
                    (!customIconPath.isNullOrBlank() && customBannerPath.isNullOrBlank())
                if (cachedBanner != null && tileStyle != TileStyle.MONOGRAM && !preferIconOverBanner) {
                    Image(
                        bitmap = cachedBanner,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(minOf(spec.cornerDp, 14).dp)),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    CachedAppBadge(
                        label = app.name,
                        iconBitmap = cachedIcon,
                        shortcutIcon = shortcutVector,
                        focused = isFocused,
                        size = metrics.regularBadgeSize,
                        forceMonogram = tileStyle == TileStyle.MONOGRAM,
                    )
                }

                if (showLabel) {
                    Spacer(Modifier.height(metrics.spacing))
                    Text(
                        text = app.name,
                        style = metrics.textStyle,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (shortcutVector != null) {
            CornerStatusBadge(
                icon = shortcutVector,
                contentDescription = stringResource(R.string.home_badge_shortcut),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
            )
        }

        if (isLocked) {
            CornerStatusBadge(
                icon = AppIcons.Lock,
                contentDescription = stringResource(R.string.home_badge_locked),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            )
        }
    }
}

@Composable
private fun CornerStatusBadge(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(13.dp),
        )
    }
}

@Composable
private fun CachedAppBadge(
    label: String,
    iconBitmap: ImageBitmap?,
    shortcutIcon: ImageVector?,
    focused: Boolean,
    size: Dp,
    forceMonogram: Boolean = false,
) {
    val spec = LocalThemeVisualSpec.current
    val badgeShape = if (spec.cornerDp <= 10) {
        RoundedCornerShape(spec.cornerDp.dp)
    } else {
        CircleShape
    }

    if (!forceMonogram && iconBitmap != null) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(minOf(spec.cornerDp, 14).dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .padding(4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = iconBitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
    } else if (!forceMonogram && shortcutIcon != null) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(badgeShape)
                .background(
                    if (focused) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = shortcutIcon,
                contentDescription = null,
                tint = if (focused) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                },
                modifier = Modifier.size(size * 0.48f),
            )
        }
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(badgeShape)
                .background(
                    if (focused) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label.firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.titleLarge,
                color = if (focused) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
            )
        }
    }
}

internal fun carouselTileDimensions(
    tileSizeDp: Int,
    tileStyle: TileStyle,
    showAppNames: Boolean,
): Pair<Dp, Dp> {
    val width = when (tileSizeDp) {
        Appearance.SmallTile -> 280.dp
        Appearance.LargeTile -> 384.dp
        else -> 336.dp
    }
    val height = when (tileStyle) {
        TileStyle.COMPACT -> if (showAppNames) 152.dp else 132.dp
        else -> when (tileSizeDp) {
            Appearance.SmallTile -> if (showAppNames) 196.dp else 172.dp
            Appearance.LargeTile -> if (showAppNames) 264.dp else 234.dp
            else -> if (showAppNames) 232.dp else 206.dp
        }
    }
    return width to height
}
