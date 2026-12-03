package com.pudutarot.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import coil.size.Scale
import com.pudutarot.app.data.model.DrawnCard
import com.pudutarot.app.data.model.TarotDeck
import com.pudutarot.app.data.model.YesNoSentiment
import com.pudutarot.app.ui.theme.LocalPuduColors
import com.pudutarot.app.ui.viewmodel.ConsultationState

@Composable
fun ConsultationSection(
    consultationState: ConsultationState,
    selectedDeck: TarotDeck,
    isConsulting: Boolean,
    onConsult: () -> Unit,
    onSelectDeck: (TarotDeck) -> Unit,
    onZoomCard: (DrawnCard) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Main stage (#tarot-container)
        AnimatedContent(
            targetState = consultationState,
            transitionSpec = {
                (fadeIn(tween(340)) + scaleIn(initialScale = 0.94f, animationSpec = tween(340)))
                    .togetherWith(fadeOut(tween(220)))
            },
            label = "consultation_stage",
            modifier = Modifier.fillMaxWidth()
        ) { state ->
            when (state) {
                ConsultationState.Idle -> PuduIdleStage()
                ConsultationState.Shuffling -> PuduShufflingStage()
                is ConsultationState.Revealed -> RevealedCardStage(
                    drawn = state.drawn,
                    onCardClick = { onZoomCard(state.drawn) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Consultar button (#consult-button)
        PuduButton(
            text = if (isConsulting) "Barajando..." else "Consultar",
            enabled = !isConsulting,
            onClick = onConsult,
            contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
            fontSizeSp = 15
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Deck selector buttons (.deck-buttons-container)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TarotDeck.entries.forEach { deck ->
                PuduButton(
                    text = deck.displayName,
                    selected = selectedDeck == deck,
                    onClick = { onSelectDeck(deck) },
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 9.dp),
                    fontSizeSp = 14
                )
            }
        }
    }
}

@Composable
private fun PuduIdleStage() {
    val palette = LocalPuduColors.current
    val context = LocalContext.current
    val infinite = rememberInfiniteTransition(label = "pudu_idle")
    val floatY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pudu_float"
    )

    val request = remember {
        ImageRequest.Builder(context)
            .data("file:///android_asset/images/pudu-mago.svg")
            .size(520, 520)
            .build()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = request,
            contentDescription = "Pudú Mago sosteniendo un mazo de tarot",
            modifier = Modifier
                .size(230.dp)
                .graphicsLayer { translationY = floatY }
        )

        PuduPanel(
            modifier = Modifier.padding(top = 6.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = "Concéntrate en tu pregunta y toca Consultar",
                color = palette.textPrimary,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun PuduShufflingStage() {
    val palette = LocalPuduColors.current
    val context = LocalContext.current
    val infinite = rememberInfiniteTransition(label = "pudu_shuffling")

    val sway by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shuffle_sway"
    )
    val scalePulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shuffle_pulse"
    )

    val request = remember {
        ImageRequest.Builder(context)
            .data("file:///android_asset/images/pudu-shuffling.svg")
            .size(520, 520)
            .build()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = request,
            contentDescription = "Pudú revolviendo las cartas",
            modifier = Modifier
                .size(230.dp)
                .graphicsLayer {
                    rotationZ = sway
                    scaleX = scalePulse
                    scaleY = scalePulse
                }
        )

        PuduPanel(
            modifier = Modifier.padding(top = 6.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = "El Oráculo Pudú está barajando las cartas...",
                color = palette.textPrimary,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun RevealedCardStage(
    drawn: DrawnCard,
    onCardClick: () -> Unit
) {
    val palette = LocalPuduColors.current
    val context = LocalContext.current
    val card = drawn.card
    val assetUri = card.cardAssetUri(drawn.deck)

    val imageRequest = remember(assetUri) {
        ImageRequest.Builder(context)
            .data(assetUri)
            .size(540, 960)
            .scale(Scale.FIT)
            .precision(Precision.INEXACT)
            .allowRgb565(true)
            .crossfade(220)
            .build()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Side-by-side card image + correspondences (faithful to .TableImageRandom)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Tarot Card with golden glow & 180° flip when reversed
            Box(
                modifier = Modifier
                    .weight(0.95f)
                    .aspectRatio(0.58f)
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = palette.goldHalo,
                        spotColor = palette.goldHalo
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, palette.goldHalo.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onCardClick),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = card.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .graphicsLayer {
                            rotationZ = if (drawn.isReversed) 180f else 0f
                        }
                )

                // Subtle zoom hint pill
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ZoomIn,
                        contentDescription = "Ampliar carta",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Right: Correspondences column
            Column(
                modifier = Modifier.weight(1.05f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Orientation indicator
                PuduPanel(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (drawn.isReversed) "Posición: Invertida" else "Posición: Al Derecho",
                            color = if (drawn.isReversed) palette.goldAccent else palette.textPrimary,
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                CorrespondenceMetaCard(
                    label = "Elemento",
                    value = card.elemento.ifBlank { "No definido" }
                )

                CorrespondenceMetaCard(
                    label = "Astrología",
                    value = card.astrologia.ifBlank { "No definido" }
                )

                YesNoMetaCard(
                    answer = card.resolvedYesNo(drawn.isReversed),
                    sentiment = card.yesNoSentiment(drawn.isReversed)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Card Name (#card-name)
        PuduPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = card.name,
                color = palette.textPrimary,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Derecho / Invertido meaning table (#card-description)
        MeaningComparisonCard(
            upright = card.meaning.upright,
            reversed = card.meaning.reversed,
            highlightReversed = drawn.isReversed,
            showActiveHighlight = true
        )
    }
}

@Composable
fun CorrespondenceMetaCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalPuduColors.current
    PuduPanel(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color = palette.goldAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value.ifBlank { "No definido" },
                color = palette.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun YesNoMetaCard(
    answer: String,
    sentiment: YesNoSentiment,
    modifier: Modifier = Modifier
) {
    val palette = LocalPuduColors.current
    val context = LocalContext.current
    val iconAsset = when (sentiment) {
        YesNoSentiment.YES -> "file:///android_asset/images/correspond/yesno/like.svg"
        YesNoSentiment.NO -> "file:///android_asset/images/correspond/yesno/dislike.svg"
        YesNoSentiment.UNKNOWN -> null
    }

    PuduPanel(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Respuesta Sí/No",
                color = palette.goldAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = answer.ifBlank { "No definido" },
                    color = palette.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (iconAsset != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    val iconReq = remember(iconAsset) {
                        ImageRequest.Builder(context)
                            .data(iconAsset)
                            .size(64, 64)
                            .build()
                    }
                    AsyncImage(
                        model = iconReq,
                        contentDescription = "Icono respuesta $answer",
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MeaningComparisonCard(
    upright: String,
    reversed: String,
    highlightReversed: Boolean = false,
    showActiveHighlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = LocalPuduColors.current

    PuduPanel(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left column: Derecho
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        if (showActiveHighlight && !highlightReversed) {
                            palette.activeMeaningHighlight
                        } else {
                            Color.Transparent
                        }
                    )
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Derecho",
                    color = if (showActiveHighlight && !highlightReversed) palette.goldAccent else palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = upright.ifBlank { "—" },
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }

            // Center divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .padding(vertical = 8.dp)
                    .background(palette.divider)
            )

            // Right column: Invertido
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        if (showActiveHighlight && highlightReversed) {
                            palette.activeMeaningHighlight
                        } else {
                            Color.Transparent
                        }
                    )
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Invertido",
                    color = if (showActiveHighlight && highlightReversed) palette.goldAccent else palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = reversed.ifBlank { "—" },
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
