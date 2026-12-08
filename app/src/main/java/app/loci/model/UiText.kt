package app.loci.model

/** UI strings. Chinese natives get Chinese; everyone else gets English. */
data class UiText(
    val appSubtitle: String,
    val deck: String,
    val learning: String,
    val iSpeak: String,
    val palace: String,
    val arc: String,
    val ring: String,
    val spiral: String,
    val rotateLeft: String,
    val rotateRight: String,
    val nearer: String,
    val farther: String,
    val learn: String,
    val recall: String,
    val previous: String,
    val next: String,
    val listen: String,
    val hint: String,
    val reveal: String,
    val gotIt: String,
    val again: String,
    val station: String,
    val mastered: String,
    val learnGuide: String,
    val recallGuide: String,
    val recallDone: String,
    val recallAgain: String,
    val whatWasHere: String,
    val langNames: Map<Lang, String>,
) {
    fun stationOf(i: Int, total: Int): String = station.format(i + 1, total)

    fun score(correct: Int, total: Int): String = recallDone.format(correct, total)

    companion object {
        private val langNamesZh = mapOf(Lang.FR to "法语", Lang.EN to "英语", Lang.ZH to "中文")
        private val langNamesEn = mapOf(Lang.FR to "Français", Lang.EN to "English", Lang.ZH to "中文")

        val zh =
            UiText(
                appSubtitle = "把单词放进你的房间",
                deck = "词库",
                learning = "我在学",
                iSpeak = "我会说",
                palace = "宫殿布局",
                arc = "弧形",
                ring = "环绕",
                spiral = "螺旋",
                rotateLeft = "向左转",
                rotateRight = "向右转",
                nearer = "拉近",
                farther = "推远",
                learn = "学习",
                recall = "回忆",
                previous = "上一站",
                next = "下一站",
                listen = "听发音",
                hint = "提示",
                reveal = "揭晓",
                gotIt = "记住了",
                again = "再来",
                station = "第 %d 站 · 共 %d 站",
                mastered = "已掌握",
                learnGuide = "沿着路径走一遍，把每个词和它的位置联系起来。",
                recallGuide = "单词藏起来了。看着每个位置，回想那里放的是什么。",
                recallDone = "完成！记住了 %d / %d 个",
                recallAgain = "再走一遍",
                whatWasHere = "这里放的是什么？",
                langNames = langNamesZh,
            )

        val en =
            UiText(
                appSubtitle = "Place words in your room",
                deck = "Deck",
                learning = "I'm learning",
                iSpeak = "I speak",
                palace = "Palace layout",
                arc = "Arc",
                ring = "Ring",
                spiral = "Spiral",
                rotateLeft = "Turn left",
                rotateRight = "Turn right",
                nearer = "Nearer",
                farther = "Farther",
                learn = "Learn",
                recall = "Recall",
                previous = "Previous",
                next = "Next",
                listen = "Listen",
                hint = "Hint",
                reveal = "Reveal",
                gotIt = "Got it",
                again = "Again",
                station = "Station %d of %d",
                mastered = "mastered",
                learnGuide = "Walk the path once and tie each word to its place.",
                recallGuide = "The words are hidden. Look at each place and recall what lived there.",
                recallDone = "Done! You recalled %d / %d",
                recallAgain = "Walk again",
                whatWasHere = "What was here?",
                langNames = langNamesEn,
            )

        fun forNative(native: Lang): UiText = if (native == Lang.ZH) zh else en
    }
}
