package week11.st1862.finalproject.data

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import week11.st1862.finalproject.model.TopicProgress

class AIService {

    private val generativeModel = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-2.5-flash")

    suspend fun generateAdaptiveStudyPlan(topics: List<TopicProgress>): String {
        val formattedTopics = topics.joinToString("\n") { topic ->
            "- ${topic.topicName}: Mastery Score = ${topic.masteryScore}%, Difficulty Level = ${topic.difficultyLevel}, Attempts = ${topic.attemptsCount}"
        }

        val prompt = """
            You are LearnFlowAI, an expert computer science tutor creating a personalized adaptive study plan.
            
            Here is the student's current topic performance:
            $formattedTopics
            
            Based on these scores, generate a structured, clear, and encouraging study plan containing:
            1. Priority Weak Topics (identify the topics that need the most improvement)
            2. Why to Focus Here (brief explanation of why improving these areas will help them)
            3. Step-by-Step Study Advice (actionable study tips for mastering these topics)
            4. Recommended Next Quiz (which topic they should practice next)
            
            Keep the output concise, structured, and formatted clearly with bullet points.
        """.trimIndent()

        return try {
            val response = generativeModel.generateContent(prompt)
            response.text ?: "Unable to generate study plan at this time."
        } catch (e: Exception) {
            e.printStackTrace()
            "Error generating AI study plan: ${e.localizedMessage}"
        }
    }
}
