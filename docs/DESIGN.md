# Loci — a memory palace in your room

Loci turns the room you are standing in into a *method of loci* (memory palace) for
vocabulary. Nine glowing stations appear around you in passthrough. Each station holds
one word. You walk the path once to learn the words, then walk it again with the words
hidden and recall them from the place alone.

Built for the PICO Space Program "Build with AI" hackathon, Android (Spatial SDK) track.

## Why spatial

The method of loci is one of the oldest memory techniques. It works because people
remember *places* well and can hang new facts on them. A flat flashcard app cannot use
that. A headset can: the station is really over there, to your left, next to the real
window. Loci uses three spatial cues per word:

| Cue | How Loci uses it |
| --- | --- |
| Place | Each word has a fixed position along a path around the user, in the real room. |
| Order | Stations form a path with breadcrumb dots, so you recall them as a journey. |
| Shape | For French, the marker shape encodes grammatical gender: sphere = masculine (le), cube = feminine (la). |

## Experience

1. **Launch.** The control panel appears in front of you (about 0.9 m away, at chest
   height). Nine stations appear on an arc in front of you, each a colored marker on a
   thin stem with a word card above it.
2. **Arrange.** Choose the layout (Arc, Ring around you, Spiral that climbs), rotate the
   palace and push it nearer or farther. This lets you line stations up with real
   furniture: "the croissant is on the bookshelf".
3. **Learn.** The current station is highlighted (bigger marker, bright card). Cards show
   the emoji, the word with its article, the translation and a short hook. Tap a card or
   use Next / Previous to walk the path. Tap "Listen" to hear the word (Android
   text-to-speech, if a voice for that language is installed).
4. **Recall.** Cards go blank and show only the station number. At each station you try
   to remember what lived there, ask for a hint (the emoji) if needed, reveal, and grade
   yourself: "Got it" or "Again". At the end you get a score.
5. **Progress.** Grades feed a Leitner spaced-repetition system (5 boxes) that is saved
   on the device. Each card shows its box as dots, and the panel shows how much of the
   deck is mastered.

## Content

Three built-in decks of nine words, chosen for life in France:

- **Café & boulangerie**: croissant, baguette, café, thé, fromage, tarte, eau, gâteau, addition
- **L'appartement**: clé, porte, lit, chaise, lampe, miroir, fenêtre, canapé, douche
- **En ville (Lyon)**: pont, gare, métro, rivière, marché, pharmacie, vélo, mairie, billet

Each word has French (with article and gender), English, Chinese and an emoji.
Learning direction: target language French or English; native language Chinese, English
or French (never the same as the target). UI text follows the native language
(Chinese or English; French natives get English UI).

## Architecture

```
app.loci
├── Main.kt                  DefaultStage { PicoTheme { HomeStage() } }
├── content/HomeStage.kt     Stage root: SpatialView with markers, path, card + panel attachments
├── model/                   Pure Kotlin, no Android or PICO types, unit-tested on the JVM
│   ├── Vocabulary.kt        Lang, Gender, Word, Deck
│   ├── Decks.kt             The three built-in decks
│   ├── Leitner.kt           Box arithmetic: promote, demote, mastery
│   ├── PalaceLayout.kt      Station poses (x, y, z, yaw) for Arc / Ring / Spiral
│   ├── Session.kt           Learn / Recall state machine (immutable, reducer style)
│   └── UiText.kt            UI strings in Chinese and English
├── data/ProgressStore.kt    SharedPreferences persistence of Leitner boxes
├── speech/Speaker.kt        TextToSpeech wrapper (fails quietly when no voice)
└── ui/                      Compose (SpatialUI design system only)
    ├── StationCard.kt       Word card attachment
    └── ControlPanel.kt      Deck, language, layout, mode, progress
```

### Coordinates

Stage space: meters, right-handed, origin at the user's feet, +Y up, forward is -Z.
A station at angle θ (0 = straight ahead, positive to the right) and radius r is at
`(r·sin θ, y, -r·cos θ)` and its card is turned by yaw `-θ` so it faces the user.

### Interaction

All input goes through Compose attachments (cards and the panel), which work with
controllers, hands and gaze-pinch, and which `pico-cli interact` can drive by their
accessibility labels. 3D markers are visual only.

## Scope for later

- Spatial anchors so the palace stays pinned to the room between sessions.
- Custom decks (type or import words).
- Spatial audio chime per station.
