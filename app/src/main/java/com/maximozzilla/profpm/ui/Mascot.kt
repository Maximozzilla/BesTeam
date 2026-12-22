package com.maximozzilla.profpm.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.maximozzilla.profpm.R
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The professor. Backed by the sprite sheet at res/drawable/professor.webp.
 *
 * Public API matches the previous Canvas mascot — same Mascot() and
 * MascotSpeech() — so no other file needs editing.
 */
enum class MascotMood {
    IDLE,       // neutral, explaining
    THINKING,
    HAPPY,      // correct answer
    SAD,        // wrong answer
    CELEBRATE,  // module finished, achievement unlocked
    SURPRISED,  // unexpected result
    STERN       // repeated mistake, or a warning worth heeding
}

// =====================================================================
// SPRITE SHEET LAYOUT
// professor.webp is a single row of 7 frames:
//   0 neutral   1 laughing   2 surprised   3 thinking
//   4 winking   5 concerned  6 stern
// =====================================================================
private object ProfessorSheet {

    const val COLUMNS = 7
    const val ROWS = 1

    fun frameFor(mood: MascotMood): Int = when (mood) {
        MascotMood.IDLE -> 0
        MascotMood.CELEBRATE -> 1
        MascotMood.SURPRISED -> 2
        MascotMood.THINKING -> 3
        MascotMood.HAPPY -> 4
        MascotMood.SAD -> 5
        MascotMood.STERN -> 6
    }

    val FRAME_COUNT get() = COLUMNS * ROWS
}

@Composable
fun Mascot(
    mood: MascotMood,
    modifier: Modifier = Modifier
) {
    val sheet: ImageBitmap = ImageBitmap.imageResource(R.drawable.professor)

    val transition = rememberInfiniteTransition(label = "professor")
    val bobSpeed = if (mood == MascotMood.CELEBRATE) 420 else 1800
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(bobSpeed, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    val bobRange = when (mood) {
        MascotMood.CELEBRATE -> 10f
        MascotMood.SAD, MascotMood.STERN -> 1.5f
        else -> 4f
    }

    // Crossfading the frame keeps expression changes from snapping.
    Crossfade(targetState = mood, animationSpec = tween(180), label = "expression") { shown ->
        Canvas(
            modifier = modifier
                .size(96.dp)
                .graphicsLayer { translationY = -bob * bobRange }
        ) {
            val frame = ProfessorSheet.frameFor(shown)
                .coerceIn(0, ProfessorSheet.FRAME_COUNT - 1)

            val frameW = sheet.width / ProfessorSheet.COLUMNS
            val frameH = sheet.height / ProfessorSheet.ROWS
            val col = frame % ProfessorSheet.COLUMNS
            val row = frame / ProfessorSheet.COLUMNS

            // Fit the frame inside the composable without distorting it.
            val scale = min(size.width / frameW, size.height / frameH)
            val drawW = (frameW * scale).roundToInt()
            val drawH = (frameH * scale).roundToInt()
            val dx = ((size.width - drawW) / 2f).roundToInt()
            val dy = ((size.height - drawH) / 2f).roundToInt()

            drawImage(
                image = sheet,
                srcOffset = IntOffset(col * frameW, row * frameH),
                srcSize = IntSize(frameW, frameH),
                dstOffset = IntOffset(dx, dy),
                dstSize = IntSize(drawW, drawH),
                filterQuality = FilterQuality.High
            )
        }
    }
}

/**
 * Professor plus a speech bubble. Message changes crossfade so he reads as
 * reacting rather than being swapped out.
 */
@Composable
fun MascotSpeech(
    mood: MascotMood,
    message: String,
    modifier: Modifier = Modifier,
    mascotSize: Int = 84
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Mascot(mood = mood, modifier = Modifier.size(mascotSize.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp)
        ) {
            AnimatedContent(
                targetState = message,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                label = "professorMessage"
            ) { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

/** Contextual lines, so the professor has something worth reading. */
object MascotLines {

    fun forHome(points: Int, lessonsDone: Int, quizzesTaken: Int): String = when {
        quizzesTaken == 0 && lessonsDone == 0 -> "New here? Start with a lesson — it's quicker than it looks."
        quizzesTaken == 0 -> "Lessons read. Now let's see what stuck."
        points >= 2000 -> "PMP Master. Honestly, I'm just here for moral support now."
        points >= 1200 -> "You're in expert territory. Keep the streak going."
        lessonsDone == 0 -> "Try a lesson — the Documents one clears up a lot."
        else -> "Back for more? Good. Pick a module."
    }

    fun forAnswer(correct: Boolean, streak: Int): String = when {
        correct && streak >= 5 -> "Five in a row. Showing off now."
        correct && streak >= 3 -> "Three straight. Nice run."
        correct -> "Correct."
        else -> "Not this time — read the explanation, it's the useful bit."
    }

    /** Frame choice for an answer: a long streak earns the big laugh. */
    fun moodForAnswer(correct: Boolean, streak: Int): MascotMood = when {
        correct && streak >= 5 -> MascotMood.CELEBRATE
        correct -> MascotMood.HAPPY
        else -> MascotMood.SAD
    }

    fun forResult(percentage: Float): String = when {
        percentage >= 90f -> "That's exam-ready. Genuinely."
        percentage >= 80f -> "Strong pass. Tidy up the ones you missed."
        percentage >= 60f -> "Solid, but this topic needs another run."
        else -> "Rough one. Read the lesson, then come back — it works."
    }

    fun moodForResult(percentage: Float): MascotMood = when {
        percentage >= 90f -> MascotMood.CELEBRATE
        percentage >= 60f -> MascotMood.HAPPY
        percentage >= 40f -> MascotMood.SAD
        else -> MascotMood.STERN
    }
}
