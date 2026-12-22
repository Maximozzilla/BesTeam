package com.maximozzilla.profpm.ui.theme

import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------
// Core palette
// Indigo carries the app; amber is reserved for rewards and nothing else.
// ---------------------------------------------------------------------

val IndigoDeep = Color(0xFF1A2A6C)
val IndigoMid = Color(0xFF3949AB)
val IndigoLight = Color(0xFFDDE1F5)
val IndigoSurfaceDark = Color(0xFF121629)

val AmberReward = Color(0xFFF2A413)
val AmberDeep = Color(0xFF9A6200)
val AmberContainer = Color(0xFFFFE3B0)

val TealAccent = Color(0xFF0E7C7B)
val TealContainer = Color(0xFFC9EAE9)

val CorrectGreen = Color(0xFF2E7D32)
val CorrectGreenDark = Color(0xFF1B5E20)
val CorrectContainer = Color(0xFFC8E6C9)
val WrongRed = Color(0xFFC62828)
val WrongContainer = Color(0xFFFFCDD2)

val NeutralInk = Color(0xFF1B1C22)
val NeutralMist = Color(0xFFF5F5FA)

/**
 * One accent per module so the list stops being a wall of identical cards.
 * The accent follows the user into the quiz top bar and the result screen.
 */
object ModuleAccent {

    private val accents = mapOf(
        // Quiz modules
        "initiating" to Color(0xFF3949AB),
        "planning_core" to Color(0xFF00796B),
        "planning_subsidiary" to Color(0xFF6A3FA0),
        "executing" to Color(0xFFC2410C),
        "monitoring" to Color(0xFF1565C0),
        "closing" to Color(0xFF2E7D32),
        "agile" to Color(0xFFB8336A),
        "business_env" to Color(0xFF5D4037),
        "exam_sim" to Color(0xFF7B1FA2),
        // Lessons — deliberately echo their paired quiz module
        "lesson_initiating" to Color(0xFF3949AB),
        "lesson_planning_core" to Color(0xFF00796B),
        "lesson_planning_subsidiary" to Color(0xFF6A3FA0),
        "lesson_executing" to Color(0xFFC2410C),
        "lesson_monitoring" to Color(0xFF1565C0),
        "lesson_closing" to Color(0xFF2E7D32),
        "lesson_agile" to Color(0xFFB8336A),
        "lesson_business_env" to Color(0xFF5D4037),
        "lesson_documents" to Color(0xFF455A64)
    )

    fun forId(id: String): Color = accents[id] ?: IndigoMid

    /** A soft container tint of the accent, for card backgrounds. */
    fun containerFor(id: String, dark: Boolean): Color {
        val base = forId(id)
        return if (dark) base.copy(alpha = 0.22f) else base.copy(alpha = 0.10f)
    }
}
