package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Difficulty
import com.example.data.LocalizedStrings
import com.example.data.QuizMode
import com.example.data.UserStats
import com.example.ui.components.AlphaCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.SectionHeaderLabel
import com.example.ui.theme.AlphaSortThemeTokens
import com.example.ui.theme.OutfitFontFamily

@Composable
fun SetupScreen(
    playerName: String,
    stats: UserStats,
    selectedMode: QuizMode,
    selectedDifficulty: Difficulty,
    questionCount: Int,
    strings: LocalizedStrings,
    onModeSelect: (QuizMode) -> Unit,
    onDifficultySelect: (Difficulty) -> Unit,
    onCountSelect: (Int) -> Unit,
    onStartQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AlphaSortThemeTokens.colors

    AlphaCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = strings.greet(playerName),
                style = MaterialTheme.typography.headlineMedium.copy(color = colors.ink),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = strings.setupSub,
                style = MaterialTheme.typography.bodyMedium.copy(color = colors.muted),
            )
            Spacer(Modifier.height(12.dp))

            // Stats bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.subtleSurface,
                border = BorderStroke(1.dp, colors.border),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatCell(value = "${stats.gamesPlayed}", label = strings.stGames)
                    StatCell(value = "${stats.accuracyPercent}%", label = strings.stAcc)
                    StatCell(value = "${stats.totalAnswered}", label = strings.stAns)
                }
            }

            // Mode Selection
            SectionHeaderLabel(text = strings.modeLabel)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ModeChoiceCard(
                    icon = Icons.Rounded.TouchApp,
                    title = strings.modeTapTitle,
                    desc = strings.modeTapDesc,
                    selected = selectedMode == QuizMode.TAP,
                    onClick = { onModeSelect(QuizMode.TAP) },
                    modifier = Modifier.weight(1f),
                    testTag = "mode_tap_card",
                )
                ModeChoiceCard(
                    icon = Icons.Rounded.Quiz,
                    title = strings.modeMcqTitle,
                    desc = strings.modeMcqDesc,
                    selected = selectedMode == QuizMode.MCQ,
                    onClick = { onModeSelect(QuizMode.MCQ) },
                    modifier = Modifier.weight(1f),
                    testTag = "mode_mcq_card",
                )
            }

            // Difficulty Selection (2x2)
            SectionHeaderLabel(text = strings.diffLabel)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DifficultyChoiceCard(
                        title = strings.dEasyTitle,
                        desc = strings.dEasyDesc,
                        dotColor = colors.ok,
                        bestPct = stats.bestFor(Difficulty.EASY),
                        strings = strings,
                        selected = selectedDifficulty == Difficulty.EASY,
                        onClick = { onDifficultySelect(Difficulty.EASY) },
                        modifier = Modifier.weight(1f),
                        testTag = "diff_easy_card",
                    )
                    DifficultyChoiceCard(
                        title = strings.dMedTitle,
                        desc = strings.dMedDesc,
                        dotColor = colors.amber,
                        bestPct = stats.bestFor(Difficulty.MEDIUM),
                        strings = strings,
                        selected = selectedDifficulty == Difficulty.MEDIUM,
                        onClick = { onDifficultySelect(Difficulty.MEDIUM) },
                        modifier = Modifier.weight(1f),
                        testTag = "diff_medium_card",
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DifficultyChoiceCard(
                        title = strings.dHardTitle,
                        desc = strings.dHardDesc,
                        dotColor = colors.bad,
                        bestPct = stats.bestFor(Difficulty.HARD),
                        strings = strings,
                        selected = selectedDifficulty == Difficulty.HARD,
                        onClick = { onDifficultySelect(Difficulty.HARD) },
                        modifier = Modifier.weight(1f),
                        testTag = "diff_hard_card",
                    )
                    DifficultyChoiceCard(
                        title = strings.dMixTitle,
                        desc = strings.dMixDesc,
                        dotColor = colors.indigo,
                        showSparkle = true,
                        bestPct = stats.bestFor(Difficulty.MIX),
                        strings = strings,
                        selected = selectedDifficulty == Difficulty.MIX,
                        onClick = { onDifficultySelect(Difficulty.MIX) },
                        modifier = Modifier.weight(1f),
                        testTag = "diff_mix_card",
                    )
                }
            }

            // Question Count
            SectionHeaderLabel(text = strings.countLabel)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CountChoiceCard(
                    label = strings.c5Title,
                    selected = questionCount == 5,
                    onClick = { onCountSelect(5) },
                    modifier = Modifier.weight(1f),
                    testTag = "count_5_card",
                )
                CountChoiceCard(
                    label = strings.c10Title,
                    selected = questionCount == 10,
                    onClick = { onCountSelect(10) },
                    modifier = Modifier.weight(1f),
                    testTag = "count_10_card",
                )
            }

            GradientActionButton(
                text = strings.startQuiz,
                onClick = onStartQuiz,
                testTag = "start_quiz_button",
            )
        }
    }
}

@Composable
private fun StatCell(value: String, label: String) {
    val colors = AlphaSortThemeTokens.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 18.sp,
            color = colors.primaryDark,
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.muted,
        )
    }
}

@Composable
private fun ModeChoiceCard(
    icon: ImageVector,
    title: String,
    desc: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
) {
    val colors = AlphaSortThemeTokens.colors
    Surface(
        modifier = modifier
            .heightIn(min = 66.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.primarySoft else colors.card,
        border = BorderStroke(2.dp, if (selected) colors.primary else colors.border),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) colors.primaryDark else colors.muted,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = if (selected) colors.primaryDark else colors.ink,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = desc,
                fontSize = 11.sp,
                color = colors.muted,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun DifficultyChoiceCard(
    title: String,
    desc: String,
    dotColor: Color,
    bestPct: Int,
    strings: LocalizedStrings,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showSparkle: Boolean = false,
    testTag: String = "",
) {
    val colors = AlphaSortThemeTokens.colors
    Surface(
        modifier = modifier
            .heightIn(min = 78.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.primarySoft else colors.card,
        border = BorderStroke(2.dp, if (selected) colors.primary else colors.border),
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = if (selected) colors.primaryDark else colors.ink,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
                if (showSparkle) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = dotColor,
                        modifier = Modifier.size(15.dp),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(dotColor),
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = desc,
                fontSize = 11.sp,
                color = colors.muted,
                lineHeight = 14.sp,
            )
            if (bestPct >= 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.bestPrefix(bestPct),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.ok,
                )
            }
        }
    }
}

@Composable
private fun CountChoiceCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
) {
    val colors = AlphaSortThemeTokens.colors
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.primarySoft else colors.card,
        border = BorderStroke(2.dp, if (selected) colors.primary else colors.border),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = if (selected) colors.primaryDark else colors.ink,
                textAlign = TextAlign.Center,
            )
        }
    }
}
