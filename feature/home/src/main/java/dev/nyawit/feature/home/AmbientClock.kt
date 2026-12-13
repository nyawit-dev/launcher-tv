package dev.nyawit.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalColorRoles
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.utils.text
import dev.nyawit.domain.appearance.ClockStyle
import dev.nyawit.domain.apps.AppCategory
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.apps.HomeApp
import dev.nyawit.domain.media.NowPlayingInfo
import dev.nyawit.domain.weather.WeatherCondition
import dev.nyawit.domain.weather.WeatherInfo
import kotlin.math.roundToInt

@Composable
internal fun AmbientClockOverlay(
    visible: Boolean,
    state: HomeState,
    onWake: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        val overlayFocus = remember { FocusRequester() }
        LaunchedEffect(visible) {
            if (visible) runCatching { overlayFocus.requestFocus() }
        }
        val spec = LocalThemeVisualSpec.current
        val clock = state.clock
        val reading = remember(clock) { clock?.text() }
        val font = if (spec.prefersMonospaceClock) FontFamily.Monospace else FontFamily.Default

        val slideshowActive = state.wallpaperConfig.slideshowUris.isNotEmpty() &&
            state.wallpaperConfig.slideshowIntervalMinutes > 0
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (slideshowActive) 0.58f else 0.88f)),
            contentAlignment = Alignment.Center,
        ) {
            FocusableTile(
                onClick = onWake,
                zooms = false,
                modifier = Modifier.padding(24.dp).focusRequester(overlayFocus),
                shape = RoundedCornerShape(spec.cornerDp.dp),
            ) { _ ->
                Column(
                    modifier = Modifier.padding(horizontal = 36.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (reading != null) {
                        Text(
                            text = reading.time,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 64.sp,
                                lineHeight = 70.sp,
                                fontFamily = font,
                            ),
                            color = Color.White,
                        )
                        Text(
                            text = reading.date,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    }
                    if (state.weatherConfig.enabled) {
                        state.weather?.let { weather ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(spec.chipCornerDp.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = weather.condition.icon(),
                                    contentDescription = stringResource(R.string.home_weather_desc),
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(R.string.home_weather_temp, weather.temperatureC.roundToInt()),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                )
                                if (weather.locationName.isNotBlank()) {
                                    Text(
                                        text = weather.locationName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 180.dp),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.home_ambient_wake),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.52f),
                    )
                }
            }
        }
    }
}

