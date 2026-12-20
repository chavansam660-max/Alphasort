package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalizedStrings
import com.example.data.PairReason
import com.example.data.QuestionAnalysis
import com.example.ui.theme.AlphaSortThemeTokens
import com.example.ui.theme.OutfitFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MistakeCoachBox(
    analysis: QuestionAnalysis,
    strings: LocalizedStrings,
    modifier: Modifier = Modifier,
) {
    val colors = AlphaSortThemeTokens.colors
    val mistake = analysis.mistake ?: return

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.coachSoft,
        border = BorderStroke(1.5.dp, colors.coachBorder),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Psychology,
                    contentDescription = null,
                    tint = colors.amberText,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = strings.coachTitle,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = colors.ink,
                )
            }
            Spacer(Modifier.height(8.dp))

            // Primary mismatch chip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = colors.badChip,
                border = BorderStroke(1.dp, colors.badBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = colors.badText,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(15.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.mistakeSummaryPrefix(
                            mistake.mismatchIndex + 1,
                            mistake.userWord,
                            mistake.correctWord,
                        ),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.badText,
                        lineHeight = 17.sp,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            val detailText = when {
                mistake.isCapitalTrap && mistake.diffIndex == 0 ->
                    strings.mistakeCapitalDetail(mistake.correctWord, mistake.userWord)
                mistake.isPrefixMistake ->
                    strings.mistakePrefixDetail(mistake.correctWord, mistake.userWord)
                mistake.okChar != null && mistake.badChar != null ->
                    strings.mistakeLetterDetail(
                        mistake.diffIndex,
                        mistake.correctWord,
                        mistake.okChar,
                        mistake.userWord,
                        mistake.badChar,
                    )
                else -> strings.stepIntro
            }

            Text(
                text = detailText,
                fontSize = 12.sp,
                color = colors.ink,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Medium,
            )

            // A–Z strip when two distinct letters are compared
            if (mistake.okChar != null && mistake.badChar != null && mistake.okChar != mistake.badChar) {
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    for (ch in 'a'..'z') {
                        val isOk = ch == mistake.okChar
                        val isBad = ch == mistake.badChar
                        val bg = when {
                            isOk -> colors.ok
                            isBad -> colors.bad
                            else -> colors.card
                        }
                        val fg = if (isOk || isBad) Color.White else colors.muted
                        val borderCol = when {
                            isOk -> colors.ok
                            isBad -> colors.bad
                            else -> colors.border
                        }
                        Box(
                            modifier = Modifier
                                .size(width = 18.dp, height = 22.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(bg)
                                .border(1.dp, borderCol, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = ch.uppercaseChar().toString(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = fg,
                            )
                        }
                    }
                }
            }

            // Extra trap hints
            if (analysis.hasCapitalTrap) {
                Spacer(Modifier.height(6.dp))
                TrapNote(text = strings.alertCapitalTrap)
            }
            if (analysis.hasPrefixTrap) {
                Spacer(Modifier.height(6.dp))
                TrapNote(text = strings.alertPrefixTrap)
            }
            if (analysis.hasSilentLeadTrap) {
                Spacer(Modifier.height(6.dp))
                TrapNote(text = strings.alertSilentTrap)
            }
        }
    }
}

@Composable
private fun TrapNote(text: String) {
    val colors = AlphaSortThemeTokens.colors
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = Icons.Rounded.Lightbulb,
            contentDescription = null,
            tint = colors.amber,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(14.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colors.amberText,
            lineHeight = 15.sp,
        )
    }
}

@Composable
fun ExplanationTableCard(
    analysis: QuestionAnalysis,
    selectedRowIndex: Int,
    strings: LocalizedStrings,
    onRowClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showExamTip: Boolean = true,
) {
    val colors = AlphaSortThemeTokens.colors
    val safeSelected = selectedRowIndex.coerceIn(0, (analysis.rows.size - 1).coerceAtLeast(0))
    val activeRow = analysis.rows.getOrNull(safeSelected)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.subtleSurface,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = strings.explainTitle,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = colors.ink,
                )
            }
            Spacer(Modifier.height(8.dp))

            // Horizontal scroll comparison table
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.card,
                border = BorderStroke(1.dp, colors.border),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    // Header row
                    Row(
                        modifier = Modifier
                            .background(colors.chipSurface)
                            .padding(vertical = 7.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.tableHeaderRank,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(30.dp),
                        )
                        Text(
                            text = strings.tableHeaderWord,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.muted,
                            modifier = Modifier.width(88.dp),
                        )
                        for (c in 0 until analysis.maxShownLetters) {
                            Text(
                                text = "${c + 1}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.muted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(26.dp),
                            )
                        }
                        Text(
                            text = strings.tableHeaderReason,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(72.dp),
                        )
                    }
                    HorizontalDivider(color = colors.border)

                    // Data rows
                    analysis.rows.forEachIndexed { rIdx, row ->
                        val isActive = rIdx == safeSelected
                        val prevWord = if (rIdx > 0) analysis.rows[rIdx - 1].word else null
                        val reasonLabel = when (row.reasonCode) {
                            PairReason.FIRST_WORD -> strings.reasonFirst
                            PairReason.PREFIX_SHORTER -> strings.reasonPrefixShort(prevWord ?: "")
                            PairReason.LETTER_DIFF -> {
                                val prevCh = prevWord?.lowercase()?.getOrNull(row.decisiveIndex) ?: '?'
                                val curCh = row.word.lowercase().getOrNull(row.decisiveIndex) ?: '?'
                                strings.reasonLetter(row.decisiveIndex, curCh, prevCh)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .background(if (isActive) colors.primarySoft else colors.card)
                                .clickable { onRowClick(rIdx) }
                                .padding(vertical = 7.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier.width(30.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(colors.primary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${row.rank}",
                                        fontSize = 11.sp,
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                    )
                                }
                            }
                            Text(
                                text = row.word,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(88.dp),
                            )
                            for (c in 0 until analysis.maxShownLetters) {
                                val ch = row.letters.getOrNull(c)
                                val isDecisive = c == row.decisiveIndex
                                Box(
                                    modifier = Modifier
                                        .width(26.dp)
                                        .padding(horizontal = 1.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (isDecisive) colors.amberSoft else Color.Transparent)
                                        .let {
                                            if (isDecisive) {
                                                it.border(1.5.dp, colors.amber, RoundedCornerShape(5.dp))
                                            } else {
                                                it
                                            }
                                        }
                                        .padding(vertical = 3.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = ch?.toString() ?: "—",
                                        fontSize = 12.sp,
                                        fontWeight = if (isDecisive) FontWeight.Black else FontWeight.Medium,
                                        color = if (isDecisive) colors.amberText else colors.muted,
                                    )
                                }
                            }
                            Text(
                                text = reasonLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (row.reasonCode == PairReason.PREFIX_SHORTER) colors.amberText else colors.primaryDark,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.width(72.dp),
                            )
                        }
                        if (rIdx < analysis.rows.lastIndex) {
                            HorizontalDivider(color = colors.border.copy(alpha = 0.7f))
                        }
                    }
                }
            }

            // Focused row note
            if (activeRow != null) {
                Spacer(Modifier.height(8.dp))
                val note = when (activeRow.reasonCode) {
                    PairReason.FIRST_WORD ->
                        strings.rowFocusFirst(activeRow.word, activeRow.comparedWith ?: "")
                    PairReason.PREFIX_SHORTER ->
                        strings.rowFocusPrefix(activeRow.comparedWith ?: "", activeRow.word)
                    PairReason.LETTER_DIFF ->
                        strings.rowFocusNote(
                            activeRow.rank,
                            activeRow.word,
                            activeRow.decisiveIndex,
                            activeRow.word.lowercase().getOrNull(activeRow.decisiveIndex)?.toString() ?: "",
                        )
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = colors.primarySoft,
                    border = BorderStroke(1.dp, colors.primaryBorder),
                ) {
                    Text(
                        text = note,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primaryText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }

            // Step bullets
            Spacer(Modifier.height(8.dp))
            Text(
                text = "• ${strings.stepIntro}",
                fontSize = 12.sp,
                color = colors.ink,
                lineHeight = 17.sp,
            )
            if (analysis.hasCapitalTrap) {
                Text(
                    text = "• ${strings.stepCapitalRule}",
                    fontSize = 12.sp,
                    color = colors.ink,
                    lineHeight = 17.sp,
                )
            }
            if (analysis.hasPrefixTrap) {
                Text(
                    text = "• ${strings.stepPrefixRule}",
                    fontSize = 12.sp,
                    color = colors.ink,
                    lineHeight = 17.sp,
                )
            }

            if (showExamTip) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = colors.okSoft,
                    border = BorderStroke(1.dp, colors.okBorder),
                ) {
                    Text(
                        text = strings.examTip,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.okText,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}
