package app.loci.data

import android.content.Context
import app.loci.model.Deck
import app.loci.model.Decks
import app.loci.model.Lang
import app.loci.model.LayoutKind
import app.loci.model.Leitner
import app.loci.model.PalaceSettings
import java.util.Locale

/** The learner's choices, restored on the next launch. */
data class Prefs(
    val deckId: String = Decks.cafe.id,
    val target: Lang = Lang.FR,
    val native: Lang = Lang.ZH,
    val palace: PalaceSettings = PalaceSettings(),
) {
    val deck: Deck
        get() = Decks.byId(deckId)

    /** Picks a new target and keeps the native language valid (never equal to the target). */
    fun withTarget(newTarget: Lang): Prefs {
        val newNative = if (native == newTarget) Lang.nativesFor(newTarget).first() else native
        return copy(target = newTarget, native = newNative)
    }

    fun withNative(newNative: Lang): Prefs =
        if (newNative == target) this else copy(native = newNative)
}

/** Saves Leitner boxes and preferences in SharedPreferences. Small and synchronous on purpose. */
class ProgressStore(context: Context) {
    private val sp = context.getSharedPreferences("loci.progress", Context.MODE_PRIVATE)

    fun boxes(deck: Deck): List<Int> =
        deck.words.indices.map { sp.getInt(BOX_PREFIX + deck.keyOf(it), Leitner.NEW) }

    fun saveBox(deck: Deck, index: Int, box: Int) {
        sp.edit().putInt(BOX_PREFIX + deck.keyOf(index), box).apply()
    }

    fun loadPrefs(): Prefs {
        val defaults = Prefs()
        val (systemTarget, systemNative) = Lang.defaultsForSystem(Locale.getDefault().language)
        val target = langOr(sp.getString(KEY_TARGET, null), systemTarget)
        val native = langOr(sp.getString(KEY_NATIVE, null), systemNative)
        val kind =
            LayoutKind.entries.firstOrNull { it.name == sp.getString(KEY_LAYOUT, null) }
                ?: defaults.palace.kind
        val palace =
            PalaceSettings(
                kind = kind,
                radius =
                    sp.getFloat(KEY_RADIUS, defaults.palace.radius)
                        .coerceIn(PalaceSettings.MIN_RADIUS, PalaceSettings.MAX_RADIUS),
                rotationDeg = sp.getFloat(KEY_ROTATION, defaults.palace.rotationDeg),
            )
        val prefs =
            Prefs(
                deckId = Decks.byId(sp.getString(KEY_DECK, null) ?: defaults.deckId).id,
                palace = palace,
            )
        return prefs.withTarget(target).withNative(native)
    }

    fun savePrefs(prefs: Prefs) {
        sp.edit()
            .putString(KEY_DECK, prefs.deckId)
            .putString(KEY_TARGET, prefs.target.name)
            .putString(KEY_NATIVE, prefs.native.name)
            .putString(KEY_LAYOUT, prefs.palace.kind.name)
            .putFloat(KEY_RADIUS, prefs.palace.radius)
            .putFloat(KEY_ROTATION, prefs.palace.rotationDeg)
            .apply()
    }

    private fun langOr(name: String?, fallback: Lang): Lang =
        Lang.entries.firstOrNull { it.name == name } ?: fallback

    private companion object {
        const val BOX_PREFIX = "box/"
        const val KEY_DECK = "deck"
        const val KEY_TARGET = "target"
        const val KEY_NATIVE = "native"
        const val KEY_LAYOUT = "layout"
        const val KEY_RADIUS = "radius"
        const val KEY_ROTATION = "rotation"
    }
}
