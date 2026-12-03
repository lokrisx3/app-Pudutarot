package com.pudutarot.app.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pudutarot.app.ui.theme.LocalPuduColors
import kotlin.math.PI
import kotlin.math.sin

/**
 * Full-screen Day/Night sky background.
 * Uses the original fondo-day.svg / fondo-night.svg assets via Coil SvgDecoder,
 * layered with a lightweight Compose Canvas animation for drifting clouds (day)
 * and twinkling stars (night), recreating the original SVG animations smoothly on Android.
 */
@Composable
fun CelestialBackground(
    isNightMode: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalPuduColors.current
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.skyTop, palette.skyBottom)
                )
            )
    ) {
        Crossfade(
            targetState = isNightMode,
            animationSpec = tween(durationMillis = 480),
            label = "sky_svg_crossfade"
        ) { night ->
            val assetPath = if (night) {
                "file:///android_asset/images/fondo-night.svg"
            } else {
                "file:///android_asset/images/fondo-day.svg"
            }
            val request = remember(assetPath) {
                ImageRequest.Builder(context)
                    .data(assetPath)
                    .size(720, 1280)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (isNightMode) {
            TwinklingStarsOverlay(modifier = Modifier.fillMaxSize())
        } else {
            DriftingCloudsOverlay(modifier = Modifier.fillMaxSize())
        }
    }
}

private data class StarSpec(val xFrac: Float, val yFrac: Float, val radius: Float, val phase: Float)

@Composable
private fun TwinklingStarsOverlay(modifier: Modifier = Modifier) {
    val stars = remember {
        listOf(
            StarSpec(0.12f, 0.08f, 2.2f, 0.0f),
            StarSpec(0.24f, 0.15f, 3.2f, 0.7f),
            StarSpec(0.41f, 0.10f, 2.0f, 1.5f),
            StarSpec(0.62f, 0.07f, 2.6f, 2.4f),
            StarSpec(0.79f, 0.14f, 3.0f, 3.1f),
            StarSpec(0.91f, 0.18f, 2.2f, 4.0f),
            StarSpec(0.15f, 0.28f, 2.4f, 1.1f),
            StarSpec(0.35f, 0.25f, 2.8f, 2.9f),
            StarSpec(0.55f, 0.22f, 2.0f, 4.7f),
            StarSpec(0.74f, 0.30f, 2.5f, 0.4f),
            StarSpec(0.88f, 0.36f, 2.8f, 2.1f),
            StarSpec(0.08f, 0.44f, 2.3f, 3.6f),
            StarSpec(0.28f, 0.48f, 3.0f, 5.2f),
            StarSpec(0.66f, 0.46f, 2.2f, 1.8f),
            StarSpec(0.84f, 0.55f, 2.6f, 3.9f),
            StarSpec(0.18f, 0.65f, 2.1f, 0.9f),
            StarSpec(0.48f, 0.68f, 2.9f, 2.6f),
            StarSpec(0.76f, 0.72f, 2.4f, 4.3f),
            StarSpec(0.30f, 0.84f, 2.5f, 1.4f),
            StarSpec(0.88f, 0.86f, 2.2f, 5.5f)
        )
    }

    val transition = rememberInfiniteTransition(label = "stars")
    val tick by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_twinkle"
    )

    Canvas(modifier = modifier) {
        stars.forEach { star ->
            val alpha = 0.25f + 0.70f * ((sin(tick + star.phase) + 1f) / 2f)
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = star.radius * density,
                center = Offset(size.width * star.xFrac, size.height * star.yFrac)
            )
        }
    }
}

private data class CloudSpec(val yFrac: Float, val speed: Float, val offset: Float, val scale: Float, val alpha: Float)

@Composable
private fun DriftingCloudsOverlay(modifier: Modifier = Modifier) {
    val clouds = remember {
        listOf(
            CloudSpec(0.14f, 1.0f, 0.1f, 0.95f, 0.34f),
            CloudSpec(0.28f, 1.35f, 0.55f, 1.15f, 0.28f),
            CloudSpec(0.50f, 0.85f, 0.32f, 1.05f, 0.22f),
            CloudSpec(0.74f, 1.15f, 0.78f, 0.85f, 0.20f)
        )
    }

    val transition = rememberInfiniteTransition(label = "clouds")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 38000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud_drift"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        clouds.forEach { cloud ->
            val travel = (cloud.offset + progress * cloud.speed) % 1.4f
            val cx = w * (1.2f - travel)
            val cy = h * cloud.yFrac
            val baseW = 120f * density * cloud.scale
            val baseH = 44f * density * cloud.scale
            val c = Color.White.copy(alpha = cloud.alpha)

            drawOval(c, topLeft = Offset(cx - baseW * 0.6f, cy - baseH * 0.45f), size = Size(baseW, baseH))
            drawOval(c, topLeft = Offset(cx - baseW * 0.2f, cy - baseH * 0.75f), size = Size(baseW * 0.85f, baseH * 1.05f))
            drawOval(c, topLeft = Offset(cx + baseW * 0.1f, cy - baseH * 0.4f), size = Size(baseW * 0.75f, baseH * 0.9f))
        }
    }
}
