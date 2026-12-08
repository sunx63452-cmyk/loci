package app.loci.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.loci.model.Gender
import app.loci.model.Lang
import app.loci.model.Leitner
import app.loci.model.Mode
import app.loci.model.UiText
import app.loci.model.Word
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text

/** Everything a station card needs to draw itself. */
data class CardState(
    val index: Int,
    val total: Int,
    val word: Word,
    val target: Lang,
    val native: Lang,
    val mode: Mode,
    val current: Boolean,
    val showsHint: Boolean,
    val showsWord: Boolean,
    val grade: Boolean?,
    val box: Int,
)

/** Actions a card can trigger. */
class CardActions(
    val onSelect: (Int) -> Unit,
    val onListen: (Int) -> Unit,
    val onHint: (Int) -> Unit,
    val onReveal: (Int) -> Unit,
    val onGrade: (Int, Boolean) -> Unit,
)

val CARD_WIDTH = 300.dp

@Composable
fun StationCard(state: CardState, text: UiText, actions: CardActions) {
    val accent = Palette.color(state.index)
    val shape = RoundedCornerShape(28.dp)
    val borderWidth = if (state.current) 4.dp else 1.dp
    val borderColor = if (state.current) accent else accent.copy(alpha = 0.45f)
    Column(
        modifier =
            Modifier.width(CARD_WIDTH)
                .background(if (state.current) Palette.cardBackground else Palette.cardBackgroundDim, shape)
                .border(borderWidth, borderColor, shape)
                .clickable { actions.onSelect(state.index) }
                .semantics { contentDescription = "Station ${state.index + 1} card" }
                .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CardHeader(state, accent)
        when {
            state.showsWord -> WordFace(state, text, actions)
            state.showsHint -> HintFace(state, text, actions)
            else -> HiddenFace(state, text, actions, accent)
        }
    }
}

@Composable
private fun CardHeader(state: CardState, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(34.dp).background(accent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "${state.index + 1}",
                color = Color(0xFF10131C),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(10.dp))
        BoxDots(state.box)
        Spacer(Modifier.weight(1f))
        if (state.grade != null) {
            Text(
                text = if (state.grade) "✓" else "↺",
                color = if (state.grade) Palette.good else Palette.again,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/** Leitner box as five dots, filled up to the current box. */
@Composable
private fun BoxDots(box: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(Leitner.MAX) { i ->
            val filled = i < box
            Box(
                Modifier.size(8.dp)
                    .background(if (filled) Palette.good else Palette.chip, CircleShape)
            )
        }
    }
}

@Composable
private fun WordFace(state: CardState, text: UiText, actions: CardActions) {
    val word = state.word
    Text(text = word.emoji, fontSize = 56.sp)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = word.text(state.target),
            color = Palette.textPrimary,
            fontSize = 30.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        if (state.target == Lang.FR) {
            Spacer(Modifier.width(8.dp))
            GenderTag(word.gender, word.genderMark)
        }
    }
    Text(
        text = word.text(state.native),
        color = Palette.textSecondary,
        fontSize = 20.sp,
        textAlign = TextAlign.Center,
    )
    if (state.mode == Mode.LEARN) {
        Text(
            text = word.hook(state.native),
            color = Palette.textSecondary.copy(alpha = 0.85f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
    Spacer(Modifier.height(4.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SmallButton(text.listen, Palette.chip, Palette.chipText) { actions.onListen(state.index) }
        if (state.mode == Mode.RECALL && state.grade == null) {
            SmallButton(text.gotIt, Palette.good, Color(0xFF0B1A10)) { actions.onGrade(state.index, true) }
            SmallButton(text.again, Palette.again, Color(0xFF240B0B)) { actions.onGrade(state.index, false) }
        }
    }
}

@Composable
private fun HintFace(state: CardState, text: UiText, actions: CardActions) {
    Text(text = state.word.emoji, fontSize = 56.sp)
    Text(text = text.whatWasHere, color = Palette.textSecondary, fontSize = 18.sp)
    Spacer(Modifier.height(4.dp))
    SmallButton(text.reveal, Palette.accent, Color(0xFF07131F)) { actions.onReveal(state.index) }
}

@Composable
private fun HiddenFace(state: CardState, text: UiText, actions: CardActions, accent: Color) {
    Box(
        modifier = Modifier.size(72.dp).border(3.dp, accent.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "?", color = accent, fontSize = 40.sp, fontWeight = FontWeight.Bold)
    }
    Text(text = text.whatWasHere, color = Palette.textSecondary, fontSize = 18.sp)
    Spacer(Modifier.height(4.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SmallButton(text.hint, Palette.chip, Palette.chipText) { actions.onHint(state.index) }
        SmallButton(text.reveal, Palette.accent, Color(0xFF07131F)) { actions.onReveal(state.index) }
    }
}

@Composable
private fun GenderTag(gender: Gender, mark: String) {
    val color = if (gender == Gender.MASCULINE) Palette.masculine else Palette.feminine
    Box(
        modifier =
            Modifier.background(color.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = mark, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SmallButton(label: String, container: Color, content: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        size = ButtonDefaults.Small,
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
    ) {
        Text(text = label)
    }
}
