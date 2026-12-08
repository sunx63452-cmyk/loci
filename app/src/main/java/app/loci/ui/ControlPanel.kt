package app.loci.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.loci.data.Prefs
import app.loci.model.Decks
import app.loci.model.Lang
import app.loci.model.LayoutKind
import app.loci.model.Leitner
import app.loci.model.Mode
import app.loci.model.Session
import app.loci.model.UiText
import com.pico.spatial.ui.design.Text

/** Actions the control panel can trigger. */
class PanelActions(
    val onPrefs: (Prefs) -> Unit,
    val onLearn: () -> Unit,
    val onRecall: () -> Unit,
    val onPrevious: () -> Unit,
    val onNext: () -> Unit,
    val onListen: () -> Unit,
)

val PANEL_WIDTH = 640.dp

@Composable
fun ControlPanel(prefs: Prefs, session: Session, boxes: List<Int>, actions: PanelActions) {
    val text = UiText.forNative(prefs.native)
    val deck = prefs.deck
    Column(
        modifier =
            Modifier.width(PANEL_WIDTH)
                .background(Palette.panelBackground, RoundedCornerShape(32.dp))
                .padding(horizontal = 28.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "Loci",
                color = Palette.textPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(10.dp))
            Text(text = "记忆宫殿 · Memory palace", color = Palette.textSecondary, fontSize = 18.sp)
        }
        Text(text = text.appSubtitle, color = Palette.textSecondary, fontSize = 16.sp)

        Label(text.deck)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Decks.all.forEach { d ->
                Choice("${d.emoji} ${d.title(prefs.native)}", selected = d.id == prefs.deckId) {
                    actions.onPrefs(prefs.copy(deckId = d.id))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Label(text.learning)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Lang.targets.forEach { lang ->
                        Choice(text.langNames.getValue(lang), selected = lang == prefs.target) {
                            actions.onPrefs(prefs.withTarget(lang))
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Label(text.iSpeak)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Lang.nativesFor(prefs.target).forEach { lang ->
                        Choice(text.langNames.getValue(lang), selected = lang == prefs.native) {
                            actions.onPrefs(prefs.withNative(lang))
                        }
                    }
                }
            }
        }

        Label(text.palace)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val kinds = listOf(LayoutKind.ARC to text.arc, LayoutKind.RING to text.ring, LayoutKind.SPIRAL to text.spiral)
            kinds.forEach { (kind, label) ->
                Choice(label, selected = prefs.palace.kind == kind) {
                    actions.onPrefs(prefs.copy(palace = prefs.palace.copy(kind = kind)))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val step = app.loci.model.PalaceSettings.ROTATION_STEP
            Choice("⟲ ${text.rotateLeft}", selected = false) {
                actions.onPrefs(prefs.copy(palace = prefs.palace.rotated(-step)))
            }
            Choice("${text.rotateRight} ⟳", selected = false) {
                actions.onPrefs(prefs.copy(palace = prefs.palace.rotated(step)))
            }
            Choice(text.nearer, selected = false) {
                actions.onPrefs(prefs.copy(palace = prefs.palace.nearer()))
            }
            Choice(text.farther, selected = false) {
                actions.onPrefs(prefs.copy(palace = prefs.palace.farther()))
            }
        }

        Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.chip))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModeButton(text.learn, selected = session.mode == Mode.LEARN, onClick = actions.onLearn)
            ModeButton(text.recall, selected = session.mode == Mode.RECALL, onClick = actions.onRecall)
        }

        val word = deck.words[session.current]
        when {
            session.finished -> {
                Text(
                    text = text.score(session.correct, session.size),
                    color = Palette.good,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallButton(text.recallAgain, Palette.accent, Color(0xFF07131F), actions.onRecall)
                    SmallButton(text.learn, Palette.chip, Palette.chipText, actions.onLearn)
                }
            }
            session.mode == Mode.LEARN -> {
                Text(text = text.learnGuide, color = Palette.textSecondary, fontSize = 15.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = text.stationOf(session.current, session.size),
                        color = Palette.color(session.current),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "${word.emoji}  ${word.text(prefs.target)}",
                        color = Palette.textPrimary,
                        fontSize = 20.sp,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallButton("◀ ${text.previous}", Palette.chip, Palette.chipText, actions.onPrevious)
                    SmallButton("${text.next} ▶", Palette.accent, Color(0xFF07131F), actions.onNext)
                    SmallButton("🔊 ${text.listen}", Palette.chip, Palette.chipText, actions.onListen)
                }
            }
            else -> {
                Text(text = text.recallGuide, color = Palette.textSecondary, fontSize = 15.sp)
                Text(
                    text = "${text.stationOf(session.current, session.size)}  ·  ✓ ${session.correct} / ${session.graded}",
                    color = Palette.color(session.current),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Meter(session.graded.toFloat() / session.size, Palette.accent)
            }
        }

        val masteredCount = boxes.count(Leitner::isMastered)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$masteredCount / ${boxes.size} ${text.mastered}",
                color = Palette.textSecondary,
                fontSize = 15.sp,
            )
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f)) { Meter(Leitner.mastery(boxes), Palette.good) }
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(text = text, color = Palette.textSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
}

@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    SmallButton(
        label = label,
        container = if (selected) Palette.accent else Palette.chip,
        content = if (selected) Color(0xFF07131F) else Palette.chipText,
        onClick = onClick,
    )
}

@Composable
private fun ModeButton(label: String, selected: Boolean, onClick: () -> Unit) {
    SmallButton(
        label = label,
        container = if (selected) Palette.textPrimary else Palette.chip,
        content = if (selected) Color(0xFF10131C) else Palette.chipText,
        onClick = onClick,
    )
}

/** A simple progress bar drawn with two boxes. */
@Composable
private fun Meter(fraction: Float, color: Color) {
    Box(Modifier.fillMaxWidth().height(8.dp).background(Palette.chip, RoundedCornerShape(4.dp))) {
        Box(
            Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(8.dp)
                .background(color, RoundedCornerShape(4.dp))
        )
    }
}
