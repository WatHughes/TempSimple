package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.TemperatureReadingState
import com.example.data.TemperatureSensorSource
import com.example.ui.components.CameraViewfinder
import com.example.ui.components.OpticalReticle
import com.example.ui.theme.HudPillSurface
import com.example.ui.theme.HudScrimDark
import com.example.ui.theme.HudScrimLight
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OpticalInk
import com.example.ui.theme.OpticalInkMuted
import com.example.ui.theme.thermalAccentColor
import java.util.Locale

@Composable
fun TemperatureDisplayScreen(
    viewModel: TemperatureViewModel,
    modifier: Modifier = Modifier
) {
    val readingState by viewModel.readingState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val hasCameraFeature = remember(context) {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }
    var hasCameraPermission by remember(context) {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraFailed by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(hasCameraFeature, hasCameraPermission) {
        if (hasCameraFeature && !hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val liveFahrenheit = (readingState as? TemperatureReadingState.Reading)?.fahrenheit
    val targetAccent = thermalAccentColor(liveFahrenheit)
    val animatedAccent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(durationMillis = 550),
        label = "thermal_accent_color"
    )

    val showCamera = hasCameraFeature && hasCameraPermission && !cameraFailed

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianDeep)
            .testTag("temperature_display_root")
    ) {
        val isLandscape = maxWidth > maxHeight

        // Layer 1: Full-bleed live camera viewfinder or optical obsidian canvas
        if (showCamera) {
            CameraViewfinder(
                onCameraUnavailable = { cameraFailed = true },
                modifier = Modifier.fillMaxSize()
            )
            // Subtle optical vignette scrims for high contrast over any scene
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to HudScrimDark,
                                0.24f to Color.Transparent,
                                0.62f to HudScrimLight,
                                1.0f to HudScrimDark
                            )
                        )
                    )
            )
        } else {
            ObsidianAmbientBackdrop(
                accentColor = animatedAccent,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Layer 2: Precision optical reticle centered on what the phone is pointed at
        val reticleSize = if (isLandscape) {
            (maxHeight * 0.44f).coerceIn(136.dp, 220.dp)
        } else {
            (maxWidth * 0.46f).coerceIn(156.dp, 236.dp)
        }

        OpticalReticle(
            accentColor = animatedAccent,
            isActive = readingState is TemperatureReadingState.Reading,
            modifier = Modifier
                .align(Alignment.Center)
                .size(reticleSize)
        )

        // Layer 3: Safe-area HUD overlay (zero controls — pure live display)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            // Top subtle hardware sensor status pill
            SensorStatusPill(
                readingState = readingState,
                accentColor = animatedAccent,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .testTag("sensor_status_badge")
            )

            // Primary Fahrenheit readout anchored cleanly away from the center reticle
            val readoutAlignment = if (isLandscape) Alignment.BottomEnd else Alignment.BottomCenter
            TemperatureReadout(
                readingState = readingState,
                accentColor = animatedAccent,
                showCameraOffNote = hasCameraFeature && !hasCameraPermission,
                isCompactLandscape = isLandscape,
                modifier = Modifier
                    .align(readoutAlignment)
                    .widthIn(max = 520.dp)
                    .padding(bottom = if (isLandscape) 4.dp else 16.dp)
            )
        }
    }
}

@Composable
private fun ObsidianAmbientBackdrop(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianDeep, ObsidianSurface, ObsidianDeep)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.14f),
                            accentColor.copy(alpha = 0.03f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width / 2f, size.height / 2f)
                )
            }
    )
}

@Composable
private fun SensorStatusPill(
    readingState: TemperatureReadingState,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val labelText = when (readingState) {
        is TemperatureReadingState.Reading -> when (readingState.source) {
            TemperatureSensorSource.INFRARED_OBJECT -> stringResource(R.string.status_ir_sensor)
            TemperatureSensorSource.AMBIENT -> stringResource(R.string.status_ambient_sensor)
        }
        is TemperatureReadingState.WaitingForData -> stringResource(R.string.status_calibrating)
        TemperatureReadingState.SensorUnavailable -> stringResource(R.string.status_no_sensor_badge)
    }

    val isLive = readingState is TemperatureReadingState.Reading
    val infiniteTransition = rememberInfiniteTransition(label = "live_dot")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(HudPillSurface)
            .border(
                width = 1.dp,
                color = OpticalInk.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(
                    if (isLive) accentColor.copy(alpha = dotAlpha)
                    else OpticalInkMuted.copy(alpha = 0.6f)
                )
        )
        Text(
            text = labelText,
            style = MaterialTheme.typography.labelSmall,
            color = OpticalInk.copy(alpha = 0.9f)
        )
    }
}

@Composable
private fun TemperatureReadout(
    readingState: TemperatureReadingState,
    accentColor: Color,
    showCameraOffNote: Boolean,
    isCompactLandscape: Boolean,
    modifier: Modifier = Modifier
) {
    val rawFahrenheit = (readingState as? TemperatureReadingState.Reading)?.fahrenheit
    val animatedFahrenheit = remember { Animatable(0f) }
    var hasSnappedInitial by remember { mutableStateOf(false) }

    LaunchedEffect(rawFahrenheit) {
        if (rawFahrenheit != null) {
            if (!hasSnappedInitial) {
                animatedFahrenheit.snapTo(rawFahrenheit)
                hasSnappedInitial = true
            } else {
                animatedFahrenheit.animateTo(
                    targetValue = rawFahrenheit,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        } else {
            hasSnappedInitial = false
        }
    }

    val displayDigits = if (rawFahrenheit != null) {
        val displayedValue = if (hasSnappedInitial) animatedFahrenheit.value else rawFahrenheit
        String.format(Locale.US, "%.1f", displayedValue)
    } else {
        stringResource(R.string.temperature_placeholder)
    }

    val unitLabel = stringResource(R.string.unit_fahrenheit)
    val accessibilityBase = stringResource(R.string.cd_temperature_display)
    val accessibilityReading = if (rawFahrenheit != null) {
        "$accessibilityBase: $displayDigits degrees Fahrenheit"
    } else {
        "$accessibilityBase: unavailable"
    }

    val numberFontSize = if (isCompactLandscape) 72.sp else 92.sp
    val unitFontSize = if (isCompactLandscape) 30.sp else 38.sp
    val textShadow = Shadow(
        color = ObsidianDeep.copy(alpha = 0.85f),
        offset = Offset(0f, 4f),
        blurRadius = 18f
    )

    Column(
        horizontalAlignment = if (isCompactLandscape) Alignment.End else Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                liveRegion = LiveRegionMode.Polite
                contentDescription = accessibilityReading
            }
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.testTag("temperature_value_text")
        ) {
            Text(
                text = displayDigits,
                style = MaterialTheme.typography.displayLarge.merge(
                    TextStyle(
                        fontSize = numberFontSize,
                        lineHeight = numberFontSize,
                        shadow = textShadow
                    )
                ),
                color = OpticalInk,
                maxLines = 1,
                softWrap = false
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = unitLabel,
                style = MaterialTheme.typography.displayMedium.merge(
                    TextStyle(
                        fontSize = unitFontSize,
                        lineHeight = unitFontSize,
                        shadow = textShadow
                    )
                ),
                color = accentColor,
                modifier = Modifier.padding(top = if (isCompactLandscape) 8.dp else 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Subtle calibrated thermal accent hairline
        Box(
            modifier = Modifier
                .width(if (isCompactLandscape) 120.dp else 148.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = 0.9f),
                            Color.Transparent
                        )
                    )
                )
        )

        if (readingState is TemperatureReadingState.SensorUnavailable) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.status_no_sensor_detail),
                style = MaterialTheme.typography.bodyMedium,
                color = OpticalInkMuted,
                textAlign = if (isCompactLandscape) TextAlign.End else TextAlign.Center,
                modifier = Modifier.widthIn(max = 320.dp)
            )
        } else if (showCameraOffNote) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.camera_permission_note),
                style = MaterialTheme.typography.bodyMedium,
                color = OpticalInkMuted,
                textAlign = if (isCompactLandscape) TextAlign.End else TextAlign.Center
            )
        }
    }
}
