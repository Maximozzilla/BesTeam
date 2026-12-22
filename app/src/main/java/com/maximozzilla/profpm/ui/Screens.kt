package com.maximozzilla.profpm.ui

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maximozzilla.profpm.data.Achievement
import com.maximozzilla.profpm.data.ConceptLibrary
import com.maximozzilla.profpm.data.LearningModule
import com.maximozzilla.profpm.data.LessonOutcome
import com.maximozzilla.profpm.data.Levels
import com.maximozzilla.profpm.data.PmpModule
import com.maximozzilla.profpm.data.PmpRepository
import com.maximozzilla.profpm.data.Points
import com.maximozzilla.profpm.data.Question
import com.maximozzilla.profpm.data.QuizConfig
import com.maximozzilla.profpm.data.QuizResult
import com.maximozzilla.profpm.data.SubmitOutcome
import com.maximozzilla.profpm.ui.theme.ModuleAccent

// =====================================================================
// Home
// =====================================================================

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToModules: () -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToAchievements: () -> Unit
) {
    val unlockedIds by viewModel.unlockedAchievements.collectAsStateWithLifecycle()
    val pastResults by viewModel.pastResults.collectAsStateWithLifecycle()
    val completedLessons by viewModel.completedLessons.collectAsStateWithLifecycle()
    val points by viewModel.totalPoints.collectAsStateWithLifecycle()

    // Counting up reads as a reward; snapping to a new number does not.
    val shownPoints by animateIntAsState(
        targetValue = points,
        animationSpec = tween(700),
        label = "pointsCounter"
    )

    val level = Levels.levelFor(points)
    val toNext = Levels.pointsToNext(points)
    val modulesDone = pastResults.map { it.moduleId }.distinct().size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("Prof. PM", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(
            "Project management exam prep",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        MascotSpeech(
            mood = MascotMood.IDLE,
            message = MascotLines.forHome(points, completedLessons.size, pastResults.size),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("$shownPoints", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                Text("reward points", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(12.dp))
                Text(level.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { Levels.progressWithin(points) },
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).height(10.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (toNext != null) "$toNext points to the next level" else "Top level reached",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(
            icon = Icons.Default.Quiz,
            title = "Quiz",
            subtitle = "$modulesDone of ${viewModel.modules.size} modules attempted  •  ${viewModel.totalQuestions()} questions",
            buttonLabel = "Start Quiz",
            onClick = onNavigateToModules
        )

        Spacer(modifier = Modifier.height(12.dp))

        SectionCard(
            icon = Icons.Default.Lightbulb,
            title = "Learn",
            subtitle = "${completedLessons.size} of ${viewModel.lessons.size} lessons read  •  Did-you-know cards",
            buttonLabel = "Open Lessons",
            onClick = onNavigateToLearning
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Your Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Quizzes taken: ${pastResults.size}")
                Text("Lessons completed: ${completedLessons.size}")
                Text("Achievements: ${viewModel.getUnlockedCount(unlockedIds)} / ${viewModel.getAchievementCount()}")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(onClick = onNavigateToAchievements, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Star, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Achievements")
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Prof. PM is an independent study aid. It is not affiliated with, endorsed by, or sponsored by the Project Management Institute (PMI). PMP and PMBOK are registered marks of PMI. All questions are original practice material.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    onClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(buttonLabel) }
        }
    }
}

// =====================================================================
// Quiz
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModulesScreen(
    viewModel: MainViewModel,
    onModuleSelected: (String) -> Unit,
    onBack: () -> Unit
) {
    val pastResults by viewModel.pastResults.collectAsStateWithLifecycle()
    val missed by viewModel.missedQuestions.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PMP Modules") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (missed.isNotEmpty()) {
                item {
                    WeakSpotsCard(
                        count = missed.size,
                        onClick = { onModuleSelected(PmpRepository.WEAK_SPOTS_ID) }
                    )
                }
            }
            items(viewModel.modules) { module ->
                ModuleCard(
                    module = module,
                    best = viewModel.bestScoreFor(module.id, pastResults),
                    onClick = { onModuleSelected(module.id) }
                )
            }
        }
    }
}

@Composable
private fun WeakSpotsCard(count: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Replay, contentDescription = null)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Weak spots", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "$count missed question${if (count == 1) "" else "s"}  •  practice only, no points",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun ModuleCard(module: PmpModule, best: QuizResult?, onClick: () -> Unit) {
    val accent = ModuleAccent.forId(module.id)
    val dark = isSystemInDarkTheme()
    val perQuiz = minOf(QuizConfig.QUESTIONS_PER_QUIZ, module.questions.size)

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = ModuleAccent.containerFor(module.id, dark)
        )
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // Accent spine: cheapest way to give each module its own identity.
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(accent)
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        module.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (best != null) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = accent)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(module.description, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (best != null) "${perQuiz} of ${module.questions.size} questions per quiz  •  best ${best.score}/${best.totalQuestions}"
                    else "${perQuiz} of ${module.questions.size} questions per quiz  •  not attempted",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    moduleId: String,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit = {}
) {
    val viewModel: QuizViewModel = viewModel(factory = QuizViewModelFactory(moduleId))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val accent = ModuleAccent.forId(moduleId)

    var infoIndex by remember { mutableStateOf<Int?>(null) }

    if (state.isFinished) {
        val lesson = remember(moduleId) {
            PmpRepository.getLessons().firstOrNull { it.linkedQuizModuleId == moduleId }
        }
        ResultScreen(
            score = state.score,
            total = state.questions.size,
            outcome = state.outcome,
            onRetry = { viewModel.retry() },
            onBack = onBack,
            lessonTitle = lesson?.title,
            onOpenLesson = { lesson?.let { onOpenLesson(it.id) } }
        )
        return
    }

    if (state.questions.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Mascot(mood = MascotMood.CELEBRATE, modifier = Modifier.size(120.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text("No weak spots left", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Every question you missed has since been answered correctly.")
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onBack) { Text("Back to Modules") }
        }
        return
    }

    val question = state.questions[state.currentQuestionIndex]

    infoIndex?.let { index ->
        OptionInfoDialog(
            question = question,
            optionIndex = index,
            answered = state.selectedOptionIndex != null,
            onDismiss = { infoIndex = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${state.currentQuestionIndex + 1} / ${state.questions.size}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Exit")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = accent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            LinearProgressIndicator(
                progress = { (state.currentQuestionIndex + 1f) / state.questions.size },
                color = accent,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).height(8.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(question.text, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(20.dp))

            question.options.forEachIndexed { index, option ->
                OptionRow(
                    option = option,
                    index = index,
                    question = question,
                    selectedIndex = state.selectedOptionIndex,
                    onSelect = { viewModel.selectOption(index) },
                    onInfo = { infoIndex = index }
                )
            }

            if (state.showExplanation) {
                Spacer(modifier = Modifier.height(20.dp))
                MascotSpeech(
                    mood = MascotLines.moodForAnswer(
                        correct = state.selectedOptionIndex == question.correctIndex,
                        streak = state.streak
                    ),
                    message = MascotLines.forAnswer(
                        correct = state.selectedOptionIndex == question.correctIndex,
                        streak = state.streak
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    mascotSize = 68
                )
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = question.explanation,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { viewModel.nextQuestion() },
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (state.currentQuestionIndex == state.questions.size - 1) "Finish" else "Next")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun OptionRow(
    option: String,
    index: Int,
    question: Question,
    selectedIndex: Int?,
    onSelect: () -> Unit,
    onInfo: () -> Unit
) {
    val isSelected = selectedIndex == index
    val isCorrect = index == question.correctIndex
    val isDark = isSystemInDarkTheme()
    val answered = selectedIndex != null

    val backgroundColor = when {
        !answered -> MaterialTheme.colorScheme.surfaceVariant
        isSelected && isCorrect -> if (isDark) Color(0xFF2E7D32) else Color(0xFFC8E6C9)
        isSelected && !isCorrect -> if (isDark) MaterialTheme.colorScheme.error else Color(0xFFFFCDD2)
        isCorrect -> if (isDark) Color(0xFF1B5E20) else Color(0xFFE8F5E9)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = when {
        !answered -> MaterialTheme.colorScheme.onSurfaceVariant
        isSelected && isCorrect -> if (isDark) Color.White else Color(0xFF1B5E20)
        isSelected && !isCorrect -> if (isDark) Color.White else MaterialTheme.colorScheme.onErrorContainer
        isCorrect -> if (isDark) Color.White else Color(0xFF1B5E20)
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = backgroundColor, contentColor = contentColor),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = option,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = !answered) { onSelect() }
                    .padding(16.dp)
            )
            IconButton(onClick = onInfo) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "More information about this option",
                    tint = contentColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun OptionInfoDialog(
    question: Question,
    optionIndex: Int,
    answered: Boolean,
    onDismiss: () -> Unit
) {
    val option = question.options[optionIndex]
    val concept = ConceptLibrary.lookup(option)
    val isCorrect = optionIndex == question.correctIndex

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        title = { Text(concept?.title ?: "About this option") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (concept == null || concept.title != option) {
                    Text(
                        text = "Option: $option",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Text(
                    text = concept?.body
                        ?: if (answered) {
                            "No separate note for this option. Here is the reasoning for the question:\n\n${question.explanation}"
                        } else {
                            "Pick an answer first, and the reasoning will be available here."
                        },
                    style = MaterialTheme.typography.bodyMedium
                )

                // Correctness is revealed only once the user has committed to an answer,
                // so the popup can be used for learning without giving the answer away.
                if (answered) {
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = if (isCorrect) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCorrect) "This is the correct answer." else "Not the answer to this question.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun ResultScreen(
    score: Int,
    total: Int,
    outcome: SubmitOutcome?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    lessonTitle: String? = null,
    onOpenLesson: () -> Unit = {}
) {
    val percentage = if (total > 0) (score.toFloat() / total) * 100 else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Mascot(
            mood = MascotLines.moodForResult(percentage),
            modifier = Modifier.size(120.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Quiz Completed", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text("$score / $total", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = MascotLines.forResult(percentage),
            style = MaterialTheme.typography.bodyLarge
        )

        if (outcome != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "+${outcome.totalAwarded} points",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    PointsRow("Correct answers", outcome.basePoints)
                    if (outcome.firstCompletionBonus > 0) PointsRow("First completion bonus", outcome.firstCompletionBonus)
                    if (outcome.perfectBonus > 0) PointsRow("Perfect score bonus", outcome.perfectBonus)
                    if (outcome.achievementPoints > 0) PointsRow("Achievements unlocked", outcome.achievementPoints)
                }
            }
            NewAchievements(outcome.newAchievements)
        }

        Spacer(modifier = Modifier.height(28.dp))
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Retry Quiz") }
        Spacer(modifier = Modifier.height(8.dp))
        if (lessonTitle != null) {
            OutlinedButton(onClick = onOpenLesson, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Lightbulb, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Read the lesson: $lessonTitle")
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back to Modules") }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun NewAchievements(achievements: List<Achievement>) {
    if (achievements.isEmpty()) return
    Spacer(modifier = Modifier.height(12.dp))
    achievements.forEach { achievement ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Unlocked: ${achievement.title}", fontWeight = FontWeight.Bold)
                Text(achievement.description, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun PointsRow(label: String, value: Int) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text("+$value", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

// =====================================================================
// Learning
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningScreen(
    viewModel: MainViewModel,
    onLessonSelected: (String) -> Unit,
    onBack: () -> Unit
) {
    val completed by viewModel.completedLessons.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Learn") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Short did-you-know cards. Finish a lesson to earn ${Points.LESSON_COMPLETION} points.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(viewModel.lessons) { lesson ->
                LessonCard(
                    lesson = lesson,
                    isCompleted = lesson.id in completed,
                    onClick = { onLessonSelected(lesson.id) }
                )
            }
        }
    }
}

@Composable
private fun LessonCard(lesson: LearningModule, isCompleted: Boolean, onClick: () -> Unit) {
    val accent = ModuleAccent.forId(lesson.id)
    val dark = isSystemInDarkTheme()

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = ModuleAccent.containerFor(lesson.id, dark)
        )
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(accent)
            )
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = accent
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(lesson.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(lesson.subtitle, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${lesson.cards.size} cards",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
    lessonId: String,
    onBack: () -> Unit
) {
    val lesson = remember(lessonId) { PmpRepository.getLessons().firstOrNull { it.id == lessonId } }
    if (lesson == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    val accent = ModuleAccent.forId(lesson.id)
    var cardIndex by remember(lessonId) { mutableIntStateOf(0) }
    var outcome by remember(lessonId) { mutableStateOf<LessonOutcome?>(null) }
    val card = lesson.cards[cardIndex]
    val isLast = cardIndex == lesson.cards.lastIndex

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${cardIndex + 1} / ${lesson.cards.size}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close lesson")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = accent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            LinearProgressIndicator(
                progress = { (cardIndex + 1f) / lesson.cards.size },
                color = accent,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).height(8.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(lesson.title, style = MaterialTheme.typography.labelLarge, color = accent)
            Spacer(modifier = Modifier.height(12.dp))

            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Text("Did you know?", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(card.headline, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Text(card.body, style = MaterialTheme.typography.bodyLarge)

                card.examTip?.let { tip ->
                    Spacer(modifier = Modifier.height(20.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Row(modifier = Modifier.padding(16.dp)) {
                            Icon(Icons.Default.TipsAndUpdates, contentDescription = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Exam tip", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(tip, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                outcome?.let { result ->
                    Spacer(modifier = Modifier.height(20.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Mascot(mood = MascotMood.CELEBRATE, modifier = Modifier.size(64.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (result.alreadyCompleted) "Lesson already completed"
                                    else "Lesson complete  •  +${result.totalAwarded} points",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            NewAchievements(result.newAchievements)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (cardIndex > 0) {
                    OutlinedButton(onClick = { cardIndex-- }, modifier = Modifier.weight(1f)) {
                        Text("Back")
                    }
                }
                Button(
                    onClick = {
                        if (isLast) {
                            if (outcome == null) {
                                outcome = PmpRepository.completeLesson(lesson.id)
                            } else {
                                onBack()
                            }
                        } else {
                            cardIndex++
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        when {
                            !isLast -> "Next"
                            outcome == null -> "Finish lesson"
                            else -> "Done"
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// =====================================================================
// Achievements
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val unlockedIds by viewModel.unlockedAchievements.collectAsStateWithLifecycle()
    val points by viewModel.totalPoints.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Achievements") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "${Levels.levelFor(points).title}  •  $points points",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(viewModel.allAchievements) { achievement ->
                AchievementItem(achievement, achievement.id in unlockedIds)
            }
        }
    }
}

@Composable
fun AchievementItem(achievement: Achievement, isUnlocked: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) MaterialTheme.colorScheme.tertiaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isUnlocked) MaterialTheme.colorScheme.onTertiaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (isUnlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                contentDescription = null,
                tint = if (isUnlocked) MaterialTheme.colorScheme.tertiary else Color.Gray
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(achievement.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(achievement.description, style = MaterialTheme.typography.bodySmall)
            }
            if (isUnlocked) {
                Text("+${Points.ACHIEVEMENT_BONUS}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}
