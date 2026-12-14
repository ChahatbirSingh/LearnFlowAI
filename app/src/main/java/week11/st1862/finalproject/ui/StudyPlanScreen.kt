package week11.st1862.finalproject.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import week11.st1862.finalproject.viewmodel.LearningViewModel

private val HeaderBlue = Color(0xFF1E3A5F)
private val BrandBlue = Color(0xFF2563EB)
private val BackgroundSlate = Color(0xFFF8FAFC)

@Composable
fun StudyPlanScreen(
    learningVm: LearningViewModel
) {
    val latestPlan by learningVm.latestPlan.collectAsState()
    val isGenerating by learningVm.isGeneratingPlan.collectAsState()
    val aiError by learningVm.aiError.collectAsState()
    val topics by learningVm.topics.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundSlate)
            .navigationBarsPadding()
    ) {
        // Top Bar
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { learningVm.navigateToDashboard() }, enabled = !isGenerating) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = if (isGenerating) Color.White.copy(alpha = 0.5f) else Color.White
                        )
                    }

                    Text(
                        text = "Your Personalized AI Study Plan",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                // Refresh Button
                IconButton(
                    onClick = { learningVm.generateStudyPlan() },
                    enabled = !isGenerating && topics.isNotEmpty()
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh Plan",
                        tint = if (!isGenerating && topics.isNotEmpty()) Color.White else Color.White.copy(alpha = 0.5f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                if (isGenerating) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = BrandBlue)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Gemini AI is analyzing your performance...",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                } else if (!aiError.isNullOrEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Error generating plan:",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDC2626)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = aiError ?: "", color = Color(0xFF991B1B))
                        }
                    }
                } else {
                    val planText = latestPlan?.recommendationText
                        ?: "Tap the refresh icon above to let Gemini analyze your quiz performance and generate a custom AI study strategy!"

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = BrandBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.padding(start = 12.dp))
                                Text(
                                    text = "AI Adaptive Analysis",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = parseStudyPlanToAnnotatedString(planText),
                                fontSize = 15.sp,
                                lineHeight = 24.sp,
                                color = Color(0xFF334155)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                val weakestTopic = topics.minByOrNull { it.masteryScore }

                Button(
                    onClick = {
                        if (weakestTopic != null) {
                            learningVm.navigateToQuiz(weakestTopic.id, weakestTopic.topicName, weakestTopic.difficultyLevel)
                        } else {
                            learningVm.navigateToQuiz("arrays", "Arrays", "Easy")
                        }
                    },
                    enabled = !isGenerating,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Practice Weak Topic (${weakestTopic?.topicName ?: "Arrays"})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { learningVm.generateStudyPlan() },
                    enabled = !isGenerating && topics.isNotEmpty(),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Regenerate AI Plan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isGenerating) Color.Gray else BrandBlue
                    )
                }
            }
        }
    }
}

/**
 * A lightweight parser to cleanly format the specific section headers
 * requested in the Gemini prompt so they stand out in the UI.
 */
@Composable
fun parseStudyPlanToAnnotatedString(text: String) = buildAnnotatedString {
    val lines = text.split("\n")
    for (line in lines) {
        val trimmedLine = line.trim()
        if (trimmedLine.endsWith(":") && trimmedLine.uppercase() == trimmedLine) {
            // It's a header like "PRIORITY WEAK TOPICS:"
            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = BrandBlue, fontSize = 16.sp)) {
                append(trimmedLine)
            }
            append("\n")
        } else {
            append(line)
            append("\n")
        }
    }
}
