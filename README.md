# Loci — a memory palace in your room

Loci turns the room around you into a **memory palace** for vocabulary. Nine glowing
stations stand along a path in passthrough. Each station holds one word. Walk the path once
to learn the words, then walk it again with the words hidden and recall each one from its
place alone.

Built for the PICO Space Program "Build with AI" hackathon (Android / Spatial SDK track).

![Loci in the PICO emulator](docs/images/hero.png)

## Why it needs a headset

The *method of loci* is one of the oldest memory techniques: people remember places very
well, so you hang new facts on places you know. A flat flashcard app cannot do that. In
mixed reality the station really is over there, next to your real window. Loci gives every
word three spatial cues:

- **Place.** A fixed spot along a path around you, in your own room.
- **Order.** Breadcrumb dots join the stations, so you recall them as a journey.
- **Shape.** For French, the marker shape encodes grammatical gender: sphere = masculine
  (*le*), cube = feminine (*la*). Gender is the thing French learners forget most.

## Features

- Three decks for everyday life in France: café and bakery, the apartment, the city (Lyon).
- Learn French or English, explained in Chinese, English or French. The first launch follows
  the system language (Chinese or French speakers get their own language, everyone else
  learns French in English); change it any time on the panel.
- **Learn mode**: cards show the emoji, the word with its article, the translation and a
  short memory hook. Walk with Next / Previous or tap a card. "Listen" reads the word aloud
  with the system text-to-speech voice, when one is installed.
- **Recall mode**: cards go blank. At each station, ask for a hint (the emoji) if you need
  it, reveal, then grade yourself "Got it" or "Again". You get a score at the end.
- **Spaced repetition**: grades feed a five-box Leitner system saved on the device. Each card
  shows its box; the panel shows how much of the deck you have mastered.
- **Arrange the palace**: Arc in front of you, Ring all around you, or a Spiral that climbs.
  Turn the palace and push it nearer or farther to line stations up with real furniture.
- Every control has an accessibility label, so the app works with screen readers and can be
  driven by `pico-cli interact`.

| Learn | Recall | Spiral |
| --- | --- | --- |
| ![Learn mode](docs/images/learn.png) | ![Recall mode](docs/images/recall.png) | ![Spiral layout](docs/images/spiral.png) |

The same palace with Chinese explanations: [docs/images/hero-zh.png](docs/images/hero-zh.png).

## Try it (judges)

No headset needed: Loci runs in the official PICO emulator.

1. Download `loci-v1.0.0.apk` from the [latest release](../../releases/latest).
2. Start the PICO emulator, then install and launch the app:

   ```powershell
   pico-cli emulator start
   pico-cli app install loci-v1.0.0.apk --replace
   pico-cli app launch app.loci
   ```

3. The control panel sits in front of you, a little below eye level; the nine stations stand
   on an arc behind it, each with a word card.
4. **Learn**: tap a card, or use *Next* / *Previous*. *Listen* reads the word aloud when a
   text-to-speech voice is installed.
5. **Recall**: press *Recall*. At each station use *Hint*, *Reveal*, then *Got it* or
   *Again*. The score appears at the end.
6. **Palace layout**: try *Ring* and *Spiral*, then *Turn left* / *Turn right* /
   *Nearer* / *Farther*.

## Build and run

Requirements: JDK 17 or newer, Android SDK platform 35, and the PICO emulator (or a PICO
device) set up with [pico-cli](https://developer.picoxr.com/).

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
pico-cli emulator start
pico-cli app install app\build\outputs\apk\debug\app-debug.apk --replace
pico-cli app launch app.loci
```

The unit tests cover the vocabulary data, the Leitner arithmetic, the palace geometry
(positions, card orientation, breadcrumb paths) and the Learn / Recall state machine.

## How it is built

- Kotlin, Jetpack Compose and PICO Spatial SDK 6.3.4, in a Full Space stage with
  passthrough (Mixed style).
- One `SpatialView` holds the 3D markers, stems and breadcrumbs (primitive meshes with
  unlit materials) and the Compose attachments (nine word cards and the control panel).
- All logic lives in a pure Kotlin `model` package with no Android or PICO types, so it is
  tested on the JVM. See [docs/DESIGN.md](docs/DESIGN.md).

## Built with AI

This project was built with AI tools, as the hackathon asks:

- **Claude Code** (Anthropic, model Claude Opus 5.5) wrote the design document, all Kotlin
  code and tests, and ran the build.
- **pico-cli and the PICO agentic tools plugin** let the agent start the emulator, install
  and launch the app, take spatial screenshots from chosen camera angles, and test the UI by
  clicking controls through their accessibility labels.
- The **PICO Spatial SDK knowledge vault** (installed by pico-cli) was the agent's API
  reference.

The author chose the idea, directed the work and reviewed the results. Prompt logs are
available on request.

## License

[MIT](LICENSE)
