# Devpost submission text (copy into the form)

---

## Project name
Loci: a memory palace in your room

## Elevator pitch (tagline)
Learn vocabulary with the oldest memory trick there is: Loci places nine words at nine spots around your real room, then hides them and asks you to recall each one from its place.

## Track and categories
Android Track (PICO Spatial SDK, Kotlin). Also entering: Best Use of Agentic Workflow, and Best Student/Lab/Uni/Club Project (University Cup).

## About the project

### Inspiration
I moved to France to study, and vocabulary is my daily fight: the café, the apartment, the train station. Flashcard apps never stuck, and French grammatical gender (*le* or *la*?) stuck even less. The *method of loci* is the memory technique champions use: you remember places very well, so you hang new facts on places you know. A phone can only fake that. Mixed reality can do it for real: the word "fenêtre" really does sit next to my real window.

### What it does
* **Nine stations in your room.** In passthrough, nine glowing stations stand along a path around you, each with one word card.
* **Three spatial cues per word:**
  * **Place**: a fixed spot in your own room;
  * **Order**: breadcrumb dots join the stations into a journey;
  * **Shape**: for French, the marker shape encodes gender (sphere = masculine *le*, cube = feminine *la*).
* **Learn mode**: each card shows an emoji, the word with its article, the translation and a short memory hook. "Listen" reads the word aloud with the system voice.
* **Recall mode**: the cards go blank. At each station you ask for a hint if you need it, reveal, and grade yourself. You get a score at the end.
* **Spaced repetition**: grades feed a five-box Leitner system saved on the device, so each card shows how well you know it.
* **Arrange the palace**: Arc in front of you, Ring all around you, or a Spiral that climbs. Turn it and push it nearer or farther to line stations up with your real furniture.
* **Three decks for daily life in France** (café & bakery, the apartment, the city), learning French or English, explained in Chinese, English or French.

### How I built it
* **Kotlin, Jetpack Compose and PICO Spatial SDK 6.3.4**, in a Full Space stage with passthrough. One `SpatialView` holds the 3D markers, stems and breadcrumb path (primitive meshes, unlit materials) plus Compose attachments for the nine word cards and the control panel. All 2D UI uses the SpatialUI design system (`PicoTheme`).
* **Pure, tested logic.** Vocabulary, Leitner arithmetic, palace geometry (station poses, card yaw, breadcrumb paths) and the Learn/Recall state machine live in a Kotlin package with no Android or PICO types: 36 JVM unit tests.
* **Built with an AI coding agent.** Claude Code (Anthropic, model Claude Opus 5.5) wrote the design document, all Kotlin code and tests, using the PICO CLI and the PICO agentic tools plugin:
  * `pico-cli` created the project, started the PICO emulator, installed and launched every build;
  * spatial screenshots from chosen camera angles let the agent *see* the layout and fix it (cards were too small and the panel blocked the view, so it scaled the cards, tilted the panel and narrowed the arc);
  * `pico-cli interact` clicked controls through their accessibility labels, so Learn, Recall and every layout were tested end to end in the emulator, not just compiled;
  * the PICO Spatial SDK knowledge vault installed by `pico-cli` was the agent's API reference.
* **My part**: I chose the idea from my own life in France, picked the words and the learning directions, directed each iteration and reviewed the results. Prompt logs are available on request.

### Challenges I ran into
* **Readable at a distance.** At 1.8 m, a card that looks fine on a flat screen is tiny. The agent measured in the stage's own units (1 dp is about 0.63 mm) and enlarged the cards 1.8x.
* **Facing the user.** Cards on a ring must turn toward you; getting the yaw sign right in a right-handed stage (forward is -Z) took a geometry test for each layout.
* **The panel in the way.** The control panel first stood between you and the palace. It now sits low and tilted, like a desk in front of you.

### Accomplishments that I'm proud of
* A learning app where the space itself is the feature, not a flat app floating in a headset.
* Every control is accessible: screen readers can use it, and so could the automated tests.

### What I learned
* Mixed reality changes the units of design: meters, angles and reading distance, not pixels.
* An AI agent is far more useful when it can run the app and look at it. The screenshots and accessibility clicks turned "it compiles" into "it works".

### What's next for Loci
* Spatial anchors, so the palace stays pinned to your room between sessions.
* Custom decks: type or import your own words.
* A soft spatial chime at each station, so sound becomes a fourth cue.

## Built with
kotlin, jetpack-compose, pico-spatial-sdk, pico-cli, android, passthrough, claude-code

## University Cup
University / club / lab: **(fill in your university)**

## "Try it out" links
* GitHub repository (source, MIT licence): **(repo URL)**
* Installable APK: **(release URL)**

## Video demo link
**(YouTube URL)**

## Testing instructions for judges
1. Download `loci-v1.0.0.apk` from the GitHub release.
2. Start the PICO emulator, then install and launch:
   `pico-cli app install loci-v1.0.0.apk --replace` and `pico-cli app launch app.loci`.
3. The control panel is in front of you, slightly below eye level; the nine stations stand on an arc behind it.
4. Learn: tap a card or use Next / Previous. Recall: press "Recall", then Hint / Reveal / Got it / Again at each station.
5. Under "Palace layout", try Ring and Spiral, then Turn left / Turn right / Nearer / Farther.
