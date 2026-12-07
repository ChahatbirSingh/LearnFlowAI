package week11.st1862.finalproject.model

import com.google.firebase.firestore.DocumentId

data class StudyPlan(
    @DocumentId val id: String = "",
    val weakTopics: List<String> = emptyList(),
    val recommendationText: String = "",
    val createdAt: Long = 0L
)
