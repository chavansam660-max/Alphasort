package com.example.data

enum class AppLang(val code: String, val chipLabel: String, val cardTitle: String, val cardSubtitle: String) {
    MR("mr", "मराठी", "मराठी", "सोपी मराठी"),
    HI("hi", "Hinglish", "Hinglish", "Hindi + English"),
    EN("en", "EN", "English", "Simple English");

    companion object {
        fun fromCode(code: String?): AppLang = entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class QuizMode(val key: String) {
    TAP("tap"),
    MCQ("mcq");

    companion object {
        fun fromKey(key: String?): QuizMode = entries.firstOrNull { it.key == key } ?: TAP
    }
}

enum class Difficulty(val key: String) {
    EASY("easy"),
    MEDIUM("medium"),
    HARD("hard"),
    MIX("mix");

    companion object {
        fun fromKey(key: String?): Difficulty = entries.firstOrNull { it.key == key } ?: EASY
    }
}

enum class AppScreen {
    INTRO,
    SETUP,
    QUIZ,
    RESULT,
}

data class QuizQuestion(
    val id: String,
    val difficulty: Difficulty,
    val originalWords: List<String>,
    val correctOrder: List<String>,
    val mcqOptions: List<McqOption>,
)

data class McqOption(
    val label: String, // "A", "B", "C", "D"
    val words: List<String>,
    val isCorrect: Boolean,
)

data class AnswerRecord(
    val question: QuizQuestion,
    val userOrder: List<String>,
    val isCorrect: Boolean,
    val mode: QuizMode,
    val usedHint: Boolean,
)

data class ComparisonRow(
    val rank: Int,
    val word: String,
    val letters: List<Char>,
    val decisiveIndex: Int, // 0-based index where this word differs from neighbor
    val reasonCode: PairReason,
    val comparedWith: String?,
    val isCapitalized: Boolean,
)

enum class PairReason {
    FIRST_WORD,
    PREFIX_SHORTER,
    LETTER_DIFF,
}

data class MistakeDiagnosis(
    val mismatchIndex: Int,
    val userWord: String,
    val correctWord: String,
    val diffIndex: Int,
    val isPrefixMistake: Boolean,
    val isCapitalTrap: Boolean,
    val badChar: Char?,
    val okChar: Char?,
)

data class QuestionAnalysis(
    val rows: List<ComparisonRow>,
    val maxShownLetters: Int,
    val hasCapitalTrap: Boolean,
    val hasPrefixTrap: Boolean,
    val hasSilentLeadTrap: Boolean,
    val mistake: MistakeDiagnosis?,
)

data class UserStats(
    val gamesPlayed: Int = 0,
    val totalAnswered: Int = 0,
    val totalCorrect: Int = 0,
    val bestEasy: Int = -1,
    val bestMedium: Int = -1,
    val bestHard: Int = -1,
    val bestMix: Int = -1,
) {
    val accuracyPercent: Int
        get() = if (totalAnswered == 0) 0 else ((totalCorrect * 100.0) / totalAnswered).toInt()

    fun bestFor(difficulty: Difficulty): Int = when (difficulty) {
        Difficulty.EASY -> bestEasy
        Difficulty.MEDIUM -> bestMedium
        Difficulty.HARD -> bestHard
        Difficulty.MIX -> bestMix
    }
}

data class UserPreferences(
    val language: AppLang = AppLang.MR,
    val playerName: String = "",
    val skipIntro: Boolean = false,
    val soundEnabled: Boolean = true,
    val stats: UserStats = UserStats(),
)

data class QuizUiState(
    val isLoaded: Boolean = false,
    val screen: AppScreen = AppScreen.INTRO,
    val introSlide: Int = 0,
    val prefs: UserPreferences = UserPreferences(),
    val selectedMode: QuizMode = QuizMode.TAP,
    val selectedDifficulty: Difficulty = Difficulty.EASY,
    val questionCount: Int = 5,
    // Active Quiz State
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val isPracticeRetry: Boolean = false,
    val practiceRetryQuestion: QuizQuestion? = null,
    val placedWords: List<String> = emptyList(),
    val selectedMcqIndex: Int? = null,
    val eliminatedMcqIndices: Set<Int> = emptySet(),
    val hintLevel: Int = 0,
    val usedHintCurrent: Boolean = false,
    val isSubmitted: Boolean = false,
    val isCurrentCorrect: Boolean = false,
    val currentAnalysis: QuestionAnalysis? = null,
    val selectedCoachRowIndex: Int = 0,
    val sessionScore: Int = 0,
    val records: List<AnswerRecord> = emptyList(),
    val toastMessage: String? = null,
    val shakeTrigger: Int = 0,
    val lastSessionBestUpdated: Boolean = false,
) {
    val currentQuestion: QuizQuestion?
        get() = if (isPracticeRetry) practiceRetryQuestion else questions.getOrNull(currentIndex)
}
