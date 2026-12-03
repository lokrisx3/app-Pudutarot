package com.pudutarot.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ScreenRotationAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import coil.size.Scale
import com.pudutarot.app.data.model.DrawnCard
import com.pudutarot.app.data.model.TarotCard
import com.pudutarot.app.data.model.TarotDeck
import com.pudutarot.app.ui.theme.LocalPuduColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailBottomSheet(
    card: TarotCard,
    deck: TarotDeck,
    onDismiss: () -> Unit,
    onZoom: (DrawnCard) -> Unit
) {
    val palette = LocalPuduColors.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val fullUri = card.cardAssetUri(deck)

    val imageRequest = remember(fullUri) {
        ImageRequest.Builder(context)
            .data(fullUri)
            .size(540, 960)
            .scale(Scale.FIT)
            .precision(Precision.INEXACT)
            .allowRgb565(true)
            .crossfade(200)
            .build()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheetBackground,
        contentColor = palette.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Card image (tappable for full-screen inspection)
            Box(
                modifier = Modifier
                    .width(168.dp)
                    .aspectRatio(0.58f)
                    .shadow(12.dp, RoundedCornerShape(10.dp), ambientColor = palette.goldHalo, spotColor = palette.goldHalo)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, palette.goldHalo.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .clickable {
                        onZoom(DrawnCard(card = card, isReversed = false, deck = deck))
                    }
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = card.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Name & category tag
            Text(
                text = card.name,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                textAlign = TextAlign.Center
            )

            val subtitle = if (card.suit != null) {
                "Arcano Menor · ${card.suit.displayName} · ${deck.displayName}"
            } else {
                "Arcano Mayor · ${deck.displayName}"
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.goldAccent,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )

            // Derecho / Invertido meanings
            MeaningComparisonCard(
                upright = card.meaning.upright,
                reversed = card.meaning.reversed
            )

            // Card History (when available)
            if (card.history.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                PuduPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Historia y Simbolismo",
                            color = palette.goldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = card.history,
                            color = palette.textPrimary,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }

            // Correspondences grid (.CorrespondenciasListado)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CorrespondenceMetaCard(
                    label = "Elemento",
                    value = card.elemento.ifBlank { "No definido" },
                    modifier = Modifier.weight(1f)
                )
                CorrespondenceMetaCard(
                    label = "Astrología",
                    value = card.astrologia.ifBlank { "No definido" },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (card.chakra.isNotBlank()) {
                    CorrespondenceMetaCard(
                        label = "Chakra",
                        value = card.chakra,
                        modifier = Modifier.weight(1f)
                    )
                }
                YesNoMetaCard(
                    answer = card.resolvedYesNo(isReversed = false),
                    sentiment = card.yesNoSentiment(isReversed = false),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Full-screen card viewer allowing the user to appreciate the artwork closely
 * and flip the card upright/reversed.
 */
@Composable
fun ZoomCardDialog(
    drawn: DrawnCard,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var flipped by remember(drawn) { mutableStateOf(drawn.isReversed) }
    val assetUri = drawn.card.cardAssetUri(drawn.deck)

    val imageRequest = remember(assetUri) {
        ImageRequest.Builder(context)
            .data(assetUri)
            .size(540, 960)
            .scale(Scale.FIT)
            .allowRgb565(true)
            .build()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.88f))
                .clickable(onClick = onDismiss)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable(enabled = false, onClick = {})
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = drawn.card.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .aspectRatio(0.58f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(2.dp, Color(0xCCF0C929), RoundedCornerShape(14.dp))
                        .graphicsLayer { rotationZ = if (flipped) 180f else 0f }
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "${drawn.card.name} (${drawn.deck.displayName})",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    IconButton(
                        onClick = { flipped = !flipped },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ScreenRotationAlt,
                            contentDescription = "Girar carta",
                            tint = Color(0xFFF0C929)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}
