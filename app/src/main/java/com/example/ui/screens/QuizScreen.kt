package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalizedStrings
import com.example.data.QuizMode
import com.example.data.QuizUiState
import com.example.ui.components.AlphaCard
import com.example.ui.components.ExplanationTableCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.MistakeCoachBox
import com.example.ui.components.OutlineActionButton
import com.example.ui.components.SoftActionButton
import com.example.ui.theme.AlphaSortThemeTokens
import com.example.ui.theme.OutfitFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    state: QuizUiState,
    strings: LocalizedStrings,
    onTapBankWord: (String) -> Unit,
    onRemoveSlotAt: (Int) -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onHint: () -> Unit,
    onSelectMcq: (Int) -> Unit,
    onFiftyFifty: () -> Unit,
    onCheck: () -> Unit,
    onSelectCoachRow: (Int) -> Unit,
    onPracticeRetry: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AlphaSortThemeTokens.colors
    val question = state.currentQuestion ?: return
    val total = state.questions.size.coerceAtLeast(1)
    val displayIndex = (state.currentIndex + 1).coerceAtMost(total)
    val targetProgress = displayIndex.toFloat() / total.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(320),
        label = "quiz_progress",
    )

    val shakeX = remember { Animatable(0f) }
    LaunchedEffect(state.shakeTrigger) {
        if (state.shakeTrigger > 0) {
            shakeX.snapTo(0f)
            shakeX.animateTo(12f, tween(50))
            shakeX.animateTo(-12f, tween(55))
            shakeX.animateTo(8f, tween(50))
            shakeX.animateTo(-6f, tween(50))
            shakeX.animateTo(0f, tween(45))
        }
    }

    val canCheck = when (state.selectedMode) {
        QuizMode.TAP -> state.placedWords.size == question.correctOrder.size
        QuizMode.MCQ -> state.selectedMcqIndex != null
    }

    AlphaCard(
        modifier = modifier.graphicsLayer { translationX = shakeX.value },
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Progress Meta
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.qCounter(displayIndex, total),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.muted,
                )
                Text(
                    text = strings.qScoreMeta(state.sessionScore),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.primaryDark,
                )
            }
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(colors.border),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(colors.primary, colors.indigo))),
                )
            }

            Spacer(Modifier.height(12.dp))

            // Practice retry banner
            if (state.isPracticeRetry) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.practiceSoft,
                    border = BorderStroke(1.5.dp, colors.practiceBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = colors.practiceText,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.practiceBanner,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.practiceText,
                        )
                    }
                }
            }

            // Always-visible Original 4 Words card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.primarySoft,
                border = BorderStroke(2.dp, colors.primaryBorder),
            ) {
                Column(modifier = Modifier.padding(13.dp)) {
                    Text(
                        text = strings.qPrompt,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.primaryText,
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        question.originalWords.forEach { word ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.card,
                                border = BorderStroke(1.5.dp, colors.primaryBorderStrong),
                                shadowElevation = 1.dp,
                            ) {
                                Text(
                                    text = word,
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = colors.ink,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Hint box
            if (state.hintLevel > 0 && !state.isSubmitted) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.amberSoft,
                    border = BorderStroke(1.5.dp, colors.amberBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = colors.amberText,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        val hintText = buildString {
                            append(strings.hintPrefix(1, question.correctOrder[0]))
                            if (state.hintLevel >= 2 && question.correctOrder.size >= 2) {
                                append("\n")
                                append(strings.hintPrefix(2, question.correctOrder[1]))
                            }
                        }
                        Text(
                            text = hintText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.amberText,
                            lineHeight = 17.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Mode UI
            if (state.selectedMode == QuizMode.TAP) {
                Text(
                    text = strings.slotsLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.muted,
                )
                Spacer(Modifier.height(6.dp))

                // 2x2 Slots Grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in 0..1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (col in 0..1) {
                                val slotIdx = row * 2 + col
                                val word = state.placedWords.getOrNull(slotIdx)
                                val isCorrectSlot = state.isSubmitted && word == question.correctOrder.getOrNull(slotIdx)
                                val isWrongSlot = state.isSubmitted && word != null && !isCorrectSlot

                                val slotBg = when {
                                    isCorrectSlot -> colors.okSoft
                                    isWrongSlot -> colors.badSoft
                                    word != null -> colors.card
                                    else -> colors.subtleSurface
                                }
                                val slotBorder = when {
                                    isCorrectSlot -> colors.ok
                                    isWrongSlot -> colors.bad
                                    word != null -> colors.primary
                                    else -> colors.borderStrong
                                }
                                val numBg = when {
                                    isCorrectSlot -> colors.ok
                                    isWrongSlot -> colors.bad
                                    word != null -> colors.primary
                                    else -> colors.border
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = word != null && !state.isSubmitted) {
                                            onRemoveSlotAt(slotIdx)
                                        }
                                        .testTag("slot_$slotIdx"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = slotBg,
                                    border = BorderStroke(2.dp, slotBorder),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(numBg),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = "${slotIdx + 1}",
                                                fontSize = 12.sp,
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Black,
                                                color = if (word != null || state.isSubmitted) Color.White else colors.ink,
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = word ?: strings.slotEmpty,
                                            fontWeight = if (word != null) FontWeight.ExtraBold else FontWeight.Medium,
                                            fontSize = if (word != null) 14.sp else 12.sp,
                                            color = if (word != null) colors.ink else colors.muted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = strings.bankLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.muted,
                )
                Spacer(Modifier.height(6.dp))

                // 2x2 Word Bank Grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in 0..1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (col in 0..1) {
                                val wIdx = row * 2 + col
                                val word = question.originalWords.getOrNull(wIdx) ?: continue
                                val used = state.placedWords.contains(word)

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .alpha(if (used) 0.35f else 1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = !used && !state.isSubmitted) {
                                            onTapBankWord(word)
                                        }
                                        .testTag("bank_word_$wIdx"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (used) colors.border else colors.card,
                                    border = BorderStroke(2.dp, colors.borderStrong),
                                    shadowElevation = if (used) 0.dp else 1.dp,
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = word,
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            color = colors.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (!state.isSubmitted) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlineActionButton(
                            text = strings.undo,
                            onClick = onUndo,
                            enabled = state.placedWords.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            testTag = "undo_button",
                        )
                        OutlineActionButton(
                            text = strings.reset,
                            onClick = onReset,
                            enabled = state.placedWords.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            testTag = "reset_button",
                        )
                        SoftActionButton(
                            text = strings.hint,
                            onClick = onHint,
                            enabled = state.hintLevel < 2,
                            modifier = Modifier.weight(1f),
                            testTag = "hint_button",
                        )
                    }
                }
            } else {
                // MCQ Mode UI
                Text(
                    text = strings.mcqLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.muted,
                )
                Spacer(Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    question.mcqOptions.forEachIndexed { idx, opt ->
                        val eliminated = state.eliminatedMcqIndices.contains(idx)
                        val selected = state.selectedMcqIndex == idx
                        val showCorrect = state.isSubmitted && opt.isCorrect
                        val showWrong = state.isSubmitted && selected && !opt.isCorrect

                        val optBg = when {
                            showCorrect -> colors.okSoft
                            showWrong -> colors.badSoft
                            selected -> colors.primarySoft
                            else -> colors.card
                        }
                        val optBorder = when {
                            showCorrect -> colors.ok
                            showWrong -> colors.bad
                            selected -> colors.primary
                            else -> colors.border
                        }
                        val badgeBg = when {
                            showCorrect -> colors.ok
                            showWrong -> colors.bad
                            selected -> colors.primary
                            else -> colors.chipSurface
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .alpha(if (eliminated && !state.isSubmitted) 0.35f else 1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !state.isSubmitted && !eliminated) {
                                    onSelectMcq(idx)
                                }
                                .testTag("mcq_option_$idx"),
                            shape = RoundedCornerShape(12.dp),
                            color = optBg,
                            border = BorderStroke(2.dp, optBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(badgeBg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = opt.label,
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        color = if (showCorrect || showWrong || selected) Color.White else colors.ink,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = opt.words.joinToString(", "),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.ink,
                                    textDecoration = if (eliminated) TextDecoration.LineThrough else TextDecoration.None,
                                    lineHeight = 18.sp,
                                )
                            }
                        }
                    }
                }

                if (!state.isSubmitted) {
                    Spacer(Modifier.height(10.dp))
                    SoftActionButton(
                        text = strings.fiftyFifty,
                        onClick = onFiftyFifty,
                        enabled = state.eliminatedMcqIndices.isEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "fifty_fifty_button",
                    )
                }
            }

            // Check Answer button (before submit)
            if (!state.isSubmitted) {
                Spacer(Modifier.height(12.dp))
                GradientActionButton(
                    text = strings.checkAnswer,
                    onClick = onCheck,
                    enabled = canCheck,
                    isSuccess = true,
                    testTag = "check_answer_button",
                )
            }

            // Feedback & Explanation Panel
            AnimatedVisibility(
                visible = state.isSubmitted,
                enter = fadeIn(tween(220)) + expandVertically(tween(250)),
            ) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    val bannerText = when {
                        state.isPracticeRetry && state.isCurrentCorrect -> strings.fbPracticeCorrect
                        state.isCurrentCorrect -> strings.fbCorrect
                        else -> strings.fbWrong
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (state.isCurrentCorrect) colors.okSoft else colors.badSoft,
                        border = BorderStroke(2.dp, if (state.isCurrentCorrect) colors.okBorder else colors.badBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (state.isCurrentCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = if (state.isCurrentCorrect) colors.okText else colors.badText,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = bannerText,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = if (state.isCurrentCorrect) colors.okText else colors.badText,
                            )
                        }
                    }

                    val analysis = state.currentAnalysis
                    if (analysis != null) {
                        if (!state.isCurrentCorrect && analysis.mistake != null) {
                            Spacer(Modifier.height(10.dp))
                            MistakeCoachBox(analysis = analysis, strings = strings)
                        }
                        Spacer(Modifier.height(10.dp))
                        ExplanationTableCard(
                            analysis = analysis,
                            selectedRowIndex = state.selectedCoachRowIndex,
                            strings = strings,
                            onRowClick = onSelectCoachRow,
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    val isLast = state.currentIndex + 1 >= state.questions.size
                    val nextLabel = when {
                        isLast -> strings.seeResultsBtn
                        else -> strings.nextQuestionBtn
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!state.isCurrentCorrect && !state.isPracticeRetry) {
                            SoftActionButton(
                                text = strings.practiceAgainBtn,
                                onClick = onPracticeRetry,
                                modifier = Modifier.weight(1f),
                                testTag = "practice_again_button",
                            )
                        }
                        GradientActionButton(
                            text = nextLabel,
                            onClick = onNext,
                            modifier = Modifier.weight(1.2f),
                            testTag = "next_question_button",
                        )
                    }
                }
            }
        }
    }
}
