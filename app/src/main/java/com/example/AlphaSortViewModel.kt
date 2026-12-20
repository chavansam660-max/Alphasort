package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AlphabetCoachEngine
import com.example.data.AnswerRecord
import com.example.data.AppLang
import com.example.data.AppScreen
import com.example.data.AppStrings
import com.example.data.Difficulty
import com.example.data.PreferencesRepository
import com.example.data.QuestionBank
import com.example.data.QuizMode
import com.example.data.QuizQuestion
import com.example.data.QuizUiState
import com.example.data.SoundHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AlphaSortViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PreferencesRepository(application.applicationContext)
    private val sound = SoundHelper()

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val initial = repo.preferencesFlow.first()
            _uiState.update {
                it.copy(
                    isLoaded = true,
                    prefs = initial,
                    screen = if (initial.skipIntro) AppScreen.SETUP else AppScreen.INTRO,
                )
            }
            repo.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(prefs = prefs) }
            }
        }
    }

    override fun onCleared() {
        sound.release()
        super.onCleared()
    }

    fun setLanguage(lang: AppLang) {
        sound.playTap(_uiState.value.prefs.soundEnabled)
        viewModelScope.launch { repo.setLanguage(lang) }
    }

    fun toggleSound() {
        val next = !_uiState.value.prefs.soundEnabled
        if (next) sound.playTap(true)
        viewModelScope.launch { repo.setSoundEnabled(next) }
    }

    fun openIntro() {
        sound.playTap(_uiState.value.prefs.soundEnabled)
        _uiState.update { it.copy(screen = AppScreen.INTRO, introSlide = 0) }
    }

    fun goHome() {
        sound.playTap(_uiState.value.prefs.soundEnabled)
        _uiState.update {
            it.copy(
                screen = AppScreen.SETUP,
                isPracticeRetry = false,
                practiceRetryQuestion = null,
            )
        }
    }

    fun setIntroSlide(index: Int) {
        sound.playTap(_uiState.value.prefs.soundEnabled)
        _uiState.update { it.copy(introSlide = index.coerceIn(0, 2)) }
    }

    fun skipIntro() {
        sound.playTap(_uiState.value.prefs.soundEnabled)
        _uiState.update { it.copy(screen = AppScreen.SETUP) }
    }

    fun completeIntro(playerName: String, skipNextTime: Boolean) {
        sound.playTap(_uiState.value.prefs.soundEnabled)
        viewModelScope.launch {
            repo.setPlayerName(playerName)
            repo.setSkipIntro(skipNextTime)
        }
        _uiState.update { it.copy(screen = AppScreen.SETUP) }
    }

    fun selectMode(mode: QuizMode) {
        sound.playTap(_uiState.value.prefs.soundEnabled)
        _uiState.update { it.copy(selectedMode = mode) }
    }

    fun selectDifficulty(diff: Difficulty) {
        sound.playTap(_uiState.value.prefs.soundEnabled)
        _uiState.update { it.copy(selectedDifficulty = diff) }
    }

    fun selectCount(count: Int) {
        sound.playTap(_uiState.value.prefs.soundEnabled)
        _uiState.update { it.copy(questionCount = count) }
    }

    fun startQuiz(customQuestions: List<QuizQuestion>? = null) {
        val state = _uiState.value
        sound.playTap(state.prefs.soundEnabled)
        val questions = customQuestions
            ?: QuestionBank.generateSession(state.selectedDifficulty, state.questionCount)
        _uiState.update {
            it.copy(
                screen = AppScreen.QUIZ,
                questions = questions,
                currentIndex = 0,
                isPracticeRetry = false,
                practiceRetryQuestion = null,
                placedWords = emptyList(),
                selectedMcqIndex = null,
                eliminatedMcqIndices = emptySet(),
                hintLevel = 0,
                usedHintCurrent = false,
                isSubmitted = false,
                isCurrentCorrect = false,
                currentAnalysis = null,
                selectedCoachRowIndex = 0,
                sessionScore = 0,
                records = emptyList(),
                lastSessionBestUpdated = false,
            )
        }
    }

    fun tapBankWord(word: String) {
        val state = _uiState.value
        if (state.isSubmitted) return
        if (state.placedWords.contains(word) || state.placedWords.size >= 4) return
        sound.playTap(state.prefs.soundEnabled)
        _uiState.update { it.copy(placedWords = it.placedWords + word) }
    }

    fun removeSlotAt(slotIndex: Int) {
        val state = _uiState.value
        if (state.isSubmitted) return
        if (slotIndex !in state.placedWords.indices) return
        sound.playTap(state.prefs.soundEnabled)
        _uiState.update {
            val mutable = it.placedWords.toMutableList()
            mutable.removeAt(slotIndex)
            it.copy(placedWords = mutable)
        }
    }

    fun undoWord() {
        val state = _uiState.value
        if (state.isSubmitted || state.placedWords.isEmpty()) return
        sound.playTap(state.prefs.soundEnabled)
        _uiState.update { it.copy(placedWords = it.placedWords.dropLast(1)) }
    }

    fun resetWords() {
        val state = _uiState.value
        if (state.isSubmitted || state.placedWords.isEmpty()) return
        sound.playTap(state.prefs.soundEnabled)
        _uiState.update { it.copy(placedWords = emptyList()) }
    }

    fun useHint() {
        val state = _uiState.value
        val q = state.currentQuestion ?: return
        if (state.isSubmitted) return
        val strings = AppStrings.get(state.prefs.language)
        if (state.hintLevel >= 2) {
            showToast(strings.hintNoMore)
            return
        }
        sound.playTap(state.prefs.soundEnabled)
        val nextLevel = state.hintLevel + 1
        _uiState.update {
            it.copy(hintLevel = nextLevel, usedHintCurrent = true)
        }
    }

    fun selectMcqOption(index: Int) {
        val state = _uiState.value
        if (state.isSubmitted || state.eliminatedMcqIndices.contains(index)) return
        sound.playTap(state.prefs.soundEnabled)
        _uiState.update { it.copy(selectedMcqIndex = index) }
    }

    fun useFiftyFifty() {
        val state = _uiState.value
        val q = state.currentQuestion ?: return
        if (state.isSubmitted || state.eliminatedMcqIndices.isNotEmpty()) return
        val wrongIndices = q.mcqOptions.mapIndexedNotNull { idx, opt ->
            if (!opt.isCorrect) idx else null
        }.shuffled().take(2).toSet()
        sound.playTap(state.prefs.soundEnabled)
        val strings = AppStrings.get(state.prefs.language)
        _uiState.update {
            val newSelected = if (it.selectedMcqIndex in wrongIndices) null else it.selectedMcqIndex
            it.copy(
                eliminatedMcqIndices = wrongIndices,
                selectedMcqIndex = newSelected,
                usedHintCurrent = true,
            )
        }
        showToast(strings.fiftyUsedToast)
    }

    fun checkAnswer() {
        val state = _uiState.value
        val q = state.currentQuestion ?: return
        if (state.isSubmitted) return

        val userOrder: List<String> = when (state.selectedMode) {
            QuizMode.TAP -> if (state.placedWords.size == q.correctOrder.size) state.placedWords else return
            QuizMode.MCQ -> {
                val idx = state.selectedMcqIndex ?: return
                q.mcqOptions.getOrNull(idx)?.words ?: return
            }
        }

        val isCorrect = userOrder == q.correctOrder
        val analysis = AlphabetCoachEngine.analyze(q.originalWords, q.correctOrder, userOrder)
        val focusRow = analysis.mistake?.mismatchIndex ?: 0

        if (isCorrect) {
            sound.playCorrect(state.prefs.soundEnabled)
        } else {
            sound.playWrong(state.prefs.soundEnabled)
        }

        _uiState.update {
            if (it.isPracticeRetry) {
                it.copy(
                    isSubmitted = true,
                    isCurrentCorrect = isCorrect,
                    currentAnalysis = analysis,
                    selectedCoachRowIndex = focusRow,
                    shakeTrigger = if (isCorrect) it.shakeTrigger else it.shakeTrigger + 1,
                )
            } else {
                val record = AnswerRecord(
                    question = q,
                    userOrder = userOrder,
                    isCorrect = isCorrect,
                    mode = it.selectedMode,
                    usedHint = it.usedHintCurrent,
                )
                it.copy(
                    isSubmitted = true,
                    isCurrentCorrect = isCorrect,
                    currentAnalysis = analysis,
                    selectedCoachRowIndex = focusRow,
                    sessionScore = if (isCorrect) it.sessionScore + 1 else it.sessionScore,
                    records = it.records + record,
                    shakeTrigger = if (isCorrect) it.shakeTrigger else it.shakeTrigger + 1,
                )
            }
        }
    }

    fun selectCoachRow(rowIndex: Int) {
        sound.playTap(_uiState.value.prefs.soundEnabled)
        _uiState.update { it.copy(selectedCoachRowIndex = rowIndex) }
    }

    fun startPracticeRetry() {
        val state = _uiState.value
        val q = state.currentQuestion ?: return
        sound.playTap(state.prefs.soundEnabled)
        val rebuilt = QuestionBank.rebuildForPractice(q)
        _uiState.update {
            it.copy(
                isPracticeRetry = true,
                practiceRetryQuestion = rebuilt,
                placedWords = emptyList(),
                selectedMcqIndex = null,
                eliminatedMcqIndices = emptySet(),
                hintLevel = 0,
                usedHintCurrent = false,
                isSubmitted = false,
                isCurrentCorrect = false,
                currentAnalysis = null,
                selectedCoachRowIndex = 0,
            )
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        sound.playTap(state.prefs.soundEnabled)
        if (state.isPracticeRetry) {
            // Return to next regular question after finishing a practice retry
            val nextIdx = state.currentIndex + 1
            if (nextIdx >= state.questions.size) {
                finishSession()
            } else {
                _uiState.update {
                    it.copy(
                        currentIndex = nextIdx,
                        isPracticeRetry = false,
                        practiceRetryQuestion = null,
                        placedWords = emptyList(),
                        selectedMcqIndex = null,
                        eliminatedMcqIndices = emptySet(),
                        hintLevel = 0,
                        usedHintCurrent = false,
                        isSubmitted = false,
                        isCurrentCorrect = false,
                        currentAnalysis = null,
                        selectedCoachRowIndex = 0,
                    )
                }
            }
            return
        }

        val nextIdx = state.currentIndex + 1
        if (nextIdx >= state.questions.size) {
            finishSession()
        } else {
            _uiState.update {
                it.copy(
                    currentIndex = nextIdx,
                    placedWords = emptyList(),
                    selectedMcqIndex = null,
                    eliminatedMcqIndices = emptySet(),
                    hintLevel = 0,
                    usedHintCurrent = false,
                    isSubmitted = false,
                    isCurrentCorrect = false,
                    currentAnalysis = null,
                    selectedCoachRowIndex = 0,
                )
            }
        }
    }

    private fun finishSession() {
        val state = _uiState.value
        sound.playComplete(state.prefs.soundEnabled)
        viewModelScope.launch {
            val isNewBest = repo.recordSessionResult(
                difficulty = state.selectedDifficulty,
                score = state.sessionScore,
                totalQuestions = state.questions.size,
            )
            _uiState.update {
                it.copy(
                    screen = AppScreen.RESULT,
                    isPracticeRetry = false,
                    practiceRetryQuestion = null,
                    lastSessionBestUpdated = isNewBest,
                )
            }
        }
    }

    fun retryWrong() {
        val wrong = _uiState.value.records.filter { !it.isCorrect }.map {
            QuestionBank.rebuildForPractice(it.question)
        }
        if (wrong.isEmpty()) {
            showToast(AppStrings.get(_uiState.value.prefs.language).allCorrectMsg)
            return
        }
        startQuiz(customQuestions = wrong)
    }

    fun handleBackPress(): Boolean {
        val state = _uiState.value
        return when (state.screen) {
            AppScreen.INTRO -> {
                if (state.introSlide > 0) {
                    setIntroSlide(state.introSlide - 1)
                    true
                } else {
                    false
                }
            }
            AppScreen.QUIZ -> {
                goHome()
                true
            }
            AppScreen.RESULT -> {
                goHome()
                true
            }
            AppScreen.SETUP -> false
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
        viewModelScope.launch {
            delay(2200)
            _uiState.update {
                if (it.toastMessage == message) it.copy(toastMessage = null) else it
            }
        }
    }
}
