package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLang
import com.example.data.LocalizedStrings
import com.example.ui.components.AlphaCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.OutlineActionButton
import com.example.ui.components.SectionHeaderLabel
import com.example.ui.theme.AlphaSortThemeTokens
import com.example.ui.theme.OutfitFontFamily

@Composable
fun IntroScreen(
    slideIndex: Int,
    selectedLang: AppLang,
    initialName: String,
    initialSkipNext: Boolean,
    strings: LocalizedStrings,
    onLangSelect: (AppLang) -> Unit,
    onSlideChange: (Int) -> Unit,
    onSkip: () -> Unit,
    onFinish: (playerName: String, skipNext: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AlphaSortThemeTokens.colors
    var playerName by remember(initialName) { mutableStateOf(initialName) }
    var skipNext by remember(initialSkipNext) { mutableStateOf(initialSkipNext) }

    AlphaCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Dots + Skip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(3) { idx ->
                        val active = idx == slideIndex
                        val w by animateDpAsState(targetValue = if (active) 22.dp else 8.dp, label = "dot_width")
                        Box(
                            modifier = Modifier
                                .size(width = w, height = 8.dp)
                                .clip(CircleShape)
                                .background(if (active) colors.primary else colors.borderStrong),
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onSkip)
                        .testTag("intro_skip_button"),
                    shape = CircleShape,
                    color = colors.subtleSurface,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Text(
                        text = strings.skip,
                        color = colors.muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }

            AnimatedContent(
                targetState = slideIndex,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "intro_slide_transition",
            ) { idx ->
                when (idx) {
                    0 -> IntroSlideLogo(
                        selectedLang = selectedLang,
                        strings = strings,
                        onLangSelect = onLangSelect,
                        onNext = { onSlideChange(1) },
                    )
                    1 -> IntroSlideExamPaper(
                        strings = strings,
                        onBack = { onSlideChange(0) },
                        onNext = { onSlideChange(2) },
                    )
                    else -> IntroSlideModes(
                        strings = strings,
                        playerName = playerName,
                        skipNext = skipNext,
                        onNameChange = { playerName = it.take(24) },
                        onSkipNextChange = { skipNext = it },
                        onBack = { onSlideChange(1) },
                        onStart = { onFinish(playerName, skipNext) },
                    )
                }
            }
        }
    }
}

@Composable
private fun IntroSlideLogo(
    selectedLang: AppLang,
    strings: LocalizedStrings,
    onLangSelect: (AppLang) -> Unit,
    onNext: () -> Unit,
) {
    val colors = AlphaSortThemeTokens.colors

    // Animated sorting tiles A B C D
    val transition = rememberInfiniteTransition(label = "tiles_sort")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2000,
                easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f),
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sort_progress",
    )
    // Dwell gently at sorted & scrambled ends
    val t = ((progress - 0.18f) / 0.64f).coerceIn(0f, 1f)
    val inv = 1f - t

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        listOf(colors.logoGradientStart, colors.logoGradientEnd),
                    ),
                )
                .border(1.5.dp, colors.primaryBorder, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(60.dp),
                ) {
                    val tiles = listOf(
                        Triple("A", colors.primary, Triple(116f, -6f, 6f)),
                        Triple("B", colors.indigo, Triple(-58f, 6f, -5f)),
                        Triple("C", colors.cyan, Triple(58f, -4f, 5f)),
                        Triple("D", colors.ok, Triple(-116f, 6f, -6f)),
                    )
                    tiles.forEach { (letter, bg, transform) ->
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    translationX = transform.first * inv * density
                                    translationY = transform.second * inv * density
                                    rotationZ = transform.third * inv
                                }
                                .size(48.dp)
                                .shadow(6.dp, RoundedCornerShape(12.dp), ambientColor = bg, spotColor = bg)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = letter,
                                color = Color.White,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "AlphaSort",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    color = colors.primaryText,
                    letterSpacing = (-0.5).sp,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = strings.s0Sub,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = colors.ink.copy(alpha = 0.78f),
                    ),
                    textAlign = TextAlign.Center,
                )
            }
        }

        SectionHeaderLabel(text = strings.s0LangLabel)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppLang.entries.forEach { lang ->
                val selected = lang == selectedLang
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onLangSelect(lang) }
                        .testTag("intro_lang_${lang.code}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.primarySoft else colors.card,
                    border = BorderStroke(
                        width = 2.dp,
                        color = if (selected) colors.primary else colors.border,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = lang.cardTitle,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = if (selected) colors.primaryDark else colors.ink,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = lang.cardSubtitle,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.muted,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        GradientActionButton(
            text = strings.s0Next,
            onClick = onNext,
            testTag = "intro_s0_next",
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IntroSlideExamPaper(
    strings: LocalizedStrings,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val colors = AlphaSortThemeTokens.colors

    Column {
        Text(
            text = strings.s1Title,
            style = MaterialTheme.typography.headlineSmall.copy(color = colors.ink),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = strings.s1Desc,
            style = MaterialTheme.typography.bodyMedium.copy(color = colors.muted),
        )
        Spacer(Modifier.height(10.dp))

        // Amber SSC Board Exam Paper Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = colors.amberPaper,
            border = BorderStroke(1.5.dp, colors.amberBorder),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.s1PaperHead,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = colors.amberText,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = CircleShape,
                        color = colors.amber,
                    ) {
                        Text(
                            text = strings.s1Marks,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                }

                // Dashed amber divider
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .height(1.5.dp),
                ) {
                    drawLine(
                        color = colors.amber,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                    )
                }

                Text(
                    text = strings.s1PaperBody,
                    fontSize = 13.sp,
                    color = colors.ink,
                    lineHeight = 19.sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) {
                            append("Q.1 (A)(2) — ")
                        }
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append("Humanity, humble, kinder, honour")
                        }
                        append("\n")
                        withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) {
                            append("${strings.s1SampleAnswerLabel} ")
                        }
                        append("honour, Humanity, humble, kinder")
                    },
                    fontSize = 12.sp,
                    color = colors.amberSubText,
                    lineHeight = 18.sp,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            strings.s1Rules.forEach { rule ->
                Surface(
                    shape = CircleShape,
                    color = colors.primarySoft,
                    border = BorderStroke(1.dp, colors.primaryBorder),
                ) {
                    Text(
                        text = rule,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primaryDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlineActionButton(
                text = strings.back,
                onClick = onBack,
                modifier = Modifier.weight(1f),
                testTag = "intro_s1_back",
            )
            GradientActionButton(
                text = strings.s0Next,
                onClick = onNext,
                modifier = Modifier.weight(1.3f),
                testTag = "intro_s1_next",
            )
        }
    }
}

@Composable
private fun IntroSlideModes(
    strings: LocalizedStrings,
    playerName: String,
    skipNext: Boolean,
    onNameChange: (String) -> Unit,
    onSkipNextChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onStart: () -> Unit,
) {
    val colors = AlphaSortThemeTokens.colors

    Column {
        Text(
            text = strings.s2Title,
            style = MaterialTheme.typography.headlineSmall.copy(color = colors.ink),
        )
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ModePreviewBox(
                icon = Icons.Rounded.TouchApp,
                title = strings.s2M1Title,
                desc = strings.s2M1Desc,
                modifier = Modifier.weight(1f),
            )
            ModePreviewBox(
                icon = Icons.Rounded.Quiz,
                title = strings.s2M2Title,
                desc = strings.s2M2Desc,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = strings.s2NameLabel,
            style = MaterialTheme.typography.labelMedium.copy(
                color = colors.muted,
                fontWeight = FontWeight.ExtraBold,
            ),
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = playerName,
            onValueChange = onNameChange,
            placeholder = { Text(strings.s2NamePlaceholder, color = colors.muted) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.border,
                focusedTextColor = colors.ink,
                unfocusedTextColor = colors.ink,
                focusedContainerColor = colors.card,
                unfocusedContainerColor = colors.card,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("player_name_input"),
        )

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { onSkipNextChange(!skipNext) }
                .padding(end = 6.dp)
                .testTag("skip_intro_checkbox_row"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = skipNext,
                onCheckedChange = onSkipNextChange,
                colors = CheckboxDefaults.colors(checkedColor = colors.primary),
            )
            Text(
                text = strings.s2SkipLabel,
                style = MaterialTheme.typography.bodyMedium.copy(color = colors.muted),
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlineActionButton(
                text = strings.back,
                onClick = onBack,
                modifier = Modifier.weight(1f),
                testTag = "intro_s2_back",
            )
            GradientActionButton(
                text = strings.s2Start,
                onClick = onStart,
                isSuccess = true,
                modifier = Modifier.weight(1.4f),
                testTag = "intro_s2_start",
            )
        }
    }
}

@Composable
private fun ModePreviewBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    modifier: Modifier = Modifier,
) {
    val colors = AlphaSortThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colors.subtleSurface,
        border = BorderStroke(1.5.dp, colors.border),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = colors.primaryDark,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = desc,
                fontSize = 12.sp,
                color = colors.muted,
                lineHeight = 16.sp,
            )
        }
    }
}
