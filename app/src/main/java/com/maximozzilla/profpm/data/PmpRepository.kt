package com.maximozzilla.profpm.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(name = "profpm_progress")

object PmpRepository {

    // ---------------------------------------------------------------------
    // Persistence
    // ---------------------------------------------------------------------

    private val KEY_UNLOCKED = stringSetPreferencesKey("unlocked_achievements")
    private val KEY_RESULTS = stringPreferencesKey("past_results")
    private val KEY_LESSONS = stringSetPreferencesKey("completed_lessons")
    private val KEY_SEEN = stringSetPreferencesKey("seen_questions")
    private val KEY_MISSED = stringSetPreferencesKey("missed_questions")

    /** Pseudo-module id for the practice quiz built from missed questions. */
    const val WEAK_SPOTS_ID = "weak_spots"

    // Control characters, so they can never collide with module titles.
    private const val FIELD_SEP = "\u001F"
    private const val RECORD_SEP = "\u001E"

    private var dataStore: DataStore<Preferences>? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _unlockedAchievements = MutableStateFlow<Set<String>>(emptySet())
    val unlockedAchievements: StateFlow<Set<String>> = _unlockedAchievements.asStateFlow()

    private val _pastResults = MutableStateFlow<List<QuizResult>>(emptyList())
    val pastResults: StateFlow<List<QuizResult>> = _pastResults.asStateFlow()

    private val _completedLessons = MutableStateFlow<Set<String>>(emptySet())
    val completedLessons: StateFlow<Set<String>> = _completedLessons.asStateFlow()

    /** Question ids already served, so repeat attempts draw fresh material. */
    private val _seenQuestions = MutableStateFlow<Set<Int>>(emptySet())

    /** Ids of questions last answered wrongly; cleared when answered correctly. */
    private val _missedQuestions = MutableStateFlow<Set<Int>>(emptySet())
    val missedQuestions: StateFlow<Set<Int>> = _missedQuestions.asStateFlow()

    private val _totalPoints = MutableStateFlow(0)
    val totalPoints: StateFlow<Int> = _totalPoints.asStateFlow()

    /** False until saved progress has been read back from disk. */
    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    /** Call once, early, with an application context. Repeat calls are ignored. */
    fun init(context: Context) {
        if (dataStore != null) return
        val store = context.applicationContext.progressDataStore
        dataStore = store
        scope.launch {
            val prefs = store.data.first()
            _unlockedAchievements.value = prefs[KEY_UNLOCKED] ?: emptySet()
            _pastResults.value = decodeResults(prefs[KEY_RESULTS])
            _completedLessons.value = prefs[KEY_LESSONS] ?: emptySet()
            _seenQuestions.value = prefs[KEY_SEEN].orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
            _missedQuestions.value = prefs[KEY_MISSED].orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
            recalculatePoints()
            _isLoaded.value = true
        }
    }

    /**
     * The single source of truth for the running total. Every component is derived
     * from stored state, so calling this repeatedly is always safe — an earlier
     * version added achievement points directly and lost them on the next refresh.
     */
    private fun recalculatePoints() {
        _totalPoints.value =
            _pastResults.value.sumOf { it.pointsAwarded } +
                _completedLessons.value.size * Points.LESSON_COMPLETION +
                _unlockedAchievements.value.size * Points.ACHIEVEMENT_BONUS
    }

    private fun persist() {
        val store = dataStore ?: return
        val unlocked = _unlockedAchievements.value
        val lessons = _completedLessons.value
        val seen = _seenQuestions.value.map { it.toString() }.toSet()
        val missed = _missedQuestions.value.map { it.toString() }.toSet()
        val encoded = encodeResults(_pastResults.value)
        scope.launch {
            store.edit { prefs ->
                prefs[KEY_UNLOCKED] = unlocked
                prefs[KEY_RESULTS] = encoded
                prefs[KEY_LESSONS] = lessons
                prefs[KEY_SEEN] = seen
                prefs[KEY_MISSED] = missed
            }
        }
    }

    private fun encodeResults(results: List<QuizResult>): String =
        results.joinToString(RECORD_SEP) { r ->
            listOf(r.moduleId, r.moduleTitle, r.score, r.totalQuestions, r.pointsAwarded, r.timestamp)
                .joinToString(FIELD_SEP)
        }

    private fun decodeResults(raw: String?): List<QuizResult> {
        if (raw.isNullOrEmpty()) return emptyList()
        return raw.split(RECORD_SEP).mapNotNull { record ->
            val p = record.split(FIELD_SEP)
            // 5 fields = records written before points existed; award them retroactively.
            when (p.size) {
                6 -> QuizResult(
                    moduleId = p[0],
                    moduleTitle = p[1],
                    score = p[2].toIntOrNull() ?: return@mapNotNull null,
                    totalQuestions = p[3].toIntOrNull() ?: return@mapNotNull null,
                    pointsAwarded = p[4].toIntOrNull() ?: 0,
                    timestamp = p[5].toLongOrNull() ?: return@mapNotNull null
                )
                5 -> {
                    val score = p[2].toIntOrNull() ?: return@mapNotNull null
                    val total = p[3].toIntOrNull() ?: return@mapNotNull null
                    QuizResult(
                        moduleId = p[0],
                        moduleTitle = p[1],
                        score = score,
                        totalQuestions = total,
                        pointsAwarded = score * Points.PER_CORRECT,
                        timestamp = p[4].toLongOrNull() ?: return@mapNotNull null
                    )
                }
                else -> null
            }
        }
    }

    /** Wipes saved progress. Wire this to a "Reset progress" action if you want one. */
    fun resetProgress() {
        _pastResults.value = emptyList()
        _unlockedAchievements.value = emptySet()
        _completedLessons.value = emptySet()
        _seenQuestions.value = emptySet()
        _missedQuestions.value = emptySet()
        _totalPoints.value = 0
        persist()
    }

    // ---------------------------------------------------------------------
    // Content
    // ---------------------------------------------------------------------

    fun getModules(): List<PmpModule> = QuestionBank.modules()

    fun getLessons(): List<LearningModule> = LearningContent.modules()

    val allAchievements: List<Achievement> =
        QuestionBank.allAchievements + LearningContent.achievements

    fun bestScoreFor(moduleId: String): QuizResult? =
        _pastResults.value.filter { it.moduleId == moduleId }.maxByOrNull { it.score }

    fun isCompleted(moduleId: String): Boolean =
        _pastResults.value.any { it.moduleId == moduleId }

    // ---------------------------------------------------------------------
    // Question selection
    // ---------------------------------------------------------------------

    /**
     * Draws a fresh set of questions for one attempt, preferring ids the user
     * has not been served yet. Once a module's pool is exhausted, only that
     * module's ids are cleared, so you cycle through everything before any
     * question repeats.
     */
    fun drawQuestions(module: PmpModule, count: Int = QuizConfig.QUESTIONS_PER_QUIZ): List<Question> {
        val pool = module.questions
        val target = minOf(count, pool.size)
        if (target == 0) return emptyList()

        val seen = _seenQuestions.value
        val unseen = pool.filter { it.id !in seen }

        val drawn: List<Question> = if (unseen.size >= target) {
            unseen.shuffled().take(target)
        } else {
            // Pool exhausted: reset this module only, then top up from the rest.
            val moduleIds = pool.map { it.id }.toSet()
            _seenQuestions.value = _seenQuestions.value - moduleIds
            val topUp = pool.filter { it.id in seen }.shuffled()
            (unseen.shuffled() + topUp).take(target)
        }

        _seenQuestions.value = _seenQuestions.value + drawn.map { it.id }
        persist()
        return drawn
    }

    // ---------------------------------------------------------------------
    // Weak spots
    // ---------------------------------------------------------------------

    /** Remembers a miss, or forgives it once the question is answered correctly. */
    fun recordAnswer(questionId: Int, correct: Boolean) {
        val current = _missedQuestions.value
        val updated = if (correct) current - questionId else current + questionId
        if (updated == current) return
        _missedQuestions.value = updated
        persist()
    }

    /** Practice set drawn from questions currently marked as missed. */
    fun drawWeakSpots(count: Int = QuizConfig.QUESTIONS_PER_QUIZ): List<Question> {
        val missed = _missedQuestions.value
        if (missed.isEmpty()) return emptyList()
        return QuestionBank.modules()
            .flatMap { it.questions }
            .filter { it.id in missed }
            .shuffled()
            .take(count)
    }

    fun weakSpotsModule(): PmpModule = PmpModule(
        id = WEAK_SPOTS_ID,
        title = "Weak Spots",
        description = "Questions you missed. Answer one correctly and it leaves the list.",
        questions = emptyList()
    )

    // ---------------------------------------------------------------------
    // Quiz scoring
    // ---------------------------------------------------------------------

    fun submitResult(module: PmpModule, score: Int, total: Int): SubmitOutcome {
        val isFirstCompletion = _pastResults.value.none { it.moduleId == module.id }

        val base = score * Points.PER_CORRECT
        val perfectBonus = if (score == total && total > 0) Points.PERFECT_BONUS else 0
        val firstBonus = if (isFirstCompletion) Points.FIRST_COMPLETION_BONUS else 0

        val result = QuizResult(
            moduleId = module.id,
            moduleTitle = module.title,
            score = score,
            totalQuestions = total,
            pointsAwarded = base + perfectBonus + firstBonus
        )
        _pastResults.value = _pastResults.value + result

        val newAchievements = refreshAchievements(result)
        recalculatePoints()
        persist()

        return SubmitOutcome(
            result = result,
            basePoints = base,
            perfectBonus = perfectBonus,
            firstCompletionBonus = firstBonus,
            newAchievements = newAchievements
        )
    }

    // ---------------------------------------------------------------------
    // Lesson completion
    // ---------------------------------------------------------------------

    fun completeLesson(lessonId: String): LessonOutcome {
        if (lessonId in _completedLessons.value) {
            return LessonOutcome(lessonId, 0, alreadyCompleted = true, newAchievements = emptyList())
        }

        _completedLessons.value = _completedLessons.value + lessonId
        val newAchievements = refreshAchievements(null)
        recalculatePoints()
        persist()

        return LessonOutcome(
            lessonId = lessonId,
            lessonPoints = Points.LESSON_COMPLETION,
            alreadyCompleted = false,
            newAchievements = newAchievements
        )
    }

    // ---------------------------------------------------------------------
    // Achievements
    // ---------------------------------------------------------------------

    /** Re-evaluates every achievement and returns only the ones newly unlocked. */
    private fun refreshAchievements(latestResult: QuizResult?): List<Achievement> {
        val before = _unlockedAchievements.value
        val unlocked = before.toMutableSet()

        if (latestResult != null &&
            latestResult.totalQuestions > 0 &&
            latestResult.score == latestResult.totalQuestions
        ) {
            unlocked.add("perfect_score_${latestResult.moduleId}")
        }

        val distinctCompleted = _pastResults.value.map { it.moduleId }.distinct().size
        if (distinctCompleted >= 5) unlocked.add("marathon_runner")
        if (distinctCompleted >= QuestionBank.modules().size) unlocked.add("full_sweep")

        val lessonsDone = _completedLessons.value.size
        if (lessonsDone >= 1) unlocked.add("first_lesson")
        if (lessonsDone >= LearningContent.modules().size) unlocked.add("scholar")

        // Evaluated last so it can fire on the same action that earns it.
        if (unlocked.size >= 3) unlocked.add("pmp_expert")

        _unlockedAchievements.value = unlocked

        val newIds = unlocked - before
        return allAchievements.filter { it.id in newIds }
    }
}
