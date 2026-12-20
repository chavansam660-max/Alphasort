package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AlphabetCoachEngine
import com.example.data.AnswerRecord
import com.example.data.LocalizedStrings
import com.example.data.QuizUiState
import com.example.ui.components.AlphaCard
import com.example.ui.components.ExplanationTableCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.OutlineActionButton
import com.example.ui.components.SectionHeaderLabel
import com.example.ui.components.SoftActionButton
import com.example.ui.theme.AlphaSortThemeTokens
import com.example.ui.theme.OutfitFontFamily

@Composable
fun ResultScreen(
    state: QuizUiState,
    strings: LocalizedStrings,
    onRetryWrong: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackSetup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AlphaSortThemeTokens.colors
    val context = LocalContext.current
    val total = state.records.size.coerceAtLeast(1)
    val score = state.records.count { it.isCorrect }
    val pct = ((score * 100.0) / total).toInt()
    val wrongCount = state.records.count { !it.isCorrect }

    val title = when {
        pct == 100 -> strings.resTitlePerfect
        pct >= 80 -> strings.resTitleGreat
        pct >= 50 -> strings.resTitleGood
        else -> strings.resTitleKeepGoing
    }
    val ringColor = when {
        pct >= 80 -> colors.ok
        pct >= 50 -> colors.amber
        else -> colors.bad
    }

    val arcProgress = remember { Animatable(0f) }
    LaunchedEffect(pct) {
        arcProgress.snapTo(0f)
        arcProgress.animateTo(
            targetValue = pct / 100f,
            animationSpec = tween(durationMillis = 850, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
        )
    }

    AlphaCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(color = colors.ink),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.resSub(score, total),
                style = MaterialTheme.typography.bodyMedium.copy(color = colors.muted),
                textAlign = TextAlign.Center,
            )

            if (state.lastSessionBestUpdated) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = CircleShape,
                    color = colors.amberSoft,
                    border = BorderStroke(1.dp, colors.amberBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = colors.amber,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = strings.newBestBadge,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.amberText,
                        )
                    }
                }
            }

            // Animated Score Ring
            Box(
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .size(140.dp),
                contentAlignment = Alignment.Center,
            ) {
                val trackColor = colors.border
                Canvas(modifier = Modifier.size(132.dp)) {
                    val strokeWidth = 12.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * arcProgress.value,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$pct%",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp,
                        color = colors.ink,
                    )
                    Text(
                        text = "$score / $total",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.muted,
                    )
                }
            }

            // Action Rows
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (wrongCount > 0) {
                    GradientActionButton(
                        text = strings.retryWrongBtn(wrongCount),
                        onClick = onRetryWrong,
                        modifier = Modifier.weight(1.2f),
                        testTag = "retry_wrong_button",
                    )
                }
                SoftActionButton(
                    text = strings.shareBtn,
                    onClick = {
                        val msg = strings.shareMessage(
                            state.prefs.playerName,
                            score,
                            total,
                            pct,
                            state.selectedDifficulty.key.uppercase(),
                        )
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, msg)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, strings.shareBtn))
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "share_score_button",
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlineActionButton(
                    text = strings.playAgainBtn,
                    onClick = onPlayAgain,
                    modifier = Modifier.weight(1f),
                    testTag = "play_again_button",
                )
                OutlineActionButton(
                    text = strings.backSetupBtn,
                    onClick = onBackSetup,
                    modifier = Modifier.weight(1f),
                    testTag = "back_setup_button",
                )
            }

            Spacer(Modifier.height(8.dp))
            SectionHeaderLabel(
                text = strings.reviewLabel,
                modifier = Modifier.fillMaxWidth(),
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.records.forEachIndexed { idx, record ->
                    ReviewAccordionItem(
                        index = idx + 1,
                        record = record,
                        strings = strings,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewAccordionItem(
    index: Int,
    record: AnswerRecord,
    strings: LocalizedStrings,
) {
    val colors = AlphaSortThemeTokens.colors
    var expanded by remember { mutableStateOf(!record.isCorrect) }
    var selectedRow by remember { mutableIntStateOf(0) }
    val analysis = remember(record) {
        AlphabetCoachEngine.analyze(
            originalWords = record.question.originalWords,
            correctOrder = record.question.correctOrder,
            userOrder = record.userOrder,
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.card,
        border = BorderStroke(1.dp, if (record.isCorrect) colors.border else colors.badBorder),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (record.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = if (record.isCorrect) colors.ok else colors.bad,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Q$index: ${record.question.originalWords.joinToString(", ")}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = colors.muted,
                    modifier = Modifier.size(20.dp),
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(bottom = 8.dp))
                    if (!record.isCorrect) {
                        Text(
                            text = "${strings.reviewYourAnswer} ${record.userOrder.joinToString(", ")}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.badText,
                        )
                        Spacer(Modifier.height(2.dp))
                    }
                    Text(
                        text = "${strings.reviewCorrectAnswer} ${record.question.correctOrder.joinToString(", ")}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.okText,
                    )
                    Spacer(Modifier.height(8.dp))
                    ExplanationTableCard(
                        analysis = analysis,
                        selectedRowIndex = selectedRow,
                        strings = strings,
                        onRowClick = { selectedRow = it },
                        showExamTip = false,
                    )
                }
            }
        }
    }
}
