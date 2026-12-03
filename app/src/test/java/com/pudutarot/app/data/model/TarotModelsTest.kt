package com.pudutarot.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class TarotModelsTest {

    private val foolCard = TarotCard(
        id = 0,
        name = "El Loco",
        normalizedFile = "arcanosmayores/0loco.jpg",
        suit = null,
        meaning = CardMeaning(
            upright = "Nuevos comienzos",
            reversed = "Imprudencia"
        ),
        elemento = "Aire",
        astrologia = "Urano",
        respuesta = "Sí"
    )

    @Test
    fun resolvedYesNo_flipsAnswerWhenReversed() {
        assertEquals("Sí", foolCard.resolvedYesNo(isReversed = false))
        assertEquals("No", foolCard.resolvedYesNo(isReversed = true))
        assertEquals(YesNoSentiment.YES, foolCard.yesNoSentiment(isReversed = false))
        assertEquals(YesNoSentiment.NO, foolCard.yesNoSentiment(isReversed = true))
    }

    @Test
    fun assetUris_pointToFullAndThumbnailLowercaseFolders() {
        assertEquals(
            "file:///android_asset/images/cards/marseille/arcanosmayores/0loco.jpg",
            foolCard.cardAssetUri(TarotDeck.MARSEILLE)
        )
        assertEquals(
            "file:///android_asset/images/thumbs/rider/arcanosmayores/0loco.jpg",
            foolCard.thumbAssetUri(TarotDeck.RIDER)
        )
    }

    @Test
    fun suitParser_handlesSpanishAndEnglishVariants() {
        assertEquals(TarotSuit.BASTOS, TarotSuit.parse("Bastos"))
        assertEquals(TarotSuit.COPAS, TarotSuit.parse("Copas"))
        assertEquals(TarotSuit.ESPADAS, TarotSuit.parse("Espadas"))
        assertEquals(TarotSuit.OROS, TarotSuit.parse("Oros"))
        assertEquals(TarotSuit.OROS, TarotSuit.parse("Pentacles"))
        assertEquals(null, TarotSuit.parse(null))
    }
}
