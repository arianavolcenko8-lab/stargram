package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.CharacterAvatarStyle
import com.example.data.JjkUniverseData
import com.example.ui.theme.HollowViolet
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SixEyesCyan

@Composable
fun CharacterAvatar(
    characterId: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    showStoryRing: Boolean = false,
    storyViewed: Boolean = false,
    showOnlineDot: Boolean = false
) {
    val character = JjkUniverseData.getCharacter(characterId)
    val style = character?.avatarStyle ?: CharacterAvatarStyle.USER
    val accent = character?.accentColor ?: SixEyesCyan
    val secondary = character?.secondaryColor ?: HollowViolet

    val ringBrush = if (storyViewed) {
        Brush.linearGradient(listOf(ObsidianBorder, Color(0xFF3A3F5F)))
    } else {
        Brush.sweepGradient(listOf(accent, secondary, SixEyesCyan, accent))
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        val ringPadding = if (showStoryRing) 3.dp else 0.dp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (showStoryRing) {
                        Modifier
                            .border(width = 2.2.dp, brush = ringBrush, shape = CircleShape)
                            .padding(ringPadding)
                            .border(width = 1.5.dp, color = ObsidianDeep, shape = CircleShape)
                            .padding(1.5.dp)
                    } else {
                        Modifier.border(
                            width = 1.dp,
                            color = accent.copy(alpha = 0.55f),
                            shape = CircleShape
                        )
                    }
                )
                .clip(CircleShape)
                .background(ObsidianDeep)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCharacterEmblem(style, accent, secondary)
            }
        }

        if (showOnlineDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size * 0.25f).coerceIn(9.dp, 14.dp))
                    .clip(CircleShape)
                    .background(ObsidianDeep)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF22C55E))
            )
        }
    }
}

@Composable
fun GroupStackedAvatar(
    memberIds: List<String>,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val displayed = memberIds.take(3)
    Box(modifier = modifier.size(size)) {
        if (displayed.size >= 2) {
            CharacterAvatar(
                characterId = displayed[1],
                size = size * 0.68f,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 1.dp, y = (-1).dp)
            )
        }
        if (displayed.size >= 3) {
            CharacterAvatar(
                characterId = displayed[2],
                size = size * 0.54f,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
            )
        }
        if (displayed.isNotEmpty()) {
            CharacterAvatar(
                characterId = displayed[0],
                size = size * 0.72f,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-1).dp, y = 1.dp)
            )
        }
    }
}

private fun DrawScope.drawCharacterEmblem(
    style: CharacterAvatarStyle,
    accent: Color,
    secondary: Color
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    // Background cursed aura gradient
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                accent.copy(alpha = 0.42f),
                secondary.copy(alpha = 0.26f),
                Color(0xFF0A0B14)
            ),
            center = Offset(cx, cy * 0.85f),
            radius = w * 0.75f
        )
    )

    when (style) {
        CharacterAvatarStyle.GOJO -> {
            // Spiky white hair silhouette + black blindfold + glowing Six Eyes shimmer
            val hairPath = Path().apply {
                moveTo(w * 0.18f, h * 0.56f)
                lineTo(w * 0.14f, h * 0.32f)
                lineTo(w * 0.28f, h * 0.36f)
                lineTo(w * 0.34f, h * 0.14f)
                lineTo(w * 0.47f, h * 0.26f)
                lineTo(w * 0.58f, h * 0.11f)
                lineTo(w * 0.67f, h * 0.28f)
                lineTo(w * 0.84f, h * 0.22f)
                lineTo(w * 0.82f, h * 0.54f)
                close()
            }
            drawPath(hairPath, color = Color(0xFFF1F5F9))
            // Face & high collar
            drawCircle(color = Color(0xFFFDE6D8), radius = w * 0.26f, center = Offset(cx, h * 0.58f))
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(w * 0.22f, h * 0.74f),
                size = Size(w * 0.56f, h * 0.32f),
                cornerRadius = CornerRadius(w * 0.15f)
            )
            // Iconic black blindfold with glowing Six Eyes spark peeking through
            drawRoundRect(
                color = Color(0xFF090910),
                topLeft = Offset(w * 0.18f, h * 0.44f),
                size = Size(w * 0.64f, h * 0.18f),
                cornerRadius = CornerRadius(w * 0.06f)
            )
            drawCircle(color = Color(0xFF38BDF8), radius = w * 0.055f, center = Offset(w * 0.39f, h * 0.53f))
            drawCircle(color = Color(0xFFE0F2FE), radius = w * 0.024f, center = Offset(w * 0.39f, h * 0.53f))
            drawCircle(color = Color(0xFF38BDF8), radius = w * 0.055f, center = Offset(w * 0.61f, h * 0.53f))
            drawCircle(color = Color(0xFFE0F2FE), radius = w * 0.024f, center = Offset(w * 0.61f, h * 0.53f))
        }

        CharacterAvatarStyle.GETO -> {
            // Top bun + sleek dark hair + golden kasaya collar + violet curse orb
            drawCircle(color = Color(0xFF11111B), radius = w * 0.12f, center = Offset(cx, h * 0.20f))
            drawCircle(color = Color(0xFF11111B), radius = w * 0.30f, center = Offset(cx, h * 0.48f))
            drawCircle(color = Color(0xFFF7DEC8), radius = w * 0.24f, center = Offset(cx, h * 0.56f))
            // Forehead bang strand
            val bang = Path().apply {
                moveTo(w * 0.44f, h * 0.26f)
                quadraticTo(w * 0.30f, h * 0.44f, w * 0.38f, h * 0.58f)
                quadraticTo(w * 0.45f, h * 0.45f, w * 0.52f, h * 0.28f)
                close()
            }
            drawPath(bang, color = Color(0xFF11111B))
            // Calm narrow eyes
            drawLine(Color(0xFF1E1B4B), Offset(w * 0.36f, h * 0.55f), Offset(w * 0.45f, h * 0.55f), strokeWidth = w * 0.035f, cap = StrokeCap.Round)
            drawLine(Color(0xFF1E1B4B), Offset(w * 0.55f, h * 0.55f), Offset(w * 0.64f, h * 0.55f), strokeWidth = w * 0.035f, cap = StrokeCap.Round)
            // Robe + gold sash
            drawRoundRect(Color(0xFF181826), Offset(w * 0.20f, h * 0.74f), Size(w * 0.60f, h * 0.32f), CornerRadius(w * 0.16f))
            drawLine(Color(0xFFF59E0B), Offset(w * 0.26f, h * 0.78f), Offset(w * 0.74f, h * 0.94f), strokeWidth = w * 0.07f)
            // Floating purple curse orb
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFD8B4FE), Color(0xFF581C87))),
                radius = w * 0.09f,
                center = Offset(w * 0.80f, h * 0.32f)
            )
        }

        CharacterAvatarStyle.SHOKO -> {
            // Soft brown bob + lab coat + emerald RCT glow cross
            drawCircle(color = Color(0xFF3E2723), radius = w * 0.31f, center = Offset(cx, h * 0.50f))
            drawCircle(color = Color(0xFFFBE5D6), radius = w * 0.23f, center = Offset(cx, h * 0.55f))
            // Tired serene eyes + beauty mark
            drawLine(Color(0xFF3E2723), Offset(w * 0.37f, h * 0.54f), Offset(w * 0.45f, h * 0.54f), strokeWidth = w * 0.035f, cap = StrokeCap.Round)
            drawLine(Color(0xFF3E2723), Offset(w * 0.55f, h * 0.54f), Offset(w * 0.63f, h * 0.54f), strokeWidth = w * 0.035f, cap = StrokeCap.Round)
            drawCircle(color = Color(0xFF4E342E), radius = w * 0.018f, center = Offset(w * 0.60f, h * 0.60f))
            // White medical coat
            drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.20f, h * 0.74f), Size(w * 0.60f, h * 0.30f), CornerRadius(w * 0.14f))
            // Emerald RCT sparkle cross
            drawLine(Color(0xFF34D399), Offset(w * 0.78f, h * 0.24f), Offset(w * 0.78f, h * 0.40f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
            drawLine(Color(0xFF34D399), Offset(w * 0.70f, h * 0.32f), Offset(w * 0.86f, h * 0.32f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
        }

        CharacterAvatarStyle.NANAMI -> {
            // Sleek blonde hair + green-tinted rimless glasses + dotted yellow tie
            drawCircle(color = Color(0xFFEAB308), radius = w * 0.29f, center = Offset(cx, h * 0.45f))
            drawCircle(color = Color(0xFFF6D8BF), radius = w * 0.24f, center = Offset(cx, h * 0.56f))
            // Blonde side-part bangs
            val bangs = Path().apply {
                moveTo(w * 0.22f, h * 0.42f)
                quadraticTo(w * 0.48f, h * 0.32f, w * 0.76f, h * 0.46f)
                lineTo(w * 0.74f, h * 0.28f)
                lineTo(w * 0.26f, h * 0.26f)
                close()
            }
            drawPath(bangs, color = Color(0xFFFACC15))
            // Iconic green-tinted spectacles
            drawCircle(color = Color(0xFF10B981).copy(alpha = 0.78f), radius = w * 0.085f, center = Offset(w * 0.39f, h * 0.54f))
            drawCircle(color = Color(0xFF10B981).copy(alpha = 0.78f), radius = w * 0.085f, center = Offset(w * 0.61f, h * 0.54f))
            drawLine(Color(0xFF94A3B8), Offset(w * 0.47f, h * 0.54f), Offset(w * 0.53f, h * 0.54f), strokeWidth = w * 0.025f)
            // Suit + yellow dotted tie
            drawRoundRect(Color(0xFF334155), Offset(w * 0.20f, h * 0.75f), Size(w * 0.60f, h * 0.30f), CornerRadius(w * 0.14f))
            drawLine(Color(0xFFFACC15), Offset(cx, h * 0.76f), Offset(cx, h * 0.98f), strokeWidth = w * 0.08f)
        }

        CharacterAvatarStyle.NOBARA -> {
            // Auburn stylish bob + crimson rose accent + confident eyes
            drawCircle(color = Color(0xFFB45309), radius = w * 0.31f, center = Offset(cx, h * 0.49f))
            drawCircle(color = Color(0xFFFDE4D4), radius = w * 0.23f, center = Offset(cx, h * 0.56f))
            // Side bangs
            drawArc(
                color = Color(0xFFC2410C),
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = true,
                topLeft = Offset(w * 0.22f, h * 0.22f),
                size = Size(w * 0.56f, h * 0.40f)
            )
            // Confident orange-brown eyes
            drawCircle(color = Color(0xFF9A3412), radius = w * 0.038f, center = Offset(w * 0.40f, h * 0.55f))
            drawCircle(color = Color(0xFF9A3412), radius = w * 0.038f, center = Offset(w * 0.60f, h * 0.55f))
            // Dark uniform
            drawRoundRect(Color(0xFF1E1B4B), Offset(w * 0.21f, h * 0.74f), Size(w * 0.58f, h * 0.30f), CornerRadius(w * 0.15f))
            // Crimson rose emblem
            drawCircle(color = Color(0xFFF43F5E), radius = w * 0.09f, center = Offset(w * 0.77f, h * 0.31f))
            drawCircle(color = Color(0xFFFFE4E6), radius = w * 0.032f, center = Offset(w * 0.77f, h * 0.31f))
        }

        CharacterAvatarStyle.MEGUMI -> {
            // Iconic spiky midnight-blue hair + green-blue focused eyes + shadow ring
            val spikes = Path().apply {
                moveTo(w * 0.14f, h * 0.56f)
                lineTo(w * 0.08f, h * 0.34f)
                lineTo(w * 0.24f, h * 0.32f)
                lineTo(w * 0.26f, h * 0.12f)
                lineTo(w * 0.46f, h * 0.24f)
                lineTo(w * 0.60f, h * 0.10f)
                lineTo(w * 0.72f, h * 0.28f)
                lineTo(w * 0.90f, h * 0.26f)
                lineTo(w * 0.84f, h * 0.56f)
                close()
            }
            drawPath(spikes, color = Color(0xFF0F172A))
            drawCircle(color = Color(0xFFF6E0D2), radius = w * 0.23f, center = Offset(cx, h * 0.57f))
            drawCircle(color = Color(0xFF0284C7), radius = w * 0.038f, center = Offset(w * 0.40f, h * 0.56f))
            drawCircle(color = Color(0xFF0284C7), radius = w * 0.038f, center = Offset(w * 0.60f, h * 0.56f))
            drawRoundRect(Color(0xFF172554), Offset(w * 0.21f, h * 0.75f), Size(w * 0.58f, h * 0.30f), CornerRadius(w * 0.14f))
            // Shadow crescent sigil
            drawCircle(
                color = Color(0xFF6366F1),
                radius = w * 0.075f,
                center = Offset(w * 0.80f, h * 0.74f),
                style = Stroke(width = w * 0.03f)
            )
        }

        CharacterAvatarStyle.YUJI -> {
            // Coral-pink spiky hair + red hoodie collar + warm bright grin
            val hair = Path().apply {
                moveTo(w * 0.18f, h * 0.52f)
                lineTo(w * 0.16f, h * 0.30f)
                lineTo(w * 0.30f, h * 0.20f)
                lineTo(w * 0.48f, h * 0.14f)
                lineTo(w * 0.68f, h * 0.18f)
                lineTo(w * 0.84f, h * 0.32f)
                lineTo(w * 0.80f, h * 0.52f)
                close()
            }
            drawPath(hair, color = Color(0xFFFB7185))
            drawCircle(color = Color(0xFFFBE0CE), radius = w * 0.24f, center = Offset(cx, h * 0.56f))
            // Energetic amber eyes
            drawCircle(color = Color(0xFF92400E), radius = w * 0.04f, center = Offset(w * 0.40f, h * 0.54f))
            drawCircle(color = Color(0xFF92400E), radius = w * 0.04f, center = Offset(w * 0.60f, h * 0.54f))
            // Bright smile arc
            drawArc(
                color = Color(0xFF7C2D12),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.40f, h * 0.58f),
                size = Size(w * 0.20f, h * 0.11f),
                style = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
            )
            // Iconic red hoodie + dark uniform
            drawRoundRect(Color(0xFFE11D48), Offset(w * 0.20f, h * 0.73f), Size(w * 0.60f, h * 0.30f), CornerRadius(w * 0.16f))
        }

        CharacterAvatarStyle.USER -> {
            // Sleek StarGram 4-point glowing sorcerer crest
            val star = Path().apply {
                moveTo(cx, h * 0.18f)
                lineTo(cx + w * 0.08f, cy - h * 0.08f)
                lineTo(w * 0.82f, cy)
                lineTo(cx + w * 0.08f, cy + h * 0.08f)
                lineTo(cx, h * 0.82f)
                lineTo(cx - w * 0.08f, cy + h * 0.08f)
                lineTo(w * 0.18f, cy)
                lineTo(cx - w * 0.08f, cy - h * 0.08f)
                close()
            }
            drawPath(
                path = star,
                brush = Brush.linearGradient(listOf(SixEyesCyan, HollowViolet))
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = w * 0.07f,
                center = Offset(cx, cy)
            )
        }
    }
}
