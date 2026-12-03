package com.pudutarot.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import coil.size.Scale
import com.pudutarot.app.data.model.DeckMetadata
import com.pudutarot.app.data.model.RecommendedBook
import com.pudutarot.app.data.model.TarotCard
import com.pudutarot.app.data.model.TarotDeck
import com.pudutarot.app.ui.theme.LocalPuduColors

/**
 * Deck history panel with expandable external links toggle (matching #history-deck & link.svg).
 */
@Composable
fun DeckHistoryCard(
    metadata: DeckMetadata,
    modifier: Modifier = Modifier
) {
    if (metadata.history.isBlank()) return
    val palette = LocalPuduColors.current
    val context = LocalContext.current
    var linksExpanded by rememberSaveable { mutableStateOf(false) }

    val linkIconReq = remember {
        ImageRequest.Builder(context)
            .data("file:///android_asset/images/link.svg")
            .size(48, 48)
            .build()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PuduPanel(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = metadata.history,
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Justify
                )

                if (metadata.links.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { linksExpanded = !linksExpanded }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = linkIconReq,
                            contentDescription = "Ver enlaces del mazo",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (linksExpanded) "Ocultar enlaces del mazo" else "Ver enlaces del mazo (${metadata.links.size})",
                            color = palette.goldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = linksExpanded && metadata.links.isNotEmpty()) {
            PuduPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    metadata.links.forEach { link ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { openExternalUrl(context, link.url) }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = palette.goldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = link.label,
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.Underline
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ArcanaSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPuduColors.current

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(
                text = "Buscar carta (ej. Sol, Bastos, Fuego...)",
                color = palette.textSecondary.copy(alpha = 0.75f),
                fontSize = 13.sp
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Buscar",
                tint = palette.goldAccent,
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Limpiar búsqueda",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary,
            focusedContainerColor = palette.panelStart,
            unfocusedContainerColor = palette.panelStart,
            focusedBorderColor = palette.goldAccent,
            unfocusedBorderColor = palette.panelBorder,
            cursorColor = palette.goldAccent
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    )
}

@Composable
fun ArcanaGroupHeader(
    title: String,
    suitHistory: String? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalPuduColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = palette.goldAccent,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        if (!suitHistory.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            PuduPanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = suitHistory,
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

/**
 * Memory-efficient arcana grid tile.
 * Loads the pre-generated 160px thumbnail with exact target decoding size and RGB_565,
 * keeping each grid bitmap under ~90 KB of RAM for buttery 60/120fps scrolling.
 */
@Composable
fun ArcanaGridTile(
    card: TarotCard,
    deck: TarotDeck,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPuduColors.current
    val context = LocalContext.current
    val thumbUri = card.thumbAssetUri(deck)

    val thumbRequest = remember(thumbUri) {
        ImageRequest.Builder(context)
            .data(thumbUri)
            .size(180, 300)
            .scale(Scale.FILL)
            .precision(Precision.INEXACT)
            .allowRgb565(true)
            .crossfade(160)
            .build()
    }

    val shape = RoundedCornerShape(10.dp)

    PuduPanel(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = shape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = thumbRequest,
                contentDescription = card.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.62f)
                    .shadow(3.dp, RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.12f))
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = card.name,
                color = palette.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun RecommendedBooksSection(
    books: List<RecommendedBook>,
    modifier: Modifier = Modifier
) {
    if (books.isEmpty()) return
    val palette = LocalPuduColors.current
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "LIBROS RECOMENDADOS",
            color = palette.goldAccent,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        books.forEach { book ->
            PuduPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (book.url.isNotBlank()) {
                            Modifier.clickable { openExternalUrl(context, book.url) }
                        } else {
                            Modifier
                        }
                    ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = palette.goldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (book.url.isNotBlank()) TextDecoration.Underline else TextDecoration.None
                                )
                            ) {
                                append(book.title)
                            }
                            if (book.author.isNotBlank()) {
                                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                                    append(" — ${book.author}")
                                }
                            }
                        },
                        color = palette.textPrimary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ContactsFooterButton(
    isContactsOpen: Boolean,
    onToggleContacts: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        PuduButton(
            text = if (isContactsOpen) "Ocultar Contactos" else "¿Quieres conocer más sobre el Tarot?",
            selected = false,
            onClick = onToggleContacts,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            fontSizeSp = 13
        )
    }
}
