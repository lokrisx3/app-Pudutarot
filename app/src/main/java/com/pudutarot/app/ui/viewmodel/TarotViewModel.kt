package com.pudutarot.app.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import coil.size.Scale
import com.pudutarot.app.PuduTarotApp
import com.pudutarot.app.data.model.ContactItem
import com.pudutarot.app.data.model.DeckContent
import com.pudutarot.app.data.model.DrawnCard
import com.pudutarot.app.data.model.MinorArcanaContent
import com.pudutarot.app.data.model.TarotCard
import com.pudutarot.app.data.model.TarotDeck
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface ConsultationState {
    data object Idle : ConsultationState
    data object Shuffling : ConsultationState
    @Immutable
    data class Revealed(val drawn: DrawnCard) : ConsultationState
}

@Immutable
data class TarotUiState(
    val isNightMode: Boolean = false,
    val selectedDeck: TarotDeck = TarotDeck.MARSEILLE,
    val fullDeckMode: Boolean = false,
    val consultationState: ConsultationState = ConsultationState.Idle,
    val deckContent: DeckContent? = null,
    val minorContent: MinorArcanaContent? = null,
    val showArcanaList: Boolean = false,
    val searchQuery: String = "",
    val selectedDetailCard: TarotCard? = null,
    val zoomCard: DrawnCard? = null,
    val showContacts: Boolean = false,
    val contacts: List<ContactItem> = emptyList(),
    val isLoadingContacts: Boolean = false,
    val isLoadingMinors: Boolean = false
) {
    val isConsulting: Boolean
        get() = consultationState is ConsultationState.Shuffling

    val arcanaListButtonLabel: String
        get() = when {
            showArcanaList -> "Ocultar Listado"
            fullDeckMode -> "Listado de Arcanos"
            else -> "Listado de Arcanos Mayores"
        }
}

class TarotViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PuduTarotApp
    private val repository = app.tarotRepository
    private val preferences = app.themePreferences

    private val _uiState = MutableStateFlow(
        TarotUiState(
            isNightMode = preferences.isNightMode,
            selectedDeck = preferences.selectedDeck,
            fullDeckMode = preferences.fullDeckMode
        )
    )
    val uiState: StateFlow<TarotUiState> = _uiState.asStateFlow()

    private var consultJob: Job? = null
    private var lastDrawnCardId: Int? = null

    init {
        viewModelScope.launch {
            val initialDeck = _uiState.value.selectedDeck
            val content = repository.getMajorDeck(initialDeck)
            _uiState.update { it.copy(deckContent = content) }

            if (_uiState.value.fullDeckMode) {
                loadMinorsIfNeeded()
            }
        }
    }

    fun toggleTheme() {
        val nextNight = !_uiState.value.isNightMode
        preferences.isNightMode = nextNight
        _uiState.update { it.copy(isNightMode = nextNight) }
    }

    fun selectDeck(deck: TarotDeck) {
        if (_uiState.value.selectedDeck == deck && _uiState.value.deckContent?.deck == deck) return
        preferences.selectedDeck = deck
        _uiState.update { it.copy(selectedDeck = deck) }

        viewModelScope.launch {
            val content = repository.getMajorDeck(deck)
            _uiState.update { state ->
                val updatedConsultation = when (val cs = state.consultationState) {
                    is ConsultationState.Revealed -> {
                        // Refresh revealed card with matching card from the newly selected deck
                        val updatedCard = if (cs.drawn.card.isMajor) {
                            content.majorArcana.firstOrNull { it.id == cs.drawn.card.id } ?: cs.drawn.card
                        } else {
                            cs.drawn.card
                        }
                        ConsultationState.Revealed(
                            cs.drawn.copy(card = updatedCard, deck = deck)
                        )
                    }
                    else -> cs
                }
                state.copy(
                    deckContent = content,
                    consultationState = updatedConsultation
                )
            }
        }
    }

    fun toggleFullDeckMode() {
        val nextFull = !_uiState.value.fullDeckMode
        preferences.fullDeckMode = nextFull
        _uiState.update { it.copy(fullDeckMode = nextFull) }

        if (nextFull) {
            viewModelScope.launch {
                loadMinorsIfNeeded()
            }
        }
    }

    fun consultOracle() {
        if (_uiState.value.isConsulting) return
        consultJob?.cancel()

        consultJob = viewModelScope.launch {
            val currentDeck = _uiState.value.selectedDeck
            val majorContent = _uiState.value.deckContent?.takeIf { it.deck == currentDeck }
                ?: repository.getMajorDeck(currentDeck).also { loaded ->
                    _uiState.update { it.copy(deckContent = loaded) }
                }

            val minors = if (_uiState.value.fullDeckMode) {
                loadMinorsIfNeeded()?.cards.orEmpty()
            } else {
                emptyList()
            }

            val pool = majorContent.majorArcana + minors
            if (pool.isEmpty()) return@launch

            // Pick a card right away so we can warm Coil's memory cache during the 2s shuffle animation
            val candidates = if (pool.size > 1 && lastDrawnCardId != null) {
                pool.filter { it.id != lastDrawnCardId }
            } else {
                pool
            }
            val selected = candidates[Random.nextInt(candidates.size)]
            val isReversed = Random.nextBoolean()
            lastDrawnCardId = selected.id

            val drawn = DrawnCard(
                card = selected,
                isReversed = isReversed,
                deck = currentDeck
            )

            // Prefetch full card bitmap off the main thread while Pudú shuffles
            prefetchCardBitmap(drawn.card.cardAssetUri(drawn.deck))

            _uiState.update {
                it.copy(
                    consultationState = ConsultationState.Shuffling,
                    selectedDetailCard = null
                )
            }

            delay(SHUFFLE_DURATION_MS)

            _uiState.update {
                it.copy(consultationState = ConsultationState.Revealed(drawn))
            }
        }
    }

    fun toggleArcanaList() {
        val nextShow = !_uiState.value.showArcanaList
        _uiState.update {
            it.copy(
                showArcanaList = nextShow,
                selectedDetailCard = if (!nextShow) null else it.selectedDetailCard,
                searchQuery = if (!nextShow) "" else it.searchQuery
            )
        }
        if (nextShow && _uiState.value.fullDeckMode) {
            viewModelScope.launch { loadMinorsIfNeeded() }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openCardDetail(card: TarotCard) {
        // Prefetch high-res card immediately for smooth sheet opening
        prefetchCardBitmap(card.cardAssetUri(_uiState.value.selectedDeck))
        _uiState.update { it.copy(selectedDetailCard = card) }
    }

    fun closeCardDetail() {
        _uiState.update { it.copy(selectedDetailCard = null) }
    }

    fun openZoomCard(drawn: DrawnCard) {
        _uiState.update { it.copy(zoomCard = drawn) }
    }

    fun closeZoomCard() {
        _uiState.update { it.copy(zoomCard = null) }
    }

    fun toggleContacts() {
        val nextShow = !_uiState.value.showContacts
        _uiState.update { it.copy(showContacts = nextShow) }

        if (nextShow && _uiState.value.contacts.isEmpty()) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoadingContacts = true) }
                val loaded = repository.getContacts()
                _uiState.update {
                    it.copy(
                        contacts = loaded,
                        isLoadingContacts = false
                    )
                }
            }
        }
    }

    private suspend fun loadMinorsIfNeeded(): MinorArcanaContent? {
        _uiState.value.minorContent?.let { return it }
        _uiState.update { it.copy(isLoadingMinors = true) }
        val loaded = repository.getMinorArcana()
        _uiState.update {
            it.copy(
                minorContent = loaded,
                isLoadingMinors = false
            )
        }
        return loaded
    }

    private fun prefetchCardBitmap(assetUri: String) {
        val request = ImageRequest.Builder(app)
            .data(assetUri)
            .size(540, 960)
            .scale(Scale.FIT)
            .precision(Precision.INEXACT)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .allowRgb565(true)
            .build()
        app.imageLoader.enqueue(request)
    }

    companion object {
        private const val SHUFFLE_DURATION_MS = 2000L
    }
}
