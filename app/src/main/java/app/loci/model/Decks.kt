package app.loci.model

import app.loci.model.Gender.FEMININE
import app.loci.model.Gender.MASCULINE

/** The built-in decks. Each has [STATIONS] words, one per palace station. */
object Decks {
    const val STATIONS = 9

    val cafe =
        Deck(
            id = "cafe",
            titleEn = "Café & bakery",
            titleZh = "咖啡馆与面包店",
            titleFr = "Café & boulangerie",
            emoji = "☕",
            words =
                listOf(
                    Word("croissant", MASCULINE, "croissant", "牛角面包", "🥐",
                        "Shaped like a growing (croissant) moon.", "形状像一弯新月。"),
                    Word("baguette", FEMININE, "baguette", "法棍", "🥖",
                        "A long thin stick — like a magic wand.", "又细又长，像一根魔杖。"),
                    Word("café", MASCULINE, "coffee", "咖啡", "☕",
                        "Order \"un café\" and you get an espresso.", "点 un café 会得到一杯浓缩。"),
                    Word("thé", MASCULINE, "tea", "茶", "🍵",
                        "Sounds like \"tay\" — close to Chinese 茶 (chá).", "读音像 tay，和“茶”有点像。"),
                    Word("fromage", MASCULINE, "cheese", "奶酪", "🧀",
                        "France has over a thousand kinds.", "法国有上千种奶酪。"),
                    Word("tarte", FEMININE, "tart", "水果挞", "🥧",
                        "Tarte = tart: almost the same word.", "tarte 和英文 tart 几乎一样。"),
                    Word("eau", FEMININE, "water", "水", "💧",
                        "Three letters, one sound: \"o\".", "三个字母只读一个音：o。"),
                    Word("gâteau", MASCULINE, "cake", "蛋糕", "🍰",
                        "The hat (^) on the a hides an old s.", "a 上的小帽子 ^ 藏着一个消失的 s。"),
                    Word("addition", FEMININE, "the bill", "账单", "🧾",
                        "The bill adds things up: l'addition.", "账单就是把东西加起来：addition。"),
                ),
        )

    val apartment =
        Deck(
            id = "apartment",
            titleEn = "The apartment",
            titleZh = "公寓",
            titleFr = "L'appartement",
            emoji = "🏠",
            words =
                listOf(
                    Word("clé", FEMININE, "key", "钥匙", "🔑",
                        "A key closes things: clé ~ close.", "钥匙用来关门：clé 像 close。"),
                    Word("porte", FEMININE, "door", "门", "🚪",
                        "A door is a port into a room.", "门是房间的“港口” port。"),
                    Word("lit", MASCULINE, "bed", "床", "🛏️",
                        "Sounds like \"lee\": lie down on le lit.", "读作 lee，躺 (lie) 在床上。"),
                    Word("chaise", FEMININE, "chair", "椅子", "🪑",
                        "Chaise longue = long chair.", "chaise longue 就是“长椅子”。"),
                    Word("lampe", FEMININE, "lamp", "台灯", "💡",
                        "Lampe = lamp plus an e.", "lampe = lamp 加一个 e。"),
                    Word("miroir", MASCULINE, "mirror", "镜子", "🪞",
                        "Mirror with a French accent.", "就是带法国口音的 mirror。"),
                    Word("fenêtre", FEMININE, "window", "窗户", "🪟",
                        "Fenêtre ~ defenestrate: out of the window.", "defenestrate＝扔出窗外。"),
                    Word("canapé", MASCULINE, "sofa", "沙发", "🛋️",
                        "Also the name of a tiny party snack.", "也是派对小点心的名字。"),
                    Word("douche", FEMININE, "shower", "淋浴", "🚿",
                        "Say \"doosh\" — the sound of the water.", "读 doosh，像水声。"),
                ),
        )

    val city =
        Deck(
            id = "city",
            titleEn = "In town (Lyon)",
            titleZh = "城市里（里昂）",
            titleFr = "En ville (Lyon)",
            emoji = "🌉",
            words =
                listOf(
                    Word("pont", MASCULINE, "bridge", "桥", "🌉",
                        "Lyon has dozens across the Rhône and Saône.", "里昂的罗讷河和索恩河上有几十座桥。"),
                    Word("gare", FEMININE, "train station", "火车站", "🚉",
                        "Lyon Part-Dieu is la gare for the TGV.", "里昂 Part-Dieu 就是高铁站 la gare。"),
                    Word("métro", MASCULINE, "subway", "地铁", "🚇",
                        "Short for chemin de fer métropolitain.", "全称是“都市铁路”。"),
                    Word("rivière", FEMININE, "river", "河", "🏞️",
                        "Rivière ~ river.", "rivière 和 river 很像。"),
                    Word("marché", MASCULINE, "market", "市场", "🧺",
                        "Marché ~ market: same root.", "marché 和 market 同源。"),
                    Word("pharmacie", FEMININE, "pharmacy", "药店", "💊",
                        "Look for the green cross.", "找绿色十字招牌。"),
                    Word("vélo", MASCULINE, "bike", "自行车", "🚲",
                        "Vélo ~ velocity: speed on two wheels.", "vélo 像 velocity，两个轮子的速度。"),
                    Word("mairie", FEMININE, "town hall", "市政厅", "🏛️",
                        "Where le maire (the mayor) works.", "市长 le maire 办公的地方。"),
                    Word("billet", MASCULINE, "ticket", "票", "🎫",
                        "Billet ~ bill: a small paper.", "billet 像 bill，一张小纸片。"),
                ),
        )

    val all: List<Deck> = listOf(cafe, apartment, city)

    fun byId(id: String): Deck = all.firstOrNull { it.id == id } ?: cafe
}
