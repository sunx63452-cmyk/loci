package app.loci.content

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import app.loci.data.Prefs
import app.loci.data.ProgressStore
import app.loci.model.Decks
import app.loci.model.Leitner
import app.loci.model.PalaceLayout
import app.loci.model.Session
import app.loci.model.UiText
import app.loci.speech.Speaker
import app.loci.ui.CardActions
import app.loci.ui.CardState
import app.loci.ui.ControlPanel
import app.loci.ui.PanelActions
import app.loci.ui.StationCard
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.foundation.content.SpatialView

private const val PANEL_ID = "control-panel"
private const val CRUMBS_PER_GAP = 3

private fun cardId(i: Int) = "card-$i"

/**
 * The memory palace. Stage coordinates: meters, origin at the user's feet, forward is -Z.
 * The control panel floats in front of the user; nine stations stand along the chosen path.
 */
@Composable
fun HomeStage() {
    val context = LocalContext.current
    val store = remember { ProgressStore(context.applicationContext) }
    val speaker = remember { Speaker(context.applicationContext) }
    val scene = remember { PalaceScene(Decks.STATIONS, (Decks.STATIONS - 1) * CRUMBS_PER_GAP) }
    DisposableEffect(Unit) {
        onDispose {
            speaker.shutdown()
            scene.destroy()
        }
    }

    var prefs by remember { mutableStateOf(store.loadPrefs()) }
    var boxes by remember { mutableStateOf(store.boxes(prefs.deck)) }
    var session by remember { mutableStateOf(Session(size = Decks.STATIONS)) }

    val deck = prefs.deck
    val text = UiText.forNative(prefs.native)
    val poses = remember(prefs.palace) { PalaceLayout.poses(Decks.STATIONS, prefs.palace) }
    val crumbPoses = remember(poses) { PalaceLayout.breadcrumbs(poses, CRUMBS_PER_GAP) }
    val looks =
        deck.words.mapIndexed { i, word ->
            StationLook(
                gender = PalaceScene.genderShown(prefs.target, word.gender),
                current = i == session.current,
                graded = session.grades[i],
            )
        }

    fun updatePrefs(newPrefs: Prefs) {
        if (newPrefs.deckId != prefs.deckId) {
            boxes = store.boxes(newPrefs.deck)
            session = Session(size = Decks.STATIONS)
        }
        prefs = newPrefs
        store.savePrefs(newPrefs)
    }

    fun listen(i: Int) {
        speaker.speak(deck.words[i].text(prefs.target), prefs.target)
    }

    fun grade(i: Int, gotIt: Boolean) {
        val before = session
        session = session.grade(i, gotIt)
        if (session !== before) {
            val newBox = Leitner.next(boxes[i], gotIt)
            store.saveBox(deck, i, newBox)
            boxes = boxes.toMutableList().also { it[i] = newBox }
        }
    }

    val cardActions =
        CardActions(
            onSelect = { i -> session = session.goTo(i) },
            onListen = { i ->
                session = session.goTo(i)
                listen(i)
            },
            onHint = { i -> session = session.hint(i) },
            onReveal = { i ->
                session = session.reveal(i)
                listen(i)
            },
            onGrade = ::grade,
        )
    val panelActions =
        PanelActions(
            onPrefs = ::updatePrefs,
            onLearn = { session = session.startLearning() },
            onRecall = { session = session.startRecall() },
            onPrevious = { session = session.previous() },
            onNext = {
                session = session.next()
                listen(session.current)
            },
            onListen = { listen(session.current) },
        )

    SpatialView(
        modifier = Modifier.fillMaxSize(),
        initial = { content, attachments ->
            scene.build(content)
            repeat(Decks.STATIONS) { i -> attachments.entity(cardId(i))?.let { scene.attachCard(i, it) } }
            attachments.entity(PANEL_ID)?.let { panel ->
                panel.components[TransformComponent::class.java]?.apply {
                    // Below the stations at chest height, tilted back like a lectern, so it
                    // does not hide the palace.
                    setPosition(Vector3(0f, 0.95f, -0.7f))
                    setEulerAngles(EulerAngles(pitch = -28f, yaw = 0f, roll = 0f))
                }
                content.addEntity(panel)
            }
            scene.place(poses, crumbPoses, looks)
        },
        update = { _, _ -> if (scene.isBuilt) scene.place(poses, crumbPoses, looks) },
        attachments = {
            repeat(Decks.STATIONS) { i ->
                AttachmentPanel(id = cardId(i)) {
                    StationCard(
                        state =
                            CardState(
                                index = i,
                                total = Decks.STATIONS,
                                word = deck.words[i],
                                target = prefs.target,
                                native = prefs.native,
                                mode = session.mode,
                                current = i == session.current,
                                showsHint = session.showsHint(i),
                                showsWord = session.showsWord(i),
                                grade = session.grades[i],
                                box = boxes[i],
                            ),
                        text = text,
                        actions = cardActions,
                    )
                }
            }
            AttachmentPanel(id = PANEL_ID) {
                ControlPanel(prefs = prefs, session = session, boxes = boxes, actions = panelActions)
            }
        },
    )
}
