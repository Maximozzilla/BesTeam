package com.maximozzilla.profpm.data

data class Question(
    val id: Int,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class PmpModule(
    val id: String,
    val title: String,
    val description: String,
    val questions: List<Question>
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val isUnlocked: Boolean = false,
    val iconRes: Int? = null
)

/**
 * pointsAwarded covers the quiz itself only: correct answers plus the perfect
 * and first-completion bonuses. Achievement points are NOT stored here — they
 * derive from the unlocked achievement set, so the running total stays correct
 * no matter how many times it is recalculated.
 */
data class QuizResult(
    val moduleId: String,
    val moduleTitle: String,
    val score: Int,
    val totalQuestions: Int,
    val pointsAwarded: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

data class SubmitOutcome(
    val result: QuizResult,
    val basePoints: Int,
    val perfectBonus: Int,
    val firstCompletionBonus: Int,
    val newAchievements: List<Achievement>
) {
    val achievementPoints: Int get() = newAchievements.size * Points.ACHIEVEMENT_BONUS
    val totalAwarded: Int get() = result.pointsAwarded + achievementPoints
}

// ---------------------------------------------------------------------
// Concepts — backing content for the per-option info popup
// ---------------------------------------------------------------------

data class Concept(
    val title: String,
    val body: String
)

// ---------------------------------------------------------------------
// Learning ("Did you know") content
// ---------------------------------------------------------------------

data class LearningCard(
    val headline: String,
    val body: String,
    val examTip: String? = null
)

data class LearningModule(
    val id: String,
    val title: String,
    val subtitle: String,
    /** Quiz module this lesson pairs with, or null for standalone lessons. */
    val linkedQuizModuleId: String? = null,
    val cards: List<LearningCard>
)

data class LessonOutcome(
    val lessonId: String,
    val lessonPoints: Int,
    val alreadyCompleted: Boolean,
    val newAchievements: List<Achievement>
) {
    val achievementPoints: Int get() = newAchievements.size * Points.ACHIEVEMENT_BONUS
    val totalAwarded: Int get() = lessonPoints + achievementPoints
}

object QuizConfig {
    /** Questions drawn per attempt. Modules smaller than this serve their whole pool. */
    const val QUESTIONS_PER_QUIZ = 12
}

object Points {
    const val PER_CORRECT = 10
    const val PERFECT_BONUS = 50
    const val FIRST_COMPLETION_BONUS = 25
    const val ACHIEVEMENT_BONUS = 100
    const val LESSON_COMPLETION = 20
}

data class PointsLevel(val title: String, val floor: Int, val ceiling: Int?)

object Levels {
    val ALL = listOf(
        PointsLevel("Novice", 0, 200),
        PointsLevel("Practitioner", 200, 600),
        PointsLevel("Professional", 600, 1200),
        PointsLevel("Expert", 1200, 2000),
        PointsLevel("PMP Master", 2000, null)
    )

    fun levelFor(points: Int): PointsLevel =
        ALL.lastOrNull { points >= it.floor } ?: ALL.first()

    /** 0f..1f progress through the current level; 1f once the top level is reached. */
    fun progressWithin(points: Int): Float {
        val level = levelFor(points)
        val ceiling = level.ceiling ?: return 1f
        val span = (ceiling - level.floor).toFloat()
        return ((points - level.floor) / span).coerceIn(0f, 1f)
    }

    fun pointsToNext(points: Int): Int? {
        val ceiling = levelFor(points).ceiling ?: return null
        return ceiling - points
    }
}
