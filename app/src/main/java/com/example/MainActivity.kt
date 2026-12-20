package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppScreen
import com.example.data.AppStrings
import com.example.ui.components.AlphaTopBar
import com.example.ui.screens.IntroScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.theme.AlphaSortTheme
import com.example.ui.theme.AlphaSortThemeTokens

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlphaSortTheme {
                AlphaSortApp()
            }
        }
    }
}

@Composable
fun AlphaSortApp(viewModel: AlphaSortViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = AlphaSortThemeTokens.colors
    val strings = AppStrings.get(state.prefs.language)
    val scrollState = rememberScrollState()

    // Scroll back to top smoothly when switching major screens or questions
    LaunchedEffect(state.screen, state.currentIndex, state.isPracticeRetry) {
        scrollState.scrollTo(0)
    }

    BackHandler(enabled = state.screen != AppScreen.SETUP && !(state.screen == AppScreen.INTRO && state.introSlide == 0)) {
        viewModel.handleBackPress()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
        containerColor = colors.bg,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (state.isLoaded) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp),
                    ) {
                        AlphaTopBar(
                            selectedLang = state.prefs.language,
                            soundEnabled = state.prefs.soundEnabled,
                            onHomeClick = { viewModel.goHome() },
                            onLangSelect = { viewModel.setLanguage(it) },
                            onInfoClick = { viewModel.openIntro() },
                            onSoundToggle = { viewModel.toggleSound() },
                        )

                        Spacer(Modifier.height(12.dp))

                        AnimatedContent(
                            targetState = state.screen,
                            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                            label = "screen_switch",
                        ) { screen ->
                            when (screen) {
                                AppScreen.INTRO -> IntroScreen(
                                    slideIndex = state.introSlide,
                                    selectedLang = state.prefs.language,
                                    initialName = state.prefs.playerName,
                                    initialSkipNext = state.prefs.skipIntro,
                                    strings = strings,
                                    onLangSelect = { viewModel.setLanguage(it) },
                                    onSlideChange = { viewModel.setIntroSlide(it) },
                                    onSkip = { viewModel.skipIntro() },
                                    onFinish = { name, skip -> viewModel.completeIntro(name, skip) },
                                )
                                AppScreen.SETUP -> SetupScreen(
                                    playerName = state.prefs.playerName,
                                    stats = state.prefs.stats,
                                    selectedMode = state.selectedMode,
                                    selectedDifficulty = state.selectedDifficulty,
                                    questionCount = state.questionCount,
                                    strings = strings,
                                    onModeSelect = { viewModel.selectMode(it) },
                                    onDifficultySelect = { viewModel.selectDifficulty(it) },
                                    onCountSelect = { viewModel.selectCount(it) },
                                    onStartQuiz = { viewModel.startQuiz() },
                                )
                                AppScreen.QUIZ -> QuizScreen(
                                    state = state,
                                    strings = strings,
                                    onTapBankWord = { viewModel.tapBankWord(it) },
                                    onRemoveSlotAt = { viewModel.removeSlotAt(it) },
                                    onUndo = { viewModel.undoWord() },
                                    onReset = { viewModel.resetWords() },
                                    onHint = { viewModel.useHint() },
                                    onSelectMcq = { viewModel.selectMcqOption(it) },
                                    onFiftyFifty = { viewModel.useFiftyFifty() },
                                    onCheck = { viewModel.checkAnswer() },
                                    onSelectCoachRow = { viewModel.selectCoachRow(it) },
                                    onPracticeRetry = { viewModel.startPracticeRetry() },
                                    onNext = { viewModel.nextQuestion() },
                                )
                                AppScreen.RESULT -> ResultScreen(
                                    state = state,
                                    strings = strings,
                                    onRetryWrong = { viewModel.retryWrong() },
                                    onPlayAgain = { viewModel.startQuiz() },
                                    onBackSetup = { viewModel.goHome() },
                                )
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                    }
                }
            }

            // Floating Toast Pill
            AnimatedVisibility(
                visible = state.toastMessage != null,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 18.dp, start = 16.dp, end = 16.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.ink,
                    shadowElevation = 6.dp,
                ) {
                    Text(
                        text = state.toastMessage ?: "",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}
