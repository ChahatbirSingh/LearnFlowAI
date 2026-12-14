package week11.st1862.finalproject.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import week11.st1862.finalproject.model.StudyPlan
import week11.st1862.finalproject.model.TopicProgress
import java.util.UUID

class LearningRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val userId: String?
        get() = auth.currentUser?.uid

    private fun userTopicCollection() =
        userId?.let { uid -> firestore.collection("users").document(uid).collection("topicProgress") }

    private fun userStudyPlanCollection() =
        userId?.let { uid -> firestore.collection("users").document(uid).collection("studyPlans") }

    suspend fun seedDefaultTopicsIfEmpty(): Result<Unit> {
        val collection = userTopicCollection() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val snapshot = collection.get().await()
            if (snapshot.isEmpty) {
                val newTopics = listOf(
                    "World History",
                    "Human Biology",
                    "Personal Finance",
                    "Psychology Basics",
                    "Astronomy & Space",
                    "Climate & Environment",
                    "Basic Economics",
                    "Nutrition & Health",
                    "Digital Literacy",
                    "Critical Thinking"
                )

                val defaultTopics = newTopics.map { name ->
                    val id = name.replace(" ", "_").lowercase()
                    TopicProgress(id = id, topicName = name, masteryScore = 0, difficultyLevel = "Easy", attemptsCount = 0)
                }

                for (topic in defaultTopics) {
                    collection.document(topic.id).set(topic).await()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addCustomTopic(name: String, difficulty: String): Result<Unit> {
        val collection = userTopicCollection() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val safeId = name.replace(Regex("[^a-zA-Z0-9]"), "_").lowercase() + "_" + UUID.randomUUID().toString().substring(0, 5)
            val topic = TopicProgress(
                id = safeId,
                topicName = name,
                masteryScore = 0,
                difficultyLevel = difficulty,
                attemptsCount = 0
            )
            collection.document(topic.id).set(topic).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteTopic(topicId: String): Result<Unit> {
        val collection = userTopicCollection() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            collection.document(topicId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getTopicProgress(): Flow<List<TopicProgress>> = callbackFlow {
        val collection = userTopicCollection()
        if (collection == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val registration = collection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val topics = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(TopicProgress::class.java)
                }
                trySend(topics)
            }
        }

        awaitClose { registration.remove() }
    }

    suspend fun updateTopicAfterQuiz(topicId: String, scorePercent: Int): Result<Unit> {
        val collection = userTopicCollection() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val docRef = collection.document(topicId)
            val snapshot = docRef.get().await()
            val currentTopic = snapshot.toObject(TopicProgress::class.java)

            val newAttempts = (currentTopic?.attemptsCount ?: 0) + 1
            val difficulty = when {
                scorePercent < 50 -> "Easy"
                scorePercent in 50..79 -> "Medium"
                else -> "Hard"
            }

            val updated = mapOf(
                "masteryScore" to scorePercent,
                "attemptsCount" to newAttempts,
                "difficultyLevel" to difficulty,
                "lastPracticed" to System.currentTimeMillis()
            )

            docRef.update(updated).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveStudyPlan(weakTopics: List<String>, recommendationText: String): Result<Unit> {
        val collection = userStudyPlanCollection() ?: return Result.failure(Exception("User not authenticated"))
        return try {
            val plan = StudyPlan(
                weakTopics = weakTopics,
                recommendationText = recommendationText,
                createdAt = System.currentTimeMillis()
            )
            collection.add(plan).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getLatestStudyPlan(): Flow<StudyPlan?> = callbackFlow {
        val collection = userStudyPlanCollection()
        if (collection == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val registration = collection.orderBy("createdAt", Query.Direction.DESCENDING).limit(1)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                if (snapshot != null && !snapshot.isEmpty) {
                    val plan = snapshot.documents.firstOrNull()?.toObject(StudyPlan::class.java)
                    trySend(plan)
                } else {
                    trySend(null)
                }
            }

        awaitClose { registration.remove() }
    }
}
