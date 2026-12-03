package com.pudutarot.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pudutarot.app.ui.theme.LocalPuduColors

/**
 * Reusable PuduTarot themed gradient button matching the reference extension's
 * day (celestial blue) & night (deep teal) buttons with optional golden halo when selected.
 */
@Composable
fun PuduButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
    fontSizeSp: Int = 13
) {
    val palette = LocalPuduColors.current
    val shape = RoundedCornerShape(8.dp)
    val startColor = if (selected) palette.buttonSelectedStart else palette.buttonStart
    val endColor = if (selected) palette.buttonSelectedEnd else palette.buttonEnd

    val border = if (selected) {
        BorderStroke(1.5.dp, palette.goldHalo)
    } else {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    }

    val elevation = if (selected) 8.dp else 3.dp

    Surface(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = if (selected) palette.goldHalo else Color.Black.copy(alpha = 0.35f),
                spotColor = if (selected) palette.goldHalo else Color.Black.copy(alpha = 0.35f)
            )
            .clip(shape)
            .alpha(if (enabled) 1f else 0.58f)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        shape = shape,
        border = border,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(startColor, endColor)))
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Translucent glassmorphic panel matching .history-deck-paragraph in day/night themes.
 */
@Composable
fun PuduPanel(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp),
    content: @Composable () -> Unit
) {
    val palette = LocalPuduColors.current
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(palette.panelStart, palette.panelEnd)))
            .border(1.dp, palette.panelBorder, shape)
    ) {
        content()
    }
}

/**
 * Top controls bar + Celestial Sun/Moon toggle + PuduTarot brand header.
 */
@Composable
fun PuduHeader(
    isNightMode: Boolean,
    fullDeckMode: Boolean,
    arcanaListLabel: String,
    isArcanaListOpen: Boolean,
    onToggleFullDeck: () -> Unit,
    onToggleArcanaList: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPuduColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top corner buttons matching #toggle-full-tarot (left) and #show-arcana-list (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PuduButton(
                text = "Tarot Completo",
                selected = fullDeckMode,
                onClick = onToggleFullDeck,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                fontSizeSp = 12
            )

            Spacer(modifier = Modifier.width(8.dp))

            PuduButton(
                text = arcanaListLabel,
                selected = isArcanaListOpen,
                onClick = onToggleArcanaList,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                fontSizeSp = 12
            )
        }

        // Celestial Sun/Moon toggle + PuduTarot brand title
        Row(
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CelestialToggleIcon(
                isNightMode = isNightMode,
                onToggle = onToggleTheme
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "PuduTarot",
                style = MaterialTheme.typography.displaySmall.copy(
                    color = Color.White,
                    shadow = Shadow(
                        color = if (palette.isNight) Color(0x991E8EAC) else Color(0xAA083047),
                        offset = Offset(0f, 2f),
                        blurRadius = 10f
                    )
                )
            )
        }
    }
}

@Composable
private fun CelestialToggleIcon(
    isNightMode: Boolean,
    onToggle: () -> Unit
) {
    val context = LocalContext.current

    val sunAlpha by animateFloatAsState(
        targetValue = if (isNightMode) 0f else 1f,
        animationSpec = tween(durationMillis = 700),
        label = "sun_alpha"
    )
    val sunRotation by animateFloatAsState(
        targetValue = if (isNightMode) 100f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "sun_rot"
    )
    val sunOffsetY by animateFloatAsState(
        targetValue = if (isNightMode) 14f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "sun_y"
    )

    val moonAlpha by animateFloatAsState(
        targetValue = if (isNightMode) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "moon_alpha"
    )
    val moonScale by animateFloatAsState(
        targetValue = if (isNightMode) 1f else 0.8f,
        animationSpec = tween(durationMillis = 700),
        label = "moon_scale"
    )
    val moonOffsetY by animateFloatAsState(
        targetValue = if (isNightMode) 0f else 16f,
        animationSpec = tween(durationMillis = 700),
        label = "moon_y"
    )

    val sunReq = remember {
        ImageRequest.Builder(context)
            .data("file:///android_asset/images/sun.svg")
            .size(120, 120)
            .build()
    }
    val moonReq = remember {
        ImageRequest.Builder(context)
            .data("file:///android_asset/images/lune.svg")
            .size(120, 120)
            .build()
    }

    Box(
        modifier = Modifier
            .size(44.dp)
            .semantics {
                contentDescription = if (isNightMode) "Cambiar a modo día" else "Cambiar a modo noche"
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
                onClick = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = sunReq,
            contentDescription = "Sol decorativo",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = sunAlpha
                    rotationZ = sunRotation
                    translationY = sunOffsetY
                }
        )
        AsyncImage(
            model = moonReq,
            contentDescription = "Luna decorativa",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = moonAlpha
                    scaleX = moonScale
                    scaleY = moonScale
                    translationY = moonOffsetY
                }
        )
    }
}
