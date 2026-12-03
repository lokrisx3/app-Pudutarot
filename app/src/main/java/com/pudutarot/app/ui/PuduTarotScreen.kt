package com.pudutarot.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pudutarot.app.data.model.TarotCard
import com.pudutarot.app.data.model.TarotSuit
import com.pudutarot.app.ui.components.ArcanaGridTile
import com.pudutarot.app.ui.components.ArcanaGroupHeader
import com.pudutarot.app.ui.components.ArcanaSearchBar
import com.pudutarot.app.ui.components.CardDetailBottomSheet
import com.pudutarot.app.ui.components.CelestialBackground
import com.pudutarot.app.ui.components.ConsultationSection
import com.pudutarot.app.ui.components.ContactsFooterButton
import com.pudutarot.app.ui.components.ContactsSectionBlock
import com.pudutarot.app.ui.components.DeckHistoryCard
import com.pudutarot.app.ui.components.PuduHeader
import com.pudutarot.app.ui.components.PuduPanel
import com.pudutarot.app.ui.components.RecommendedBooksSection
import com.pudutarot.app.ui.components.ZoomCardDialog
import com.pudutarot.app.ui.theme.LocalPuduColors
import com.pudutarot.app.ui.viewmodel.TarotViewModel

/**
 * Root screen of PuduTarot.
 *
 * Performance architecture:
 * Uses a SINGLE virtualized LazyVerticalGrid for both the consultation header (full-width spans)
 * and the expandable 22/78-card Arcana encyclopedia (4-column grid spans). This guarantees that
 * Compose only composes and decodes the small set of thumbnails currently in the viewport.
 */
@Composable
fun PuduTarotScreen(
    viewModel: TarotViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalPuduColors.current
    val gridState = rememberLazyGridState()
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val columns = if (screenWidthDp < 360) 3 else 4

    // Smoothly scroll toward the Arcana section when the user opens it
    LaunchedEffect(uiState.showArcanaList) {
        if (uiState.showArcanaList) {
            gridState.animateScrollToItem(index = 2)
        }
    }

    val normalizedQuery = uiState.searchQuery.trim().lowercase()

    val filteredMajors = remember(uiState.deckContent, normalizedQuery) {
        val list = uiState.deckContent?.majorArcana.orEmpty()
        if (normalizedQuery.isEmpty()) list else list.filter { it.matchesQuery(normalizedQuery) }
    }

    val filteredMinorsBySuit = remember(uiState.minorContent, uiState.fullDeckMode, normalizedQuery) {
        if (!uiState.fullDeckMode || uiState.minorContent == null) {
            emptyMap()
        } else {
            TarotSuit.entries.associateWith { suit ->
                val list = uiState.minorContent?.cardsBySuit?.get(suit).orEmpty()
                if (normalizedQuery.isEmpty()) list else list.filter { it.matchesQuery(normalizedQuery) }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Animated Day/Night celestial sky
        CelestialBackground(isNightMode = uiState.isNightMode)

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            state = gridState,
            contentPadding = PaddingValues(
                start = 8.dp,
                end = 8.dp,
                top = 4.dp,
                bottom = 28.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // 0: Header + top controls + Celestial toggle
            item(key = "header", span = { GridItemSpan(maxLineSpan) }, contentType = "header") {
                PuduHeader(
                    isNightMode = uiState.isNightMode,
                    fullDeckMode = uiState.fullDeckMode,
                    arcanaListLabel = uiState.arcanaListButtonLabel,
                    isArcanaListOpen = uiState.showArcanaList,
                    onToggleFullDeck = viewModel::toggleFullDeckMode,
                    onToggleArcanaList = viewModel::toggleArcanaList,
                    onToggleTheme = viewModel::toggleTheme
                )
            }

            // 1: Oracle Consultation stage + Consult + Deck Selector
            item(key = "consultation", span = { GridItemSpan(maxLineSpan) }, contentType = "consultation") {
                ConsultationSection(
                    consultationState = uiState.consultationState,
                    selectedDeck = uiState.selectedDeck,
                    isConsulting = uiState.isConsulting,
                    onConsult = viewModel::consultOracle,
                    onSelectDeck = viewModel::selectDeck,
                    onZoomCard = viewModel::openZoomCard,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }

            // Expandable Arcana List section (#arcana-section)
            if (uiState.showArcanaList) {
                item(key = "arcana_title", span = { GridItemSpan(maxLineSpan) }, contentType = "section_title") {
                    Text(
                        text = if (uiState.fullDeckMode) "Listado de Arcanos" else "Arcanos Mayores",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.goldAccent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 4.dp)
                    )
                }

                // Deck history & links (#history-deck)
                uiState.deckContent?.metadata?.let { meta ->
                    item(key = "deck_history_${uiState.selectedDeck.id}", span = { GridItemSpan(maxLineSpan) }, contentType = "history") {
                        DeckHistoryCard(metadata = meta)
                    }
                }

                // Instant search filter across cards
                item(key = "arcana_search", span = { GridItemSpan(maxLineSpan) }, contentType = "search") {
                    ArcanaSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = viewModel::updateSearchQuery,
                        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                    )
                }

                // Major Arcana group
                if (uiState.fullDeckMode && filteredMajors.isNotEmpty()) {
                    item(key = "group_majors", span = { GridItemSpan(maxLineSpan) }, contentType = "group_header") {
                        ArcanaGroupHeader(title = "Arcanos Mayores")
                    }
                }

                items(
                    items = filteredMajors,
                    key = { card -> "${uiState.selectedDeck.id}_major_${card.id}" },
                    contentType = { "arcana_tile" }
                ) { card ->
                    ArcanaGridTile(
                        card = card,
                        deck = uiState.selectedDeck,
                        onClick = { viewModel.openCardDetail(card) }
                    )
                }

                // Minor Arcana suits (when Tarot Completo is enabled)
                if (uiState.fullDeckMode) {
                    if (uiState.isLoadingMinors) {
                        item(key = "minors_loading", span = { GridItemSpan(maxLineSpan) }, contentType = "loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = palette.goldAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    } else {
                        TarotSuit.entries.forEach { suit ->
                            val suitCards = filteredMinorsBySuit[suit].orEmpty()
                            if (suitCards.isNotEmpty()) {
                                val suitHistory = if (normalizedQuery.isEmpty()) {
                                    uiState.minorContent?.suitHistories?.get(suit)
                                } else {
                                    null
                                }
                                item(
                                    key = "group_${suit.key}",
                                    span = { GridItemSpan(maxLineSpan) },
                                    contentType = "group_header"
                                ) {
                                    ArcanaGroupHeader(
                                        title = suit.displayName,
                                        suitHistory = suitHistory
                                    )
                                }

                                items(
                                    items = suitCards,
                                    key = { card -> "${uiState.selectedDeck.id}_${suit.key}_${card.id}" },
                                    contentType = { "arcana_tile" }
                                ) { card ->
                                    ArcanaGridTile(
                                        card = card,
                                        deck = uiState.selectedDeck,
                                        onClick = { viewModel.openCardDetail(card) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Empty search state
                val totalShown = filteredMajors.size + filteredMinorsBySuit.values.sumOf { it.size }
                if (normalizedQuery.isNotEmpty() && totalShown == 0) {
                    item(key = "empty_search", span = { GridItemSpan(maxLineSpan) }, contentType = "empty") {
                        PuduPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = "No se encontraron cartas para \"${uiState.searchQuery}\".",
                                color = palette.textPrimary,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            )
                        }
                    }
                }

                // Recommended books (#recommended-books-section)
                uiState.deckContent?.metadata?.books?.takeIf { it.isNotEmpty() }?.let { books ->
                    item(key = "books_${uiState.selectedDeck.id}", span = { GridItemSpan(maxLineSpan) }, contentType = "books") {
                        RecommendedBooksSection(books = books)
                    }
                }

                // Footer contacts toggle button (#contacts-socials-boton)
                item(key = "contacts_footer_btn", span = { GridItemSpan(maxLineSpan) }, contentType = "contacts_btn") {
                    ContactsFooterButton(
                        isContactsOpen = uiState.showContacts,
                        onToggleContacts = viewModel::toggleContacts
                    )
                }
            }

            // Expandable Contacts section (#contacts-section)
            if (uiState.showContacts) {
                item(key = "contacts_section", span = { GridItemSpan(maxLineSpan) }, contentType = "contacts") {
                    ContactsSectionBlock(
                        contacts = uiState.contacts,
                        isLoading = uiState.isLoadingContacts
                    )
                }
            }

            item(key = "bottom_spacer", span = { GridItemSpan(maxLineSpan) }, contentType = "spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Card Detail Bottom Sheet (when tapping any card from the Arcana List)
    uiState.selectedDetailCard?.let { detailCard ->
        CardDetailBottomSheet(
            card = detailCard,
            deck = uiState.selectedDeck,
            onDismiss = viewModel::closeCardDetail,
            onZoom = { drawn ->
                viewModel.openZoomCard(drawn)
            }
        )
    }

    // Full-screen Card Zoom Dialog
    uiState.zoomCard?.let { drawn ->
        ZoomCardDialog(
            drawn = drawn,
            onDismiss = viewModel::closeZoomCard
        )
    }
}

private fun TarotCard.matchesQuery(query: String): Boolean {
    return name.lowercase().contains(query) ||
        elemento.lowercase().contains(query) ||
        astrologia.lowercase().contains(query) ||
        (suit?.displayName?.lowercase()?.contains(query) == true)
}
