package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.VoiceAvatarStyle
import com.example.domain.model.VoiceCharacter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CartoonAvatar(
    voice: VoiceCharacter,
    size: Dp = 64.dp,
    isSpeaking: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_talk")
    val mouthPulse by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(220, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mouth"
    )
    val activeMouth = if (isSpeaking) mouthPulse else 0.2f

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        voice.accentColor.copy(alpha = 0.24f),
                        voice.secondaryColor.copy(alpha = 0.24f)
                    )
                )
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val minDim = minOf(w, h)

            when (voice.avatarStyle) {
                VoiceAvatarStyle.SPONGE -> {
                    // Golden cheerful square sponge character
                    val bodySize = minDim * 0.72f
                    val topLeft = Offset(cx - bodySize / 2f, cy - bodySize / 2f)
                    drawRoundRect(
                        color = Color(0xFFFFD60A),
                        topLeft = topLeft,
                        size = Size(bodySize, bodySize),
                        cornerRadius = CornerRadius(minDim * 0.14f, minDim * 0.14f)
                    )
                    drawRoundRect(
                        color = Color(0xFFE09F00),
                        topLeft = topLeft,
                        size = Size(bodySize, bodySize),
                        cornerRadius = CornerRadius(minDim * 0.14f, minDim * 0.14f),
                        style = Stroke(width = minDim * 0.04f)
                    )
                    // Sponge dimples
                    drawCircle(Color(0xFFD4A017), minDim * 0.045f, Offset(cx - bodySize * 0.3f, cy - bodySize * 0.28f))
                    drawCircle(Color(0xFFD4A017), minDim * 0.035f, Offset(cx + bodySize * 0.3f, cy + bodySize * 0.22f))
                    // Big expressive eyes
                    val eyeR = minDim * 0.115f
                    drawCircle(Color.White, eyeR, Offset(cx - minDim * 0.12f, cy - minDim * 0.06f))
                    drawCircle(Color.White, eyeR, Offset(cx + minDim * 0.12f, cy - minDim * 0.06f))
                    drawCircle(Color(0xFF0096C7), eyeR * 0.52f, Offset(cx - minDim * 0.12f, cy - minDim * 0.06f))
                    drawCircle(Color(0xFF0096C7), eyeR * 0.52f, Offset(cx + minDim * 0.12f, cy - minDim * 0.06f))
                    drawCircle(Color.Black, eyeR * 0.25f, Offset(cx - minDim * 0.12f, cy - minDim * 0.06f))
                    drawCircle(Color.Black, eyeR * 0.25f, Offset(cx + minDim * 0.12f, cy - minDim * 0.06f))
                    // Rosy cheeks & happy smile
                    drawCircle(Color(0xFFFF6B6B).copy(alpha = 0.7f), minDim * 0.055f, Offset(cx - minDim * 0.22f, cy + minDim * 0.08f))
                    drawCircle(Color(0xFFFF6B6B).copy(alpha = 0.7f), minDim * 0.055f, Offset(cx + minDim * 0.22f, cy + minDim * 0.08f))
                    drawArc(
                        color = Color(0xFF7A1C1C),
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = isSpeaking,
                        topLeft = Offset(cx - minDim * 0.15f, cy + minDim * 0.04f),
                        size = Size(minDim * 0.30f, minDim * (0.14f + 0.10f * activeMouth)),
                        style = if (isSpeaking) androidx.compose.ui.graphics.drawscope.Fill else Stroke(width = minDim * 0.045f, cap = StrokeCap.Round)
                    )
                }

                VoiceAvatarStyle.STAR -> {
                    // Coral-pink sea star buddy
                    val path = Path()
                    val outerR = minDim * 0.44f
                    val innerR = minDim * 0.23f
                    for (i in 0 until 10) {
                        val angle = -PI / 2.0 + i * PI / 5.0
                        val r = if (i % 2 == 0) outerR else innerR
                        val px = cx + (r * cos(angle)).toFloat()
                        val py = cy + (r * sin(angle)).toFloat()
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    path.close()
                    drawPath(path, color = Color(0xFFFF7597))
                    // Goofy eyes + thick brows
                    val eyeR = minDim * 0.085f
                    drawCircle(Color.White, eyeR, Offset(cx - minDim * 0.09f, cy - minDim * 0.03f))
                    drawCircle(Color.White, eyeR, Offset(cx + minDim * 0.09f, cy - minDim * 0.03f))
                    drawCircle(Color.Black, eyeR * 0.42f, Offset(cx - minDim * 0.08f, cy - minDim * 0.02f))
                    drawCircle(Color.Black, eyeR * 0.42f, Offset(cx + minDim * 0.08f, cy - minDim * 0.02f))
                    drawLine(
                        color = Color(0xFF2B2D42),
                        start = Offset(cx - minDim * 0.16f, cy - minDim * 0.15f),
                        end = Offset(cx - minDim * 0.04f, cy - minDim * 0.11f),
                        strokeWidth = minDim * 0.045f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF2B2D42),
                        start = Offset(cx + minDim * 0.16f, cy - minDim * 0.15f),
                        end = Offset(cx + minDim * 0.04f, cy - minDim * 0.11f),
                        strokeWidth = minDim * 0.045f,
                        cap = StrokeCap.Round
                    )
                    drawOval(
                        color = Color(0xFF6B0F2B),
                        topLeft = Offset(cx - minDim * 0.09f, cy + minDim * 0.09f),
                        size = Size(minDim * 0.18f, minDim * (0.08f + 0.08f * activeMouth))
                    )
                }

                VoiceAvatarStyle.CRAB -> {
                    // Red boss crab face with stalk eyes & big grin
                    drawCircle(Color(0xFFE63946), minDim * 0.34f, Offset(cx, cy + minDim * 0.06f))
                    // Eye stalks
                    drawLine(Color(0xFFE63946), Offset(cx - minDim * 0.11f, cy - minDim * 0.18f), Offset(cx - minDim * 0.13f, cy - minDim * 0.32f), minDim * 0.08f, StrokeCap.Round)
                    drawLine(Color(0xFFE63946), Offset(cx + minDim * 0.11f, cy - minDim * 0.18f), Offset(cx + minDim * 0.13f, cy - minDim * 0.32f), minDim * 0.08f, StrokeCap.Round)
                    drawCircle(Color.White, minDim * 0.085f, Offset(cx - minDim * 0.13f, cy - minDim * 0.33f))
                    drawCircle(Color.White, minDim * 0.085f, Offset(cx + minDim * 0.13f, cy - minDim * 0.33f))
                    drawCircle(Color.Black, minDim * 0.04f, Offset(cx - minDim * 0.13f, cy - minDim * 0.33f))
                    drawCircle(Color.Black, minDim * 0.04f, Offset(cx + minDim * 0.13f, cy - minDim * 0.33f))
                    // Big golden coin shine & grin
                    drawArc(
                        color = Color.White,
                        startAngle = 10f,
                        sweepAngle = 160f,
                        useCenter = true,
                        topLeft = Offset(cx - minDim * 0.20f, cy + minDim * 0.02f),
                        size = Size(minDim * 0.40f, minDim * (0.16f + 0.08f * activeMouth))
                    )
                }

                VoiceAvatarStyle.COMEDIAN -> {
                    // Egyptian comedian spotlight with expressive comic glasses & bow tie
                    drawCircle(Color(0xFFFF9F1C), minDim * 0.38f, Offset(cx, cy))
                    // Glasses frames
                    val glassR = minDim * 0.125f
                    drawCircle(Color.White, glassR, Offset(cx - minDim * 0.14f, cy - minDim * 0.05f))
                    drawCircle(Color.White, glassR, Offset(cx + minDim * 0.14f, cy - minDim * 0.05f))
                    drawCircle(Color(0xFF1D3557), glassR, Offset(cx - minDim * 0.14f, cy - minDim * 0.05f), style = Stroke(minDim * 0.045f))
                    drawCircle(Color(0xFF1D3557), glassR, Offset(cx + minDim * 0.14f, cy - minDim * 0.05f), style = Stroke(minDim * 0.045f))
                    drawLine(Color(0xFF1D3557), Offset(cx - minDim * 0.02f, cy - minDim * 0.05f), Offset(cx + minDim * 0.02f, cy - minDim * 0.05f), minDim * 0.045f)
                    drawCircle(Color.Black, minDim * 0.045f, Offset(cx - minDim * 0.13f, cy - minDim * 0.05f))
                    drawCircle(Color.Black, minDim * 0.045f, Offset(cx + minDim * 0.13f, cy - minDim * 0.05f))
                    // Big cheeky smile
                    drawArc(
                        color = Color(0xFF5A189A),
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = true,
                        topLeft = Offset(cx - minDim * 0.16f, cy + minDim * 0.07f),
                        size = Size(minDim * 0.32f, minDim * (0.15f + 0.10f * activeMouth))
                    )
                }

                VoiceAvatarStyle.PRANKSTER -> {
                    // Purple & neon-pink prankster badge with cool dark shades
                    drawCircle(Color(0xFF7B2CBF), minDim * 0.38f, Offset(cx, cy))
                    // Cool shades
                    drawRoundRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(cx - minDim * 0.28f, cy - minDim * 0.14f),
                        size = Size(minDim * 0.24f, minDim * 0.15f),
                        cornerRadius = CornerRadius(minDim * 0.05f, minDim * 0.05f)
                    )
                    drawRoundRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(cx + minDim * 0.04f, cy - minDim * 0.14f),
                        size = Size(minDim * 0.24f, minDim * 0.15f),
                        cornerRadius = CornerRadius(minDim * 0.05f, minDim * 0.05f)
                    )
                    drawLine(Color(0xFFFF006E), Offset(cx - minDim * 0.04f, cy - minDim * 0.07f), Offset(cx + minDim * 0.04f, cy - minDim * 0.07f), minDim * 0.04f)
                    // Mischievous smirk
                    drawArc(
                        color = Color(0xFFFFBE0B),
                        startAngle = 10f,
                        sweepAngle = 135f,
                        useCenter = false,
                        topLeft = Offset(cx - minDim * 0.14f, cy + minDim * 0.07f),
                        size = Size(minDim * 0.28f, minDim * (0.13f + 0.08f * activeMouth)),
                        style = Stroke(width = minDim * 0.05f, cap = StrokeCap.Round)
                    )
                }

                VoiceAvatarStyle.SQUID -> {
                    // Seafoam-teal grumpy face
                    drawOval(
                        color = Color(0xFF4EA8DE),
                        topLeft = Offset(cx - minDim * 0.30f, cy - minDim * 0.38f),
                        size = Size(minDim * 0.60f, minDim * 0.76f)
                    )
                    // Half-lidded droopy eyes
                    drawCircle(Color(0xFFFFF3B0), minDim * 0.095f, Offset(cx - minDim * 0.11f, cy - minDim * 0.06f))
                    drawCircle(Color(0xFFFFF3B0), minDim * 0.095f, Offset(cx + minDim * 0.11f, cy - minDim * 0.06f))
                    drawCircle(Color(0xFF7A1C1C), minDim * 0.035f, Offset(cx - minDim * 0.11f, cy - minDim * 0.04f))
                    drawCircle(Color(0xFF7A1C1C), minDim * 0.035f, Offset(cx + minDim * 0.11f, cy - minDim * 0.04f))
                    // Heavy eyelids
                    drawLine(Color(0xFF1B4965), Offset(cx - minDim * 0.21f, cy - minDim * 0.09f), Offset(cx - minDim * 0.01f, cy - minDim * 0.07f), minDim * 0.055f, StrokeCap.Round)
                    drawLine(Color(0xFF1B4965), Offset(cx + minDim * 0.01f, cy - minDim * 0.07f), Offset(cx + minDim * 0.21f, cy - minDim * 0.09f), minDim * 0.055f, StrokeCap.Round)
                    // Droopy nose + frown
                    drawOval(Color(0xFF2EC4B6), Offset(cx - minDim * 0.06f, cy - minDim * 0.02f), Size(minDim * 0.12f, minDim * 0.18f))
                    drawArc(
                        color = Color(0xFF1B4965),
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - minDim * 0.14f, cy + minDim * 0.17f),
                        size = Size(minDim * 0.28f, minDim * 0.12f),
                        style = Stroke(width = minDim * 0.045f, cap = StrokeCap.Round)
                    )
                }

                VoiceAvatarStyle.PRINCESS -> {
                    // Warm cheerful heroine with golden tiara
                    drawCircle(Color(0xFFFF4D79), minDim * 0.36f, Offset(cx, cy + minDim * 0.05f))
                    // Crown
                    val crown = Path().apply {
                        moveTo(cx - minDim * 0.20f, cy - minDim * 0.24f)
                        lineTo(cx - minDim * 0.16f, cy - minDim * 0.42f)
                        lineTo(cx - minDim * 0.05f, cy - minDim * 0.30f)
                        lineTo(cx, cy - minDim * 0.45f)
                        lineTo(cx + minDim * 0.05f, cy - minDim * 0.30f)
                        lineTo(cx + minDim * 0.16f, cy - minDim * 0.42f)
                        lineTo(cx + minDim * 0.20f, cy - minDim * 0.24f)
                        close()
                    }
                    drawPath(crown, color = Color(0xFFFFD166))
                    drawCircle(Color.White, minDim * 0.07f, Offset(cx - minDim * 0.11f, cy + minDim * 0.01f))
                    drawCircle(Color.White, minDim * 0.07f, Offset(cx + minDim * 0.11f, cy + minDim * 0.01f))
                    drawCircle(Color(0xFF2B2D42), minDim * 0.035f, Offset(cx - minDim * 0.11f, cy + minDim * 0.01f))
                    drawCircle(Color(0xFF2B2D42), minDim * 0.035f, Offset(cx + minDim * 0.11f, cy + minDim * 0.01f))
                    drawArc(
                        color = Color.White,
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = isSpeaking,
                        topLeft = Offset(cx - minDim * 0.12f, cy + minDim * 0.11f),
                        size = Size(minDim * 0.24f, minDim * (0.12f + 0.08f * activeMouth)),
                        style = if (isSpeaking) androidx.compose.ui.graphics.drawscope.Fill else Stroke(width = minDim * 0.04f, cap = StrokeCap.Round)
                    )
                }

                VoiceAvatarStyle.STORYTELLER -> {
                    // Cairo Hakawati golden crescent & classic mic
                    drawCircle(Color(0xFF1D3557), minDim * 0.38f, Offset(cx, cy))
                    drawCircle(
                        color = Color(0xFFFFB703),
                        radius = minDim * 0.34f,
                        center = Offset(cx, cy),
                        style = Stroke(width = minDim * 0.05f)
                    )
                    // Retro microphone capsule
                    drawRoundRect(
                        color = Color(0xFFFFB703),
                        topLeft = Offset(cx - minDim * 0.11f, cy - minDim * 0.22f),
                        size = Size(minDim * 0.22f, minDim * 0.32f),
                        cornerRadius = CornerRadius(minDim * 0.11f, minDim * 0.11f)
                    )
                    drawLine(Color(0xFF00B4D8), Offset(cx, cy + minDim * 0.12f), Offset(cx, cy + minDim * 0.25f), minDim * 0.05f, StrokeCap.Round)
                    drawLine(Color(0xFF00B4D8), Offset(cx - minDim * 0.12f, cy + minDim * 0.25f), Offset(cx + minDim * 0.12f, cy + minDim * 0.25f), minDim * 0.05f, StrokeCap.Round)
                }

                VoiceAvatarStyle.CLONED_MIC -> {
                    // DNA Cloned soundwave microphone
                    drawCircle(
                        brush = Brush.linearGradient(
                            listOf(Color(0xFF00B4D8), Color(0xFFFF4D79))
                        ),
                        radius = minDim * 0.39f,
                        center = Offset(cx, cy)
                    )
                    val barHeights = listOf(0.22f, 0.42f, 0.56f, 0.36f, 0.22f)
                    val spacing = minDim * 0.11f
                    barHeights.forEachIndexed { idx, factor ->
                        val x = cx + (idx - 2) * spacing
                        val hFactor = if (isSpeaking) factor * (0.7f + 0.5f * activeMouth) else factor
                        val bh = minDim * hFactor
                        drawLine(
                            color = Color.White,
                            start = Offset(x, cy - bh / 2f),
                            end = Offset(x, cy + bh / 2f),
                            strokeWidth = minDim * 0.065f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}
