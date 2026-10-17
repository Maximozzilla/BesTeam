package com.besteam.ui

import androidx.lifecycle.ViewModel
import com.besteam.data.Achievement
import com.besteam.data.LearningModule
import com.besteam.data.PmpModule
import com.besteam.data.PmpRepository
import com.besteam.data.QuizResult
import kotlinx.coroutines.flow.StateFlow

class MainViewModel : ViewModel() {
    val modules: List<PmpModule> = PmpRepository.getModules()
    val lessons: List<LearningModule> = PmpRepository.getLessons()
    val pastResults: StateFlow<List<QuizResult>> = PmpRepository.pastResults
    val completedLessons: StateFlow<Set<String>> = PmpRepository.completedLessons
    val unlockedAchievements: StateFlow<Set<String>> = PmpRepository.unlockedAchievements
    val allAchievements: List<Achievement> = PmpRepository.allAchievements
    val totalPoints: StateFlow<Int> = PmpRepository.totalPoints
    val isLoaded: StateFlow<Boolean> = PmpRepository.isLoaded
    val missedQuestions: StateFlow<Set<Int>> = PmpRepository.missedQuestions

    fun getAchievementCount(): Int = allAchievements.size

    fun getUnlockedCount(unlockedIds: Set<String>): Int =
        allAchievements.count { it.id in unlockedIds }

    fun bestScoreFor(moduleId: String, results: List<QuizResult>): QuizResult? =
        results.filter { it.moduleId == moduleId }.maxByOrNull { it.score }

    fun totalQuestions(): Int = modules.sumOf { it.questions.size }
}
