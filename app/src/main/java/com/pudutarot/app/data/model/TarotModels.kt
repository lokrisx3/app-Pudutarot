package com.pudutarot.app.data.model

import androidx.compose.runtime.Immutable
import java.text.Normalizer

enum class TarotDeck(
    val id: String,
    val displayName: String,
    val assetFolder: String,
    val majorJsonAsset: String
) {
    MARSEILLE(
        id = "Marseille",
        displayName = "Marseille",
        assetFolder = "marseille",
        majorJsonAsset = "data/majorArcanaMarseille.json"
    ),
    RIDER(
        id = "Rider",
        displayName = "Rider-Waite",
        assetFolder = "rider",
        majorJsonAsset = "data/majorArcanaRider.json"
    );

    companion object {
        fun fromId(id: String?): TarotDeck =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MARSEILLE
    }
}

enum class TarotSuit(val key: String, val displayName: String) {
    BASTOS("bastos", "Bastos"),
    COPAS("copas", "Copas"),
    ESPADAS("espadas", "Espadas"),
    OROS("oros", "Oros");

    companion object {
        fun parse(raw: String?): TarotSuit? {
            if (raw.isNullOrBlank()) return null
            val normalized = raw.trim().lowercase()
            return when {
                normalized.contains("basto") || normalized.contains("wand") -> BASTOS
                normalized.contains("copa") || normalized.contains("cup") -> COPAS
                normalized.contains("espada") || normalized.contains("sword") -> ESPADAS
                normalized.contains("oro") || normalized.contains("pent") || normalized.contains("coin") -> OROS
                else -> null
            }
        }
    }
}

enum class YesNoSentiment {
    YES,
    NO,
    UNKNOWN
}

@Immutable
data class CardMeaning(
    val upright: String,
    val reversed: String
)

@Immutable
data class TarotCard(
    val id: Int,
    val name: String,
    val normalizedFile: String,
    val suit: TarotSuit? = null,
    val meaning: CardMeaning,
    val history: String = "",
    val elemento: String = "",
    val astrologia: String = "",
    val respuesta: String = "",
    val chakra: String = ""
) {
    val isMajor: Boolean get() = suit == null

    fun cardAssetUri(deck: TarotDeck): String =
        "file:///android_asset/images/cards/${deck.assetFolder}/$normalizedFile"

    fun thumbAssetUri(deck: TarotDeck): String =
        "file:///android_asset/images/thumbs/${deck.assetFolder}/$normalizedFile"

    fun resolvedYesNo(isReversed: Boolean): String {
        val raw = respuesta.trim()
        if (raw.isEmpty()) return "No definido"
        if (!isReversed) return raw
        val plain = stripAccents(raw).lowercase()
        return when (plain) {
            "si", "yes", "positivo", "positiva" -> "No"
            "no", "negativo", "negativa" -> "Sí"
            else -> raw
        }
    }

    fun yesNoSentiment(isReversed: Boolean): YesNoSentiment {
        val value = resolvedYesNo(isReversed)
        val plain = stripAccents(value).lowercase()
        return when (plain) {
            "si", "yes", "affirmative", "positivo", "positiva" -> YesNoSentiment.YES
            "no", "negativo", "negativa" -> YesNoSentiment.NO
            else -> YesNoSentiment.UNKNOWN
        }
    }

    companion object {
        private fun stripAccents(input: String): String {
            val normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
            return normalized.replace(Regex("[\\p{InCombiningDiacriticalMarks}]"), "")
        }
    }
}

@Immutable
data class DeckLink(
    val label: String,
    val url: String
)

@Immutable
data class RecommendedBook(
    val title: String,
    val author: String = "",
    val url: String = ""
)

@Immutable
data class DeckMetadata(
    val history: String,
    val links: List<DeckLink>,
    val books: List<RecommendedBook>
)

@Immutable
data class DeckContent(
    val deck: TarotDeck,
    val metadata: DeckMetadata,
    val majorArcana: List<TarotCard>
)

@Immutable
data class MinorArcanaContent(
    val suitHistories: Map<TarotSuit, String>,
    val cards: List<TarotCard>
) {
    val cardsBySuit: Map<TarotSuit, List<TarotCard>> = cards
        .filter { it.suit != null }
        .groupBy { it.suit!! }
}

@Immutable
data class ContactLink(
    val key: String,
    val label: String,
    val iconKey: String,
    val url: String
)

@Immutable
data class ContactItem(
    val name: String,
    val description: String,
    val logoUrl: String?,
    val links: List<ContactLink>
)

@Immutable
data class DrawnCard(
    val card: TarotCard,
    val isReversed: Boolean,
    val deck: TarotDeck
)
