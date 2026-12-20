package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core AlphaSort Brand Colors
val BrandBlue = Color(0xFF2563EB)
val BrandBlueDark = Color(0xFF1D4ED8)
val BrandNavy = Color(0xFF1E3A8A)
val BrandIndigo = Color(0xFF4F46E5)
val BrandCyan = Color(0xFF0891B2)

// Neutrals (Light)
val BgLight = Color(0xFFF3F6FB)
val CardLight = Color(0xFFFFFFFF)
val SubtleSurfaceLight = Color(0xFFF8FAFC)
val ChipSurfaceLight = Color(0xFFF1F5F9)
val InkLight = Color(0xFF0F172A)
val MutedLight = Color(0xFF64748B)
val BorderLight = Color(0xFFE2E8F0)
val BorderStrongLight = Color(0xFFCBD5E1)

// Semantic Accents (Light)
val PrimarySoftLight = Color(0xFFEEF5FF)
val PrimaryBorderLight = Color(0xFFBFDBFE)
val PrimaryBorderStrongLight = Color(0xFF93C5FD)

val OkGreen = Color(0xFF16A34A)
val OkGreenDark = Color(0xFF15803D)
val OkGreenText = Color(0xFF166534)
val OkSoftLight = Color(0xFFF0FDF4)
val OkBorderLight = Color(0xFF86EFAC)

val BadRed = Color(0xFFDC2626)
val BadRedText = Color(0xFF991B1B)
val BadSoftLight = Color(0xFFFEF2F2)
val BadChipLight = Color(0xFFFEE2E2)
val BadBorderLight = Color(0xFFFCA5A5)

val AmberMain = Color(0xFFD97706)
val AmberText = Color(0xFF92400E)
val AmberSubText = Color(0xFF78350F)
val AmberSoftLight = Color(0xFFFEF3C7)
val AmberPaperLight = Color(0xFFFFFBEB)
val AmberBorderLight = Color(0xFFFCD34D)

val CoachSoftLight = Color(0xFFFFF7ED)
val CoachBorderLight = Color(0xFFFDBA74)

val PracticeSoftLight = Color(0xFFEDE9FE)
val PracticeBorderLight = Color(0xFFC4B5FD)
val PracticeTextLight = Color(0xFF5B21B6)

// Dark mode counterparts
val BgDark = Color(0xFF0B1220)
val CardDark = Color(0xFF131D31)
val SubtleSurfaceDark = Color(0xFF19243B)
val ChipSurfaceDark = Color(0xFF1E293B)
val InkDark = Color(0xFFF1F5F9)
val MutedDark = Color(0xFF94A3B8)
val BorderDark = Color(0xFF28354E)
val BorderStrongDark = Color(0xFF3A4B6C)

val PrimarySoftDark = Color(0xFF172B53)
val PrimaryBorderDark = Color(0xFF2C4E8E)

val OkSoftDark = Color(0xFF0E2A1A)
val OkBorderDark = Color(0xFF1F6E3D)
val OkTextDark = Color(0xFF86EFAC)

val BadSoftDark = Color(0xFF2F1418)
val BadChipDark = Color(0xFF3D191E)
val BadBorderDark = Color(0xFF923438)
val BadTextDark = Color(0xFFFCA5A5)

val AmberSoftDark = Color(0xFF2E220D)
val AmberPaperDark = Color(0xFF281F10)
val AmberBorderDark = Color(0xFF8A5A11)
val AmberTextDark = Color(0xFFFDE68A)

val CoachSoftDark = Color(0xFF2E1E12)
val CoachBorderDark = Color(0xFF9A5020)

val PracticeSoftDark = Color(0xFF231942)
val PracticeBorderDark = Color(0xFF5B3FA8)
val PracticeTextDark = Color(0xFFD8B4FE)

@Immutable
data class AlphaSortColors(
    val bg: Color,
    val card: Color,
    val subtleSurface: Color,
    val chipSurface: Color,
    val ink: Color,
    val muted: Color,
    val border: Color,
    val borderStrong: Color,
    val primary: Color,
    val primaryDark: Color,
    val primaryText: Color,
    val primarySoft: Color,
    val primaryBorder: Color,
    val primaryBorderStrong: Color,
    val ok: Color,
    val okDark: Color,
    val okText: Color,
    val okSoft: Color,
    val okBorder: Color,
    val bad: Color,
    val badText: Color,
    val badSoft: Color,
    val badChip: Color,
    val badBorder: Color,
    val amber: Color,
    val amberText: Color,
    val amberSubText: Color,
    val amberSoft: Color,
    val amberPaper: Color,
    val amberBorder: Color,
    val coachSoft: Color,
    val coachBorder: Color,
    val practiceSoft: Color,
    val practiceBorder: Color,
    val practiceText: Color,
    val indigo: Color,
    val cyan: Color,
    val logoGradientStart: Color,
    val logoGradientEnd: Color,
)

val LightAlphaSortColors = AlphaSortColors(
    bg = BgLight,
    card = CardLight,
    subtleSurface = SubtleSurfaceLight,
    chipSurface = ChipSurfaceLight,
    ink = InkLight,
    muted = MutedLight,
    border = BorderLight,
    borderStrong = BorderStrongLight,
    primary = BrandBlue,
    primaryDark = BrandBlueDark,
    primaryText = BrandNavy,
    primarySoft = PrimarySoftLight,
    primaryBorder = PrimaryBorderLight,
    primaryBorderStrong = PrimaryBorderStrongLight,
    ok = OkGreen,
    okDark = OkGreenDark,
    okText = OkGreenText,
    okSoft = OkSoftLight,
    okBorder = OkBorderLight,
    bad = BadRed,
    badText = BadRedText,
    badSoft = BadSoftLight,
    badChip = BadChipLight,
    badBorder = BadBorderLight,
    amber = AmberMain,
    amberText = AmberText,
    amberSubText = AmberSubText,
    amberSoft = AmberSoftLight,
    amberPaper = AmberPaperLight,
    amberBorder = AmberBorderLight,
    coachSoft = CoachSoftLight,
    coachBorder = CoachBorderLight,
    practiceSoft = PracticeSoftLight,
    practiceBorder = PracticeBorderLight,
    practiceText = PracticeTextLight,
    indigo = BrandIndigo,
    cyan = BrandCyan,
    logoGradientStart = Color(0xFFEFF6FF),
    logoGradientEnd = Color(0xFFE0E7FF),
)

val DarkAlphaSortColors = AlphaSortColors(
    bg = BgDark,
    card = CardDark,
    subtleSurface = SubtleSurfaceDark,
    chipSurface = ChipSurfaceDark,
    ink = InkDark,
    muted = MutedDark,
    border = BorderDark,
    borderStrong = BorderStrongDark,
    primary = Color(0xFF3B82F6),
    primaryDark = Color(0xFF2563EB),
    primaryText = Color(0xFFBFDBFE),
    primarySoft = PrimarySoftDark,
    primaryBorder = PrimaryBorderDark,
    primaryBorderStrong = Color(0xFF3B82F6),
    ok = Color(0xFF22C55E),
    okDark = Color(0xFF16A34A),
    okText = OkTextDark,
    okSoft = OkSoftDark,
    okBorder = OkBorderDark,
    bad = Color(0xFFEF4444),
    badText = BadTextDark,
    badSoft = BadSoftDark,
    badChip = BadChipDark,
    badBorder = BadBorderDark,
    amber = Color(0xFFF59E0B),
    amberText = AmberTextDark,
    amberSubText = Color(0xFFFCD34D),
    amberSoft = AmberSoftDark,
    amberPaper = AmberPaperDark,
    amberBorder = AmberBorderDark,
    coachSoft = CoachSoftDark,
    coachBorder = CoachBorderDark,
    practiceSoft = PracticeSoftDark,
    practiceBorder = PracticeBorderDark,
    practiceText = PracticeTextDark,
    indigo = Color(0xFF6366F1),
    cyan = Color(0xFF22D3EE),
    logoGradientStart = Color(0xFF162447),
    logoGradientEnd = Color(0xFF1F2250),
)

val LocalAlphaSortColors = staticCompositionLocalOf { LightAlphaSortColors }
