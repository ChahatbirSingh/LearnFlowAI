package week11.st1862.finalproject.data

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import week11.st1862.finalproject.model.TopicProgress

class AIService {

    private val generativeModel = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-3.5-flash-lite")

    suspend fun generateAdaptiveStudyPlan(topics: List<TopicProgress>): String {
        val sortedTopics = topics.sortedBy { it.masteryScore }
        val formattedTopics = sortedTopics.joinToString("\n") { topic ->
            "- ${topic.topicName}: Mastery Score = ${topic.masteryScore}%, Difficulty Level = ${topic.difficultyLevel}, Attempts = ${topic.attemptsCount}"
        }

        val overallProgress = if (topics.isNotEmpty()) topics.sumOf { it.masteryScore } / topics.size else 0

        val prompt = """
            You are LearnFlowAI, an expert computer science tutor creating a personalized adaptive study plan.
            The student has an overall mastery average of $overallProgress%.
            
            Here is the student's current topic performance (ordered from weakest to strongest):
            $formattedTopics
            
            Based on these scores, generate a structured, clear, and encouraging study plan.
            DO NOT use markdown formatting like **bolding**, # headers, or *italics*. Return plain text only.
            
            Format your response exactly like this template:

            PRIORITY WEAK TOPICS:
            (List the 1 or 2 topics they need to focus on most)
            
            WHY TO FOCUS HERE:
            (Briefly explain why improving these specific areas will help their overall CS understanding)
            
            STEP-BY-STEP STUDY ADVICE:
            • (Actionable study tip 1)
            • (Actionable study tip 2)
            • (Actionable study tip 3)
            
            RECOMMENDED NEXT ACTION:
            (Encourage them to take their next quiz on their weakest topic)
        """.trimIndent()

        return try {
            val response = generativeModel.generateContent(prompt)
            response.text?.trim() ?: "Unable to generate study plan at this time."
        } catch (e: Exception) {
            e.printStackTrace()
            "Error generating AI study plan: ${e.localizedMessage}"
        }
    }
}
