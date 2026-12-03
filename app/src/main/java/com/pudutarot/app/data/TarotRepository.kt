package com.pudutarot.app.data

import android.content.Context
import com.pudutarot.app.data.model.CardMeaning
import com.pudutarot.app.data.model.ContactItem
import com.pudutarot.app.data.model.ContactLink
import com.pudutarot.app.data.model.DeckContent
import com.pudutarot.app.data.model.DeckLink
import com.pudutarot.app.data.model.DeckMetadata
import com.pudutarot.app.data.model.MinorArcanaContent
import com.pudutarot.app.data.model.RecommendedBook
import com.pudutarot.app.data.model.TarotCard
import com.pudutarot.app.data.model.TarotDeck
import com.pudutarot.app.data.model.TarotSuit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URI
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads and caches tarot decks, minor arcana, and contacts from local assets.
 *
 * Performance strategies:
 * - Parses JSON off the main thread on Dispatchers.IO.
 * - Caches parsed Major Arcana decks in memory so switching decks is instant.
 * - Lazily loads Minor Arcana (56 cards) only when "Tarot Completo" is enabled.
 * - Lazily loads contacts only when the contacts section is opened.
 * - Strips UTF-8 BOM defensively and normalizes all asset paths to lowercase .jpg.
 */
class TarotRepository(private val appContext: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val majorCache = ConcurrentHashMap<TarotDeck, DeckContent>()
    private val majorMutex = Mutex()

    @Volatile
    private var minorCache: MinorArcanaContent? = null
    private val minorMutex = Mutex()

    @Volatile
    private var contactsCache: List<ContactItem>? = null
    private val contactsMutex = Mutex()

    suspend fun getMajorDeck(deck: TarotDeck): DeckContent {
        majorCache[deck]?.let { return it }
        return majorMutex.withLock {
            majorCache[deck]?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                parseMajorDeck(deck)
            }
            majorCache[deck] = loaded
            loaded
        }
    }

    suspend fun getMinorArcana(): MinorArcanaContent {
        minorCache?.let { return it }
        return minorMutex.withLock {
            minorCache?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                parseMinorArcana()
            }
            minorCache = loaded
            loaded
        }
    }

    suspend fun getContacts(): List<ContactItem> {
        contactsCache?.let { return it }
        return contactsMutex.withLock {
            contactsCache?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                parseContacts()
            }
            contactsCache = loaded
            loaded
        }
    }

    private fun readAssetJsonArray(assetPath: String): JsonArray {
        val raw = appContext.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }.trimStart('\uFEFF')
        return json.parseToJsonElement(raw).jsonArray
    }

    private fun parseMajorDeck(deck: TarotDeck): DeckContent {
        val array = readAssetJsonArray(deck.majorJsonAsset)
        val firstObj = array.firstOrNull()?.asObjectOrNull()

        val rawHistory = firstObj?.stringField("HistoryDeck", "History").orEmpty()
        val history = if (rawHistory.isBlank() && deck == TarotDeck.MARSEILLE) {
            DEFAULT_MARSEILLE_HISTORY
        } else {
            rawHistory
        }

        val links = parseDeckLinks(firstObj?.get("links") ?: firstObj?.get("Links"))
        val books = parseBooks(
            firstObj?.get("libros")
                ?: firstObj?.get("Libros")
                ?: firstObj?.get("books")
                ?: firstObj?.get("Books")
        )

        val cards = array.mapNotNull { elem ->
            val obj = elem.asObjectOrNull() ?: return@mapNotNull null
            parseCard(obj)
        }

        return DeckContent(
            deck = deck,
            metadata = DeckMetadata(
                history = history,
                links = links,
                books = books
            ),
            majorArcana = cards
        )
    }

    private fun parseMinorArcana(): MinorArcanaContent {
        val array = readAssetJsonArray(MINOR_ARCANA_ASSET)
        val firstObj = array.firstOrNull()?.asObjectOrNull()

        val suitHistories = buildMap {
            firstObj?.stringField("historyBastos")?.takeIf { it.isNotBlank() }?.let {
                put(TarotSuit.BASTOS, it)
            }
            firstObj?.stringField("historyCopas")?.takeIf { it.isNotBlank() }?.let {
                put(TarotSuit.COPAS, it)
            }
            firstObj?.stringField("historyEspadas")?.takeIf { it.isNotBlank() }?.let {
                put(TarotSuit.ESPADAS, it)
            }
            firstObj?.stringField("historyOros")?.takeIf { it.isNotBlank() }?.let {
                put(TarotSuit.OROS, it)
            }
        }

        val cards = array.mapNotNull { elem ->
            val obj = elem.asObjectOrNull() ?: return@mapNotNull null
            parseCard(obj)
        }

        return MinorArcanaContent(
            suitHistories = suitHistories,
            cards = cards
        )
    }

    private fun parseCard(obj: JsonObject): TarotCard? {
        val id = obj["id"]?.asPrimitiveOrNull()?.intOrNull ?: return null
        val name = obj.stringField("name").orEmpty()
        if (name.isBlank()) return null

        val rawFile = obj.stringField("file").orEmpty()
        val meaningObj = obj["meaning"]?.asObjectOrNull()
        val fallbackDesc = obj.stringField("description").orEmpty()
        val upright = meaningObj?.stringField("upright").takeUnless { it.isNullOrBlank() } ?: fallbackDesc
        val reversed = meaningObj?.stringField("reversed").orEmpty()

        return TarotCard(
            id = id,
            name = name,
            normalizedFile = normalizeCardFilePath(rawFile),
            suit = TarotSuit.parse(obj.stringField("suit")),
            meaning = CardMeaning(upright = upright, reversed = reversed),
            history = obj.stringField("history").orEmpty(),
            elemento = obj.stringField("elemento", "element").orEmpty(),
            astrologia = obj.stringField("astrologia", "astrology").orEmpty(),
            respuesta = obj.stringField(
                "respuesta",
                "respuestaSiNo",
                "respuestaYesNo",
                "siNo",
                "yesno",
                "yesNo"
            ).orEmpty(),
            chakra = obj.stringField("chakra").orEmpty()
        )
    }

    private fun normalizeCardFilePath(rawFile: String): String {
        val cleaned = rawFile.trim().replace('\\', '/').lowercase()
        if (cleaned.isEmpty()) return "arcanosmayores/0loco.jpg"
        return if (cleaned.endsWith(".jpg") || cleaned.endsWith(".jpeg") || cleaned.endsWith(".png") || cleaned.endsWith(".webp")) {
            cleaned.replace(Regex("\\.(jpeg|jpg)$"), ".jpg")
        } else {
            "$cleaned.jpg"
        }
    }

    private fun parseDeckLinks(element: JsonElement?): List<DeckLink> {
        val obj = element?.asObjectOrNull() ?: return emptyList()
        return obj.entries.mapNotNull { (key, value) ->
            when (value) {
                is JsonPrimitive -> {
                    val url = value.contentOrNull?.trim().orEmpty()
                    if (url.isNotEmpty()) DeckLink(label = key, url = url) else null
                }
                is JsonObject -> {
                    val url = value.stringField("url").orEmpty().trim()
                    val label = value.stringField("label").takeUnless { it.isNullOrBlank() } ?: key
                    if (url.isNotEmpty()) DeckLink(label = label, url = url) else null
                }
                else -> null
            }
        }
    }

    private fun parseBooks(element: JsonElement?): List<RecommendedBook> {
        val array = (element as? JsonArray) ?: return emptyList()
        return array.mapNotNull { entry ->
            when (entry) {
                is JsonPrimitive -> {
                    val title = entry.contentOrNull?.trim().orEmpty()
                    if (title.isNotEmpty()) RecommendedBook(title = title) else null
                }
                is JsonObject -> {
                    val title = entry.stringField("title", "name", "label").orEmpty().trim()
                    if (title.isEmpty()) return@mapNotNull null
                    val author = entry.stringField("author", "autor").orEmpty().trim()
                    val url = entry.stringField("url", "link").orEmpty().trim()
                    RecommendedBook(title = title, author = author, url = url)
                }
                else -> null
            }
        }
    }

    private fun parseContacts(): List<ContactItem> {
        return runCatching {
            val array = readAssetJsonArray(CONTACTS_ASSET)
            array.mapNotNull { elem ->
                val obj = elem.asObjectOrNull() ?: return@mapNotNull null
                val name = obj.stringField("name").orEmpty().trim()
                if (name.isEmpty()) return@mapNotNull null
                val description = obj.stringField("description").orEmpty().trim()
                val linksObj = obj["links"]?.asObjectOrNull()

                val rawLogo = obj.stringField("logo") ?: linksObj?.stringField("logo")
                val logoUrl = rawLogo?.trim()?.takeIf { it.isNotEmpty() }?.let(::normalizeImgurUrl)

                val contactLinks = linksObj?.entries?.mapNotNull { (key, value) ->
                    if (key.equals("logo", ignoreCase = true)) return@mapNotNull null
                    when (value) {
                        is JsonPrimitive -> {
                            val url = value.contentOrNull?.trim().orEmpty()
                            if (url.isEmpty()) return@mapNotNull null
                            ContactLink(
                                key = key,
                                label = key.replaceFirstChar { it.uppercase() },
                                iconKey = key.lowercase(),
                                url = normalizeImgurUrl(url)
                            )
                        }
                        is JsonObject -> {
                            val url = value.stringField("url").orEmpty().trim()
                            if (url.isEmpty()) return@mapNotNull null
                            val iconKey = value.stringField("icon").takeUnless { it.isNullOrBlank() } ?: key
                            val label = value.stringField("label").takeUnless { it.isNullOrBlank() }
                                ?: key.replaceFirstChar { it.uppercase() }
                            ContactLink(
                                key = key,
                                label = label,
                                iconKey = iconKey.lowercase(),
                                url = normalizeImgurUrl(url)
                            )
                        }
                        else -> null
                    }
                }.orEmpty()

                ContactItem(
                    name = name,
                    description = description,
                    logoUrl = logoUrl,
                    links = contactLinks
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun normalizeImgurUrl(url: String): String {
        if (!url.contains("imgur.com") || url.contains("i.imgur.com")) return url
        return runCatching {
            val uri = URI(url)
            val parts = uri.path.split('/').filter { it.isNotBlank() }
            val last = parts.lastOrNull()
            if (last != null && !last.contains("a") && !last.contains("gallery")) {
                "https://i.imgur.com/$last.jpg"
            } else {
                url
            }
        }.getOrDefault(url)
    }

    private fun JsonElement.asObjectOrNull(): JsonObject? = this as? JsonObject
    private fun JsonElement.asPrimitiveOrNull(): JsonPrimitive? = this as? JsonPrimitive

    private fun JsonObject.stringField(vararg keys: String): String? {
        for (k in keys) {
            val v = this[k]?.asPrimitiveOrNull()?.contentOrNull
            if (v != null) return v
        }
        return null
    }

    companion object {
        private const val MINOR_ARCANA_ASSET = "data/minorArcana.json"
        private const val CONTACTS_ASSET = "data/contacts.json"
        private const val DEFAULT_MARSEILLE_HISTORY =
            "El Tarot de Marsella es uno de los mazos tradicionales más antiguos y usados en la cartomancia europea. Sus imágenes provienen de estilos renacentistas y folclóricos, enfocadas en símbolos arquetípicos y en una iconografía más sobria que otros mazos modernos."
    }
}
