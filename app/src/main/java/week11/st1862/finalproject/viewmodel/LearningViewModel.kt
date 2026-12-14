package week11.st1862.finalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import week11.st1862.finalproject.data.AIService
import week11.st1862.finalproject.data.LearningRepository
import week11.st1862.finalproject.model.QuizQuestion
import week11.st1862.finalproject.model.StudyPlan
import week11.st1862.finalproject.model.TopicProgress

sealed class Screen {
    object Dashboard : Screen()
    data class Quiz(val topicId: String, val topicName: String) : Screen()
    object StudyPlanScreen : Screen()
}

class LearningViewModel(
    private val repository: LearningRepository = LearningRepository(),
    private val aiService: AIService = AIService()
) : ViewModel() {

    private val _currentScreen = MutableStateFlow<Screen>(Screen.Dashboard)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _topics = MutableStateFlow<List<TopicProgress>>(emptyList())
    val topics: StateFlow<List<TopicProgress>> = _topics.asStateFlow()

    private val _topicFilter = MutableStateFlow("All")
    val topicFilter: StateFlow<String> = _topicFilter.asStateFlow()

    private val _latestPlan = MutableStateFlow<StudyPlan?>(null)
    val latestPlan: StateFlow<StudyPlan?> = _latestPlan.asStateFlow()

    private val _isGeneratingPlan = MutableStateFlow(false)
    val isGeneratingPlan: StateFlow<Boolean> = _isGeneratingPlan.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _repoError = MutableStateFlow<String?>(null)
    val repoError: StateFlow<String?> = _repoError.asStateFlow()

    // Dynamic Quiz States
    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<QuizQuestion>> = _quizQuestions.asStateFlow()

    private val _isGeneratingQuiz = MutableStateFlow(false)
    val isGeneratingQuiz: StateFlow<Boolean> = _isGeneratingQuiz.asStateFlow()

    private val _isSubmittingQuiz = MutableStateFlow(false)
    val isSubmittingQuiz: StateFlow<Boolean> = _isSubmittingQuiz.asStateFlow()

    private val _quizError = MutableStateFlow<String?>(null)
    val quizError: StateFlow<String?> = _quizError.asStateFlow()

    fun loadUserData() {
        viewModelScope.launch {
            val result = repository.seedDefaultTopicsIfEmpty()
            result.onFailure {
                _repoError.value = it.localizedMessage ?: "Failed to load topics"
            }

            launch {
                repository.getTopicProgress().collect { topicList ->
                    _topics.value = topicList.sortedByDescending { it.lastPracticed }
                }
            }

            launch {
                repository.getLatestStudyPlan().collect { plan ->
                    _latestPlan.value = plan
                }
            }
        }
    }

    fun setTopicFilter(filter: String) {
        _topicFilter.value = filter
    }

    fun addCustomTopic(name: String, difficulty: String) {
        viewModelScope.launch {
            val result = repository.addCustomTopic(name, difficulty)
            result.onFailure {
                _repoError.value = it.localizedMessage ?: "Failed to add custom topic"
            }
        }
    }

    fun deleteTopic(topicId: String) {
        viewModelScope.launch {
            val result = repository.deleteTopic(topicId)
            result.onFailure {
                _repoError.value = it.localizedMessage ?: "Failed to delete topic"
            }
        }
    }

    fun navigateToDashboard() {
        _currentScreen.value = Screen.Dashboard
    }

    fun navigateToQuiz(topicId: String, topicName: String, difficulty: String) {
        _currentScreen.value = Screen.Quiz(topicId, topicName)
        generateQuiz(topicName, difficulty)
    }

    private fun generateQuiz(topicName: String, difficulty: String) {
        _isGeneratingQuiz.value = true
        _quizError.value = null
        _quizQuestions.value = emptyList()

        viewModelScope.launch {
            try {
                val questions = aiService.generateQuizQuestions(topicName, difficulty)
                _quizQuestions.value = questions
            } catch (e: Exception) {
                _quizError.value = e.localizedMessage ?: "Failed to generate quiz. Please try again."
            } finally {
                _isGeneratingQuiz.value = false
            }
        }
    }

    fun navigateToStudyPlan() {
        _currentScreen.value = Screen.StudyPlanScreen
        if (_latestPlan.value == null && !_isGeneratingPlan.value) {
            generateStudyPlan()
        }
    }

    fun submitQuizResult(topicId: String, scorePercent: Int, onSuccess: () -> Unit) {
        _isSubmittingQuiz.value = true
        _repoError.value = null
        viewModelScope.launch {
            val result = repository.updateTopicAfterQuiz(topicId, scorePercent)
            result.onSuccess {
                onSuccess()
            }
            result.onFailure {
                _repoError.value = it.localizedMessage ?: "Failed to save quiz results."
            }
            _isSubmittingQuiz.value = false
        }
    }

    fun generateStudyPlan() {
        if (_topics.value.isEmpty()) return
        _isGeneratingPlan.value = true
        _aiError.value = null
        viewModelScope.launch {
            try {
                val recommendation = aiService.generateAdaptiveStudyPlan(_topics.value)
                val weakTopics = _topics.value
                    .filter { it.masteryScore < 70 }
                    .map { it.topicName }
                    .ifEmpty { listOf(_topics.value.minByOrNull { it.masteryScore }?.topicName ?: "General") }

                val result = repository.saveStudyPlan(weakTopics, recommendation)
                result.onFailure {
                    _aiError.value = "Failed to save study plan to database."
                }
            } catch (e: Exception) {
                _aiError.value = e.localizedMessage ?: "Failed to generate study plan"
            } finally {
                _isGeneratingPlan.value = false
            }
        }
    }
}
