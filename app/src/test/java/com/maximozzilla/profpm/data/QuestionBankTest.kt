package com.maximozzilla.profpm.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the question bank against mistakes that compile fine but break the
 * app: duplicate ids, a correct answer pointing at the wrong option, modules
 * too small to fill a quiz, and the info popup matching the wrong concept.
 *
 * Pure JVM tests: no Android, no emulator. Run with
 *     ./gradlew testDebugUnitTest
 * or right-click this file in Android Studio and choose Run.
 */
class QuestionBankTest {

    private val modules = QuestionBank.modules()
    private val questions = modules.flatMap { it.questions }

    @Test
    fun moduleIdsAreUnique() {
        val duplicates = modules.groupBy { it.id }.filter { it.value.size > 1 }.keys
        assertTrue("Duplicate module ids: $duplicates", duplicates.isEmpty())
    }

    @Test
    fun questionIdsAreUniqueAcrossTheWholeBank() {
        val duplicates = questions.groupBy { it.id }.filter { it.value.size > 1 }.keys
        assertTrue("Duplicate question ids: $duplicates", duplicates.isEmpty())
    }

    @Test
    fun everyQuestionHasFourDistinctOptions() {
        for (q in questions) {
            assertEquals("Question ${q.id} should have 4 options", 4, q.options.size)
            assertTrue("Question ${q.id} has a blank option", q.options.all { it.isNotBlank() })
            val distinct = q.options.map { it.trim().lowercase() }.toSet().size
            assertEquals("Question ${q.id} has duplicate options", q.options.size, distinct)
        }
    }

    @Test
    fun correctIndexIsWithinTheOptions() {
        for (q in questions) {
            assertTrue(
                "Question ${q.id}: correctIndex ${q.correctIndex} is outside 0..${q.options.lastIndex}",
                q.correctIndex in q.options.indices
            )
        }
    }

    @Test
    fun everyQuestionHasTextAndAnExplanation() {
        for (q in questions) {
            assertTrue("Question ${q.id} has no text", q.text.isNotBlank())
            assertTrue("Question ${q.id} has no explanation", q.explanation.isNotBlank())
        }
    }

    @Test
    fun everyModuleCanFillAFullQuiz() {
        val tooSmall = modules
            .filter { it.questions.size < QuizConfig.QUESTIONS_PER_QUIZ }
            .map { "${it.title} (${it.questions.size})" }
        assertTrue(
            "Modules with fewer than ${QuizConfig.QUESTIONS_PER_QUIZ} questions: $tooSmall",
            tooSmall.isEmpty()
        )
    }

    @Test
    fun everyModuleHasAPerfectScoreAchievement() {
        val achievementIds = QuestionBank.allAchievements.map { it.id }.toSet()
        for (m in modules) {
            assertTrue(
                "Module '${m.id}' has no achievement 'perfect_score_${m.id}'",
                "perfect_score_${m.id}" in achievementIds
            )
        }
    }

    @Test
    fun lessonsLinkOnlyToRealQuizModules() {
        val moduleIds = modules.map { it.id }.toSet()
        for (lesson in LearningContent.modules()) {
            val link = lesson.linkedQuizModuleId ?: continue
            assertTrue("Lesson '${lesson.id}' links to unknown module '$link'", link in moduleIds)
        }
    }

    // ---- Info popup concept lookup ------------------------------------

    @Test
    fun conceptLookupFindsShortProcessLabels() {
        assertNotNull(ConceptLibrary.lookup("Control Scope"))
        assertNotNull(ConceptLibrary.lookup("Fast tracking"))
        assertNotNull(ConceptLibrary.lookup("Responsibility Assignment Matrix (RAM)"))
        assertNotNull(ConceptLibrary.lookup("Power/Interest Grid"))
    }

    @Test
    fun conceptLookupDoesNotMatchSentenceOptions() {
        // These contain words that are concept keys ("escalate", "functional")
        // but are full sentences, so they must not show an unrelated note.
        assertNull(ConceptLibrary.lookup("Escalate to the sponsor for a decision on the delay"))
        assertNull(ConceptLibrary.lookup("Ask their functional manager whether this is typical behaviour"))
    }
}
