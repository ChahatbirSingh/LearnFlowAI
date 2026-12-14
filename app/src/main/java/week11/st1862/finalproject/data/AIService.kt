package week11.st1862.finalproject.data

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import org.json.JSONArray
import week11.st1862.finalproject.model.QuizQuestion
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
            You are LearnFlowAI, an expert tutor creating a personalized adaptive study plan.
            The student has an overall mastery average of $overallProgress%.
            
            Here is the student's current topic performance (ordered from weakest to strongest):
            $formattedTopics
            
            Based on these scores, generate a structured, clear, and encouraging study plan.
            DO NOT use markdown formatting like **bolding**, # headers, or *italics*. Return plain text only.
            
            Format your response exactly like this template:

            PRIORITY WEAK TOPICS:
            (List the 1 or 2 topics they need to focus on most)
            
            WHY TO FOCUS HERE:
            (Briefly explain why improving these specific areas will help their overall understanding)
            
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

    suspend fun generateQuizQuestions(topicName: String, difficulty: String): List<QuizQuestion> {
        val prompt = """
            You are LearnFlowAI, an expert educational tutor. Generate a 5-question multiple-choice quiz about "$topicName" at a "$difficulty" difficulty level.
            
            Respond ONLY with a valid JSON array of objects. Do not wrap it in markdown or add conversational text.
            Format exactly like this:
            [
              {
                "question": "The question text here?",
                "options": ["Option A", "Option B", "Option C", "Option D"],
                "correctIndex": 0,
                "explanation": "A short 1-sentence explanation of why this option is correct."
              }
            ]
        """.trimIndent()

        val response = generativeModel.generateContent(prompt)
        val text = response.text?.trim() ?: throw Exception("Empty response from AI")

        // Safely extract JSON array in case Gemini adds conversational filler
        val startIndex = text.indexOf('[')
        val endIndex = text.lastIndexOf(']')
        if (startIndex == -1 || endIndex == -1) {
            throw Exception("Invalid response format from AI")
        }

        val jsonString = text.substring(startIndex, endIndex + 1)
        val questions = mutableListOf<QuizQuestion>()

        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val jsonObj = jsonArray.getJSONObject(i)
                val optionsArray = jsonObj.getJSONArray("options")
                val options = mutableListOf<String>()
                for (j in 0 until optionsArray.length()) {
                    options.add(optionsArray.getString(j))
                }

                // Graceful fallback if explanation is missing
                val explanation = if (jsonObj.has("explanation")) {
                    jsonObj.getString("explanation")
                } else {
                    "No further explanation provided."
                }

                questions.add(
                    QuizQuestion(
                        question = jsonObj.getString("question"),
                        options = options,
                        correctIndex = jsonObj.getInt("correctIndex"),
                        explanation = explanation
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw Exception("Failed to parse quiz questions.")
        }

        if (questions.isEmpty()) {
            throw Exception("No questions were generated.")
        }

        return questions
    }
}
