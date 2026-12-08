# Demo video script (target 2:30, hard limit 3:00)

Everything on screen is real footage of Loci v1.0.0 running in the official PICO emulator,
recorded with `pico-cli capture record`. No AI-generated footage. Captions carry the story.

| Time | Footage | Caption |
| --- | --- | --- |
| 0:00–0:12 | Slow pan across the palace on the arc, Learn mode | I moved to France to study. Every day: is it *le* or *la*? |
| 0:12–0:25 | Same pan, cards in focus | Loci: a memory palace in your room. Nine words, nine places. |
| 0:25–0:55 | Learn: Next ▶ through stations 1–4, Listen on one card | Learn: each station holds one word, its article, a translation and a memory hook. |
| 0:55–1:05 | Close on a sphere and a cube marker | Sphere = masculine (*le*). Cube = feminine (*la*). The shape remembers the gender. |
| 1:05–1:40 | Recall: cards go blank; Hint, Reveal, Got it / Again on a few stations | Recall: the words are hidden. Look at the place, remember what lived there. |
| 1:40–1:50 | Card box dots and the "mastered" meter | Spaced repetition: every grade moves the word through five Leitner boxes. |
| 1:50–2:10 | Ring, then Spiral, Turn right, Nearer | Arrange the palace: arc, ring or spiral. Line stations up with your real furniture. |
| 2:10–2:40 | Before/after stills (`loci-v1.png`, `loci-v2.png`), the pico-cli commands, the test count | Built with Claude Code + PICO CLI. The agent started the emulator, took spatial screenshots, saw the cards were too small and the panel in the way, and fixed them. It tested every button through accessibility labels. 36 unit tests. |
| 2:40–2:55 | Hero shot | Loci · open source (MIT) · github.com/sunx63452-cmyk/loci |

## Shots to record (pico-cli capture record, 1920x1080)

1. `pan.mp4`: `--text "turn left 35 degrees then turn right 70 degrees"` in Learn mode, arc.
2. `learn.mp4`: record while clicking Next ▶ three times and Listen.
3. `recall.mp4`: record while clicking Recall, Hint, Reveal, Got it, Next ▶, Reveal, Again.
4. `layouts.mp4`: record while clicking Ring, Spiral, Turn right, Nearer, Arc.

## AI disclosure in the video

The 2:10 segment states plainly that the code was written by Claude Code (Anthropic, Claude
Opus 5.5) with the PICO CLI, directed and reviewed by the author, as the Best Use of Agentic
Workflow category requires.
