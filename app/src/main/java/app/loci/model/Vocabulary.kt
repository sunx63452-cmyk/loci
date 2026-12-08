package app.loci.model

/** Languages Loci can teach or explain in. */
enum class Lang(val code: String) {
    FR("fr"),
    EN("en"),
    ZH("zh");

    companion object {
        /** Languages a learner can study (target). */
        val targets = listOf(FR, EN)

        /** Native languages allowed for a given target: every language except the target itself. */
        fun nativesFor(target: Lang): List<Lang> = entries.filter { it != target }

        /**
         * First-launch (target, native) pair from the system language code: Chinese and French
         * speakers get their own language, everyone else learns French in English.
         */
        fun defaultsForSystem(systemLanguage: String): Pair<Lang, Lang> =
            when (systemLanguage.lowercase()) {
                ZH.code -> FR to ZH
                FR.code -> EN to FR
                else -> FR to EN
            }
    }
}

/** Grammatical gender of a French noun. Loci shows it through the marker shape. */
enum class Gender { MASCULINE, FEMININE }

/**
 * One vocabulary item.
 *
 * @param fr French noun without article, e.g. "croissant".
 * @param gender Gender of the French noun.
 * @param en English word.
 * @param zh Chinese word.
 * @param emoji A single emoji that pictures the word.
 * @param hookEn Short memory hook in English.
 * @param hookZh Short memory hook in Chinese.
 */
data class Word(
    val fr: String,
    val gender: Gender,
    val en: String,
    val zh: String,
    val emoji: String,
    val hookEn: String,
    val hookZh: String,
) {
    /** French article for this noun: l' before a vowel or mute h, otherwise le / la. */
    val frArticle: String
        get() =
            when {
                startsWithVowelSound(fr) -> "l'"
                gender == Gender.MASCULINE -> "le "
                else -> "la "
            }

    /** French noun with its article, e.g. "le croissant", "l'eau". */
    val frWithArticle: String
        get() = frArticle + fr

    /** The word as shown in a given language. French includes the article. */
    fun text(lang: Lang): String =
        when (lang) {
            Lang.FR -> frWithArticle
            Lang.EN -> en
            Lang.ZH -> zh
        }

    /** Memory hook in the learner's native language. French natives read the English hook. */
    fun hook(native: Lang): String = if (native == Lang.ZH) hookZh else hookEn

    /** Gender hint shown next to a French word, e.g. "m." or "f.". */
    val genderMark: String
        get() = if (gender == Gender.MASCULINE) "m." else "f."

    private companion object {
        private val vowels = "aeiouyàâäéèêëîïôöùûüœæh".toSet()

        fun startsWithVowelSound(noun: String): Boolean =
            noun.firstOrNull()?.lowercaseChar()?.let { it in vowels } ?: false
    }
}

/** A themed set of words. Every built-in deck has exactly one word per palace station. */
data class Deck(
    val id: String,
    val titleEn: String,
    val titleZh: String,
    val titleFr: String,
    val emoji: String,
    val words: List<Word>,
) {
    fun title(uiLang: Lang): String =
        when (uiLang) {
            Lang.ZH -> titleZh
            Lang.FR -> titleFr
            Lang.EN -> titleEn
        }

    /** Stable key of a word inside this deck, used to store its Leitner box. */
    fun keyOf(index: Int): String = "$id/${words[index].fr}"
}
