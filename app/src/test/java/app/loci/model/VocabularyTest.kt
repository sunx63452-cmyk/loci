package app.loci.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VocabularyTest {
    @Test
    fun everyDeckFillsEveryStation() {
        for (deck in Decks.all) {
            assertEquals(deck.id, Decks.STATIONS, deck.words.size)
        }
    }

    @Test
    fun deckIdsAndWordKeysAreUnique() {
        assertEquals(Decks.all.size, Decks.all.map { it.id }.toSet().size)
        val keys = Decks.all.flatMap { deck -> deck.words.indices.map(deck::keyOf) }
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test
    fun everyWordHasAllFields() {
        for (word in Decks.all.flatMap { it.words }) {
            for (field in listOf(word.fr, word.en, word.zh, word.emoji, word.hookEn, word.hookZh)) {
                assertTrue("blank field in ${word.fr}", field.isNotBlank())
            }
        }
    }

    @Test
    fun frenchArticleFollowsGenderAndElision() {
        assertEquals("le croissant", Decks.cafe.words.first { it.fr == "croissant" }.frWithArticle)
        assertEquals("la baguette", Decks.cafe.words.first { it.fr == "baguette" }.frWithArticle)
        assertEquals("l'eau", Decks.cafe.words.first { it.fr == "eau" }.frWithArticle)
        assertEquals("l'addition", Decks.cafe.words.first { it.fr == "addition" }.frWithArticle)
    }

    @Test
    fun textPicksTheRequestedLanguage() {
        val key = Decks.apartment.words.first()
        assertEquals("la clé", key.text(Lang.FR))
        assertEquals("key", key.text(Lang.EN))
        assertEquals("钥匙", key.text(Lang.ZH))
    }

    @Test
    fun hookFallsBackToEnglishForNonChineseNatives() {
        val word = Decks.city.words.first()
        assertEquals(word.hookZh, word.hook(Lang.ZH))
        assertEquals(word.hookEn, word.hook(Lang.EN))
        assertEquals(word.hookEn, word.hook(Lang.FR))
    }

    @Test
    fun nativeLanguagesExcludeTheTarget() {
        for (target in Lang.targets) {
            val natives = Lang.nativesFor(target)
            assertFalse(target in natives)
            assertEquals(Lang.entries.size - 1, natives.size)
        }
    }

    @Test
    fun firstLaunchLanguagesFollowTheSystem() {
        assertEquals(Lang.FR to Lang.ZH, Lang.defaultsForSystem("zh"))
        assertEquals(Lang.EN to Lang.FR, Lang.defaultsForSystem("fr"))
        assertEquals(Lang.FR to Lang.EN, Lang.defaultsForSystem("en"))
        assertEquals(Lang.FR to Lang.EN, Lang.defaultsForSystem("de"))
        for (code in listOf("zh", "fr", "en", "")) {
            val (target, native) = Lang.defaultsForSystem(code)
            assertTrue(target in Lang.targets)
            assertTrue(native in Lang.nativesFor(target))
        }
    }

    @Test
    fun unknownDeckIdFallsBackToFirstDeck() {
        assertEquals(Decks.cafe, Decks.byId("nope"))
        assertEquals(Decks.city, Decks.byId("city"))
    }

    @Test
    fun uiTextFollowsNativeLanguage() {
        assertEquals(UiText.zh, UiText.forNative(Lang.ZH))
        assertEquals(UiText.en, UiText.forNative(Lang.FR))
        assertEquals("Station 3 of 9", UiText.en.stationOf(2, 9))
        assertEquals("Done! You recalled 7 / 9", UiText.en.score(7, 9))
    }
}
