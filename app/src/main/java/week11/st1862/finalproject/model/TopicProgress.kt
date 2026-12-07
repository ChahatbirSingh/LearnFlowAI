package week11.st1862.finalproject.model

import com.google.firebase.firestore.DocumentId

data class TopicProgress(
    @DocumentId val id: String = "",
    val topicName: String = "",
    val masteryScore: Int = 0,
    val difficultyLevel: String = "Easy",
    val attemptsCount: Int = 0,
    val lastPracticed: Long = 0L
)
