package com.pudutarot.app.data

import android.content.Context
import com.pudutarot.app.data.model.TarotDeck

class ThemePreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isNightMode: Boolean
        get() = prefs.getBoolean(KEY_IS_NIGHT, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_NIGHT, value).apply()

    var selectedDeck: TarotDeck
        get() = TarotDeck.fromId(prefs.getString(KEY_DECK, TarotDeck.MARSEILLE.id))
        set(value) = prefs.edit().putString(KEY_DECK, value.id).apply()

    var fullDeckMode: Boolean
        get() = prefs.getBoolean(KEY_FULL_DECK, false)
        set(value) = prefs.edit().putBoolean(KEY_FULL_DECK, value).apply()

    companion object {
        private const val PREFS_NAME = "pudutarot_prefs"
        private const val KEY_IS_NIGHT = "is_night"
        private const val KEY_DECK = "selected_deck"
        private const val KEY_FULL_DECK = "full_deck_mode"
    }
}
