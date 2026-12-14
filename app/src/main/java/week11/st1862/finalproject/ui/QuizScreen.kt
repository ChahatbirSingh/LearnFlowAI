package week11.st1862.finalproject.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import week11.st1862.finalproject.viewmodel.LearningViewModel

private val HeaderBlue = Color(0xFF1E3A5F)
private val BrandBlue = Color(0xFF2563EB)
private val BackgroundSlate = Color(0xFFF8FAFC)
private val SuccessGreen = Color(0xFF16A34A)
private val ErrorRed = Color(0xFFDC2626)

@Composable
fun QuizScreen(
    topicId: String,
    topicName: String,
    learningVm: LearningViewModel
) {
    val questions by learningVm.quizQuestions.collectAsState()
    val isGenerating by learningVm.isGeneratingQuiz.collectAsState()
    val quizError by learningVm.quizError.collectAsState()

    var currentIndex by rememberSaveable(topicId) { mutableIntStateOf(0) }
    var selectedOptionIndex by rememberSaveable(topicId) { mutableIntStateOf(-1) }
    var correctAnswersCount by rememberSaveable(topicId) { mutableIntStateOf(0) }
    var quizFinished by rememberSaveable(topicId) { mutableStateOf(false) }

    val isSubmitting by learningVm.isSubmittingQuiz.collectAsState()
    val repoError by learningVm.repoError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundSlate)
            .navigationBarsPadding()
    ) {
        // Top Header
        Surface(
            color = HeaderBlue,
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { learningVm.navigateToDashboard() }, enabled = !isSubmitting) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (isSubmitting) Color.White.copy(alpha = 0.5f) else Color.White
                    )
                }

                Text(
                    text = "Topic: $topicName",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                DifficultyChip(level = "Quiz")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isGenerating) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = BrandBlue, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Gemini AI is generating your personalized quiz...",
                    color = Color(0xFF64748B),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            }
            return@Column
        }

        if (!quizError.isNullOrEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Generation Error", fontWeight = FontWeight.Bold, color = ErrorRed, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = quizError ?: "", color = Color(0xFF991B1B), textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { learningVm.navigateToDashboard() },
                            colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                        ) {
                            Text("Go Back")
                        }
                    }
                }
            }
            return@Column
        }

        if (!repoError.isNullOrEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Error saving results:",
                        fontWeight = FontWeight.Bold,
                        color = ErrorRed
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = repoError ?: "", color = Color(0xFF991B1B), fontSize = 14.sp)
                }
            }
        }

        if (quizFinished) {
            val scorePercent = if (questions.isNotEmpty()) (correctAnswersCount * 100) / questions.size else 0

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = SuccessGreen,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Quiz Completed!",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "$scorePercent%",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandBlue
                        )

                        Text(
                            text = "You scored $correctAnswersCount out of ${questions.size}",
                            fontSize = 16.sp,
                            color = Color(0xFF64748B)
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = { learningVm.navigateToDashboard() },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Back to Dashboard", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = { learningVm.navigateToStudyPlan() },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Generate AI Study Plan", fontWeight = FontWeight.Bold, color = BrandBlue)
                        }
                    }
                }
            }
        } else if (questions.isNotEmpty()) {
            val currentQuestion = questions.getOrNull(currentIndex) ?: questions.first()
            val hasAnswered = selectedOptionIndex != -1

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    // Question Box
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Question ${currentIndex + 1} of ${questions.size}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF92400E)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = currentQuestion.question,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF78350F)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Options
                    currentQuestion.options.forEachIndexed { index, optionText ->
                        val isSelected = selectedOptionIndex == index
                        val isCorrectOption = index == currentQuestion.correctIndex

                        // Style logic based on if the user has locked in an answer
                        val optionBg = if (hasAnswered) {
                            when {
                                isCorrectOption -> Color(0xFFDCFCE7) // Highlight correct in Green
                                isSelected && !isCorrectOption -> Color(0xFFFEE2E2) // Highlight selected wrong in Red
                                else -> Color.White
                            }
                        } else {
                            if (isSelected) Color(0xFFDBEAFE) else Color.White
                        }

                        val borderStroke = if (hasAnswered) {
                            when {
                                isCorrectOption -> SuccessGreen
                                isSelected && !isCorrectOption -> ErrorRed
                                else -> Color(0xFFE2E8F0)
                            }
                        } else {
                            if (isSelected) BrandBlue else Color(0xFFE2E8F0)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(optionBg)
                                .border(2.dp, borderStroke, RoundedCornerShape(24.dp))
                                .clickable(enabled = !hasAnswered && !isSubmitting) {
                                    selectedOptionIndex = index
                                    if (index == currentQuestion.correctIndex) {
                                        correctAnswersCount++
                                    }
                                }
                                .padding(vertical = 16.dp, horizontal = 20.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = optionText,
                                fontSize = 16.sp,
                                fontWeight = if (isSelected || (hasAnswered && isCorrectOption)) FontWeight.Bold else FontWeight.Medium,
                                color = if (hasAnswered) {
                                    when {
                                        isCorrectOption -> SuccessGreen
                                        isSelected && !isCorrectOption -> ErrorRed
                                        else -> Color(0xFF1E293B)
                                    }
                                } else {
                                    if (isSelected) BrandBlue else Color(0xFF1E293B)
                                }
                            )
                        }
                    }

                    // Show explanation immediately after answering
                    if (hasAnswered) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Info",
                                    tint = BrandBlue,
                                    modifier = Modifier.padding(top = 2.dp).size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (selectedOptionIndex == currentQuestion.correctIndex) "Correct!" else "Incorrect",
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedOptionIndex == currentQuestion.correctIndex) SuccessGreen else ErrorRed,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = currentQuestion.explanation,
                                        fontSize = 14.sp,
                                        color = Color(0xFF334155),
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Bottom Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Progress dots
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        questions.indices.forEach { idx ->
                            val dotColor = when {
                                idx == currentIndex -> BrandBlue
                                idx < currentIndex -> Color(0xFF93C5FD)
                                else -> Color(0xFFCBD5E1)
                            }
                            Box(
                                modifier = Modifier
                                    .size(if (idx == currentIndex) 12.dp else 8.dp)
                                    .background(dotColor, CircleShape)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (currentIndex + 1 < questions.size) {
                                currentIndex++
                                selectedOptionIndex = -1 // Reset for next question
                            } else {
                                val scorePercent = if (questions.isNotEmpty()) (correctAnswersCount * 100) / questions.size else 0
                                learningVm.submitQuizResult(topicId, scorePercent) {
                                    quizFinished = true
                                }
                            }
                        },
                        enabled = hasAnswered && !isSubmitting,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier
                            .width(140.dp)
                            .height(48.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (currentIndex + 1 == questions.size) "Finish" else "Next",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
