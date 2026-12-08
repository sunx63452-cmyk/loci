package app.loci.ui

import androidx.compose.ui.graphics.Color
import com.pico.spatial.core.math.Color4

/** One distinct color per station, shared by the 3D marker and its card. */
object Palette {
    private val argb =
        longArrayOf(
            0xFFFF6B6B, // coral
            0xFFFFA94D, // orange
            0xFFFFD43B, // yellow
            0xFF69DB7C, // green
            0xFF38D9A9, // teal
            0xFF4DABF7, // blue
            0xFF748FFC, // indigo
            0xFFDA77F2, // violet
            0xFFF783AC, // pink
        )

    val cardBackground = Color(0xE61B2130)
    val cardBackgroundDim = Color(0xCC141925)
    val panelBackground = Color(0xF0151A26)
    val textPrimary = Color(0xFFF5F7FF)
    val textSecondary = Color(0xFFB4BCD0)
    val chip = Color(0x33FFFFFF)
    val chipText = Color(0xFFE6E9F2)
    val accent = Color(0xFF4DABF7)
    val good = Color(0xFF51CF66)
    val again = Color(0xFFFF8787)
    val masculine = Color(0xFF74C0FC)
    val feminine = Color(0xFFFFA8A8)

    fun color(i: Int): Color = Color(argb[Math.floorMod(i, argb.size)])

    fun color4(i: Int): Color4 {
        val c = color(i)
        return Color4(c.red, c.green, c.blue, 1f)
    }
}
