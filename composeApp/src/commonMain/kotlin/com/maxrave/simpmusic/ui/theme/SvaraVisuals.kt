/*
 * Modified for SVARA by Keshara Liyanaarachchi
 * Based on SimpMusic by maxrave-dev - https://github.com/maxrave-dev/SimpMusic
 * Licensed under the GNU General Public License v3.0 with Section 7 additional terms.
 */

package com.maxrave.simpmusic.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.app_icon
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * SVARA "Crimson Glow" custom design system palette.
 * Inspired by deep obsidian glass surfaces illuminated by flowing neon crimson energy waves.
 */
object SvaraColors {
    val Obsidian = Color(0xFF050203)
    val ObsidianDeep = Color(0xFF020001)
    val CardSurface = Color(0xFF120608)
    val CardSurfaceHigh = Color(0xFF1D090C)
    val CardSurfaceHighest = Color(0xFF280D12)
    val CrimsonPrimary = Color(0xFFFF1F2D)
    val CrimsonBright = Color(0xFFFF4552)
    val CrimsonDeep = Color(0xFF8C0011)
    val CrimsonDark = Color(0xFF470008)
    val CrimsonBorder = Color(0x55FF1F2D)
    val CrimsonGlowSoft = Color(0x33FF1F2D)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFC0AEAF)
    val TextMuted = Color(0xFF8E7A7C)
}

/**
 * Applies the custom SVARA Obsidian + Crimson Glow palette onto a dark Material 3 ColorScheme.
 */
internal fun ColorScheme.withSvaraDarkSurfaces(isAmoled: Boolean): ColorScheme {
    val page = if (isAmoled) Color.Black else SvaraColors.Obsidian
    return copy(
        primary = SvaraColors.CrimsonPrimary,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF5A000A),
        onPrimaryContainer = Color(0xFFFFDAD9),
        secondary = Color(0xFFFF5A64),
        onSecondary = Color(0xFF2A0004),
        secondaryContainer = Color(0xFF3A0A10),
        onSecondaryContainer = Color(0xFFFFD9DB),
        tertiary = Color(0xFFFF8C94),
        onTertiary = Color(0xFF330006),
        background = page,
        onBackground = SvaraColors.TextPrimary,
        surface = page,
        onSurface = SvaraColors.TextPrimary,
        surfaceVariant = Color(0xFF240B0F),
        onSurfaceVariant = SvaraColors.TextSecondary,
        surfaceBright = Color(0xFF2A0E12),
        surfaceDim = SvaraColors.ObsidianDeep,
        surfaceContainerLowest = page,
        surfaceContainerLow = Color(0xFF0E0406),
        surfaceContainer = SvaraColors.CardSurface,
        surfaceContainerHigh = SvaraColors.CardSurfaceHigh,
        surfaceContainerHighest = SvaraColors.CardSurfaceHighest,
        outline = Color(0xFF6B2830),
        outlineVariant = Color(0xFF3A1217),
        inverseSurface = Color(0xFFF3E4E5),
        inverseOnSurface = Color(0xFF1E0B0D),
        inversePrimary = Color(0xFFB9001A),
        scrim = Color.Black,
    )
}

/**
 * Soft neon crimson accent override for light mode so brand identity stays consistent.
 */
internal fun ColorScheme.withSvaraLightAccents(): ColorScheme =
    copy(
        primary = Color(0xFFD6001C),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDADD),
        onPrimaryContainer = Color(0xFF410005),
        secondary = Color(0xFFAA1E2E),
        onSecondary = Color.White,
    )

/**
 * Flowing animated crimson energy waves & subtle equalizer glow painted behind app content.
 * Designed to be GPU-light (pure vector paths + gradients) and calm enough to keep lists readable.
 */
@Composable
fun SvaraAmbientBackground(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    showBottomEqualizer: Boolean = true,
) {
    val transition = rememberInfiniteTransition(label = "svaraAmbient")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "wavePhase",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 4_200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "glowPulse",
    )

    val topWavePath = remember { Path() }
    val bottomWavePath = remember { Path() }
    val midWavePath = remember { Path() }

    Canvas(
        modifier = modifier.background(SvaraColors.Obsidian),
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Soft ambient crimson smoke glows in corners & lower region
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors =
                        listOf(
                            SvaraColors.CrimsonPrimary.copy(alpha = 0.16f * pulse * intensity),
                            SvaraColors.CrimsonDeep.copy(alpha = 0.08f * intensity),
                            Color.Transparent,
                        ),
                    center = Offset(w * (0.18f + 0.06f * sin(phase)), h * 0.10f),
                    radius = w * 0.85f,
                ),
            radius = w * 0.85f,
            center = Offset(w * (0.18f + 0.06f * sin(phase)), h * 0.10f),
        )
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors =
                        listOf(
                            SvaraColors.CrimsonBright.copy(alpha = 0.13f * pulse * intensity),
                            SvaraColors.CrimsonDark.copy(alpha = 0.07f * intensity),
                            Color.Transparent,
                        ),
                    center = Offset(w * (0.85f - 0.06f * cos(phase)), h * 0.86f),
                    radius = w * 0.90f,
                ),
            radius = w * 0.90f,
            center = Offset(w * (0.85f - 0.06f * cos(phase)), h * 0.86f),
        )

        val steps = 40
        val dx = w / steps

        // Top flowing crimson energy ribbon
        topWavePath.reset()
        val topBaseY = h * 0.13f
        topWavePath.moveTo(0f, topBaseY)
        for (i in 0..steps) {
            val x = i * dx
            val t = i.toFloat() / steps
            val y =
                topBaseY +
                    sin(t * 2.4f * PI + phase).toFloat() * (h * 0.032f) +
                    cos(t * 1.3f * PI - phase * 0.8f).toFloat() * (h * 0.018f)
            topWavePath.lineTo(x, y)
        }
        drawPath(
            path = topWavePath,
            brush =
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        SvaraColors.CrimsonDeep.copy(alpha = 0.28f * intensity),
                        SvaraColors.CrimsonPrimary.copy(alpha = 0.42f * pulse * intensity),
                        SvaraColors.CrimsonDeep.copy(alpha = 0.18f * intensity),
                        Color.Transparent,
                    ),
                ),
            style = Stroke(width = 6f, cap = StrokeCap.Round),
        )
        drawPath(
            path = topWavePath,
            brush =
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        SvaraColors.CrimsonBright.copy(alpha = 0.32f * pulse * intensity),
                        Color.Transparent,
                    ),
                ),
            style = Stroke(width = 1.8f, cap = StrokeCap.Round),
        )

        // Subtle mid silk wave
        midWavePath.reset()
        val midBaseY = h * 0.48f
        midWavePath.moveTo(0f, midBaseY)
        for (i in 0..steps) {
            val x = i * dx
            val t = i.toFloat() / steps
            val y = midBaseY + sin(t * 2.0f * PI - phase + 1.2f).toFloat() * (h * 0.025f)
            midWavePath.lineTo(x, y)
        }
        drawPath(
            path = midWavePath,
            brush =
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        SvaraColors.CrimsonPrimary.copy(alpha = 0.10f * pulse * intensity),
                        Color.Transparent,
                    ),
                ),
            style = Stroke(width = 3f, cap = StrokeCap.Round),
        )

        // Bottom flowing crimson energy ribbon
        bottomWavePath.reset()
        val botBaseY = h * 0.87f
        bottomWavePath.moveTo(0f, botBaseY)
        for (i in 0..steps) {
            val x = i * dx
            val t = i.toFloat() / steps
            val y =
                botBaseY +
                    sin(t * 2.2f * PI + phase + 2.1f).toFloat() * (h * 0.028f) +
                    cos(t * 1.5f * PI - phase).toFloat() * (h * 0.015f)
            bottomWavePath.lineTo(x, y)
        }
        drawPath(
            path = bottomWavePath,
            brush =
                Brush.horizontalGradient(
                    listOf(
                        SvaraColors.CrimsonDeep.copy(alpha = 0.22f * intensity),
                        SvaraColors.CrimsonPrimary.copy(alpha = 0.46f * pulse * intensity),
                        SvaraColors.CrimsonDeep.copy(alpha = 0.25f * intensity),
                    ),
                ),
            style = Stroke(width = 8f, cap = StrokeCap.Round),
        )
        drawPath(
            path = bottomWavePath,
            color = SvaraColors.CrimsonBright.copy(alpha = 0.28f * pulse * intensity),
            style = Stroke(width = 1.6f, cap = StrokeCap.Round),
        )

        // Subtle ambient bottom equalizer glow bars
        if (showBottomEqualizer) {
            val barCount = 42
            val barSlot = w / barCount
            val barW = (barSlot * 0.42f).coerceAtLeast(2f)
            for (i in 0 until barCount) {
                val nx = (i.toFloat() / (barCount - 1)) * 2f - 1f
                // Taller near edges and soft center dip matching SVARA mockups
                val envelope = (0.35f + 0.65f * abs(sin(nx * PI * 0.9))).toFloat()
                val anim = 0.35f + 0.65f * abs(sin(phase * 3f + i * 0.63f)).toFloat()
                val barH = h * 0.042f * envelope * anim * intensity
                val x = i * barSlot + (barSlot - barW) / 2f
                drawRoundRect(
                    brush =
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    SvaraColors.CrimsonBright.copy(alpha = 0.24f * intensity),
                                    SvaraColors.CrimsonPrimary.copy(alpha = 0.08f * intensity),
                                ),
                            startY = h - barH,
                            endY = h,
                        ),
                    topLeft = Offset(x, h - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                )
            }
        }
    }
}

/**
 * Animated dual-side neon crimson equalizer spectrum used inside the SVARA splash screen.
 */
@Composable
private fun SvaraHeroEqualizer(
    phase: Float,
    reveal: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barCount = 34
        val slot = w / barCount
        val barW = (slot * 0.48f).coerceAtLeast(2.5f)
        val centerY = h / 2f

        for (i in 0 until barCount) {
            val distFromCenter = abs(i - (barCount - 1) / 2f) / ((barCount - 1) / 2f)
            // Soft dip right at the center behind the glowing logo, peaks on both sides
            val sideEnvelope = sin((distFromCenter * 0.95f).coerceIn(0f, 1f) * PI).toFloat()
            val wave = 0.3f + 0.7f * abs(sin(phase * 3.5f + i * 0.55f)).toFloat()
            val barH = (h * 0.85f * (0.18f + 0.82f * sideEnvelope) * wave * reveal).coerceAtLeast(2f)
            val x = i * slot + (slot - barW) / 2f
            drawRoundRect(
                brush =
                    Brush.verticalGradient(
                        colors =
                            listOf(
                                SvaraColors.CrimsonDeep.copy(alpha = 0.2f * reveal),
                                SvaraColors.CrimsonBright.copy(alpha = 0.92f * reveal),
                                SvaraColors.CrimsonDeep.copy(alpha = 0.2f * reveal),
                            ),
                        startY = centerY - barH / 2f,
                        endY = centerY + barH / 2f,
                    ),
                topLeft = Offset(x, centerY - barH / 2f),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f),
            )
        }
    }
}

/**
 * Full-screen animated SVARA launch screen shown once per app start.
 * Reveals the glowing SVARA logo, pulsing halo ring, dual crimson equalizer bars,
 * wide-spaced "SVARA" wordmark, tagline, and author credit ("Keshara Liyanaarachchi").
 * Tapping anywhere skips straight into the app.
 */
@Composable
fun SvaraSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconScale = remember { Animatable(0.5f) }
    val iconAlpha = remember { Animatable(0f) }
    val eqReveal = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(28f) }
    val taglineAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }
    var dismissed by remember { mutableStateOf(false) }

    val infinite = rememberInfiniteTransition(label = "svaraSplashLoop")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 3_600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "splashPhase",
    )
    val haloPulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 1_100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "haloPulse",
    )

    var canSkip by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch { iconAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
        launch {
            iconScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
            )
        }
        delay(220)
        launch { eqReveal.animateTo(1f, tween(520, easing = FastOutSlowInEasing)) }
        delay(180)
        launch { titleAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing)) }
        launch { titleOffsetY.animateTo(0f, tween(560, easing = FastOutSlowInEasing)) }
        delay(260)
        launch { taglineAlpha.animateTo(1f, tween(480, easing = FastOutSlowInEasing)) }
        delay(500)
        canSkip = true
        delay(1_100)
        dismissed = true
    }

    LaunchedEffect(dismissed) {
        if (dismissed) {
            launchExit(exitAlpha, exitScale, onFinished)
        }
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = exitAlpha.value
                    scaleX = exitScale.value
                    scaleY = exitScale.value
                }.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { if (canSkip) dismissed = true },
                ),
    ) {

        // Animated crimson wave backdrop
        SvaraAmbientBackground(
            modifier = Modifier.fillMaxSize(),
            intensity = 1.35f,
            showBottomEqualizer = false,
        )

        // Centered glowing logo, equalizer, wordmark & tagline
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(260.dp, 180.dp),
            ) {
                // Pulsing dual-side red equalizer bars behind logo
                SvaraHeroEqualizer(
                    phase = phase,
                    reveal = eqReveal.value,
                    modifier = Modifier.fillMaxWidth().height(92.dp),
                )

                // Expanding neon crimson halo rings
                Canvas(
                    modifier =
                        Modifier
                            .size(164.dp)
                            .graphicsLayer {
                                alpha = iconAlpha.value
                                scaleX = iconScale.value * haloPulse
                                scaleY = iconScale.value * haloPulse
                            },
                ) {
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        SvaraColors.CrimsonPrimary.copy(alpha = 0.42f),
                                        SvaraColors.CrimsonDeep.copy(alpha = 0.14f),
                                        Color.Transparent,
                                    ),
                            ),
                    )
                    drawCircle(
                        color = SvaraColors.CrimsonPrimary.copy(alpha = 0.55f),
                        radius = size.minDimension * 0.41f,
                        style = Stroke(width = 2.5f),
                    )
                }

                // SVARA App Icon with glowing crimson rim
                Image(
                    painter = painterResource(Res.drawable.app_icon),
                    contentDescription = "SVARA",
                    modifier =
                        Modifier
                            .size(120.dp)
                            .graphicsLayer {
                                alpha = iconAlpha.value
                                scaleX = iconScale.value
                                scaleY = iconScale.value
                            }.clip(CircleShape)
                            .border(
                                width = 2.dp,
                                brush =
                                    Brush.linearGradient(
                                        listOf(
                                            SvaraColors.CrimsonBright,
                                            SvaraColors.CrimsonDeep,
                                            SvaraColors.CrimsonPrimary,
                                        ),
                                    ),
                                shape = CircleShape,
                            ),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Animated SVARA wordmark
            Text(
                text = "SVARA",
                color = SvaraColors.TextPrimary,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 12.sp,
                textAlign = TextAlign.Center,
                modifier =
                    Modifier
                        .graphicsLayer {
                            alpha = titleAlpha.value
                            translationY = titleOffsetY.value
                        },
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Tagline + crimson hairline divider
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(taglineAlpha.value),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(width = 168.dp, height = 1.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        SvaraColors.CrimsonPrimary,
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "FEEL EVERY BEAT",
                    color = SvaraColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 4.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Author signature anchored neatly at bottom
        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(bottom = 28.dp)
                    .alpha(taglineAlpha.value * 0.9f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "MUSIC  ·  ANYWHERE  ·  ALWAYS",
                color = SvaraColors.CrimsonBright.copy(alpha = 0.85f),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 3.sp,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "BY KESHARA LIYANAARACHCHI",
                color = SvaraColors.TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 2.2.sp,
            )
        }
    }
}

private suspend fun launchExit(
    exitAlpha: Animatable<Float, *>,
    exitScale: Animatable<Float, *>,
    onFinished: () -> Unit,
) {
    exitAlpha.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
    exitScale.snapTo(1.06f)
    onFinished()
}

/**
 * Reads the real-time bass hit strength (`0f..1f`) measured directly from the decoded audio stream
 * via `MediaPlayerInterface.bassPulse` (zero extra permissions; works across Android, iOS & Desktop).
 * Applies instant kick-drum attack and smooth exponential decay.
 */
@Composable
fun rememberSvaraBassPulse(
    videoId: String?,
    positionMs: Long,
    isPlaying: Boolean,
): Float {
    val player = org.koin.compose.koinInject<com.maxrave.domain.mediaservice.handler.MediaPlayerHandler>().player
    val playhead =
        com.maxrave.simpmusic.ui.screen.player.content.applemusic.rememberSweepPlayhead(
            rawMs = positionMs,
            running = isPlaying,
        )
    val currentVideoId by androidx.compose.runtime.rememberUpdatedState(videoId)
    var pulse by remember { mutableStateOf(0f) }

    LaunchedEffect(isPlaying) {
        if (!isPlaying) {
            pulse = 0f
            return@LaunchedEffect
        }
        var lastNanos = -1L
        while (true) {
            androidx.compose.animation.core.withInfiniteAnimationFrameNanos { now ->
                if (lastNanos < 0L) lastNanos = now
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.1f)
                lastNanos = now
                val id = currentVideoId
                val raw =
                    if (!id.isNullOrBlank()) {
                        player.bassPulse(id, playhead.value).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                // Instant kick-drum attack, smooth natural exponential decay.
                pulse = kotlin.math.max(raw, pulse * kotlin.math.exp(-dt / 0.14f))
            }
        }
    }
    return pulse
}

/**
 * Smooth continuous vinyl rotation angle (degrees) driven by frame time.
 * Pauses cleanly at its exact current angle when [isPlaying] becomes false and gently surges on bass beats.
 */
@Composable
fun rememberSvaraSpinAngle(
    isPlaying: Boolean,
    bassPulse: Float = 0f,
    degreesPerSecond: Float = 16f,
): Float {
    var angle by remember { mutableStateOf(0f) }
    val latestPulse by androidx.compose.runtime.rememberUpdatedState(bassPulse)
    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = androidx.compose.runtime.withFrameNanos { it }
        while (true) {
            val now = androidx.compose.runtime.withFrameNanos { it }
            val dtSec = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.1f)
            lastNanos = now
            val speed = degreesPerSecond + 28f * latestPulse
            angle = (angle + speed * dtSec) % 360f
        }
    }
    return angle
}

/**
 * Animated circular crimson vinyl halo & radial equalizer ring drawn around the spinning song thumbnail.
 * Reacts dynamically to real song bass beats via [bassPulse] (0f..1f) and settles gracefully when paused.
 */
@Composable
fun SvaraVinylDiscRing(
    isPlaying: Boolean,
    bassPulse: Float = 0f,
    modifier: Modifier = Modifier,
) {
    val activity by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.18f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "vinylActivity",
    )
    val transition = rememberInfiniteTransition(label = "svaraVinylRing")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 3_600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "vinylPhase",
    )
    val arcSpin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 6_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "arcSpin",
    )
    val breath by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 1_100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "vinylPulse",
    )

    Canvas(modifier = modifier) {
        val minDim = size.minDimension
        if (minDim <= 0f) return@Canvas
        val center = Offset(size.width / 2f, size.height / 2f)
        val beat = bassPulse.coerceIn(0f, 1f)
        val discRadius = minDim * (0.405f + 0.022f * beat)
        val maxBarLen = minDim * 0.095f

        // 1. Beat-reactive pulsing crimson radial aura behind the spinning disc
        val auraRadius = minDim * (0.48f + 0.045f * beat)
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors =
                        listOf(
                            SvaraColors.CrimsonBright.copy(alpha = (0.34f + 0.42f * beat) * activity * breath),
                            SvaraColors.CrimsonPrimary.copy(alpha = (0.20f + 0.28f * beat) * activity),
                            Color.Transparent,
                        ),
                    center = center,
                    radius = auraRadius,
                ),
            radius = auraRadius,
            center = center,
        )

        // 2. Subtle expanding shockwave ring triggered on heavy bass kicks
        if (isPlaying && beat > 0.25f) {
            val shockAlpha = ((beat - 0.25f) / 0.75f).coerceIn(0f, 1f) * 0.48f
            val shockRadius = discRadius + minDim * (0.025f + 0.068f * beat)
            drawCircle(
                color = SvaraColors.CrimsonBright.copy(alpha = shockAlpha),
                radius = shockRadius,
                center = center,
                style = Stroke(width = 2.0f + 1.8f * beat),
            )
        }

        // 3. 64 orbiting radial neon crimson equalizer bars punching outward with the beat
        val barCount = 64
        val barWidth = (minDim * (0.0082f + 0.0025f * beat)).coerceAtLeast(2.2f)
        val innerR = discRadius + minDim * 0.012f
        val beatGain = 0.30f + 1.35f * beat
        for (i in 0 until barCount) {
            val theta = (i.toFloat() / barCount) * (2.0 * PI)
            val cosT = cos(theta).toFloat()
            val sinT = sin(theta).toFloat()
            val ripple =
                0.22f +
                    0.46f * abs(sin(theta * 3.0 + phase * 2.5)).toFloat() +
                    0.32f * abs(cos(theta * 5.0 - phase * 1.8)).toFloat()
            val barLen = (maxBarLen * ripple * beatGain * activity).coerceIn(minDim * 0.008f, minDim * 0.115f)
            val start = Offset(center.x + cosT * innerR, center.y + sinT * innerR)
            val end = Offset(center.x + cosT * (innerR + barLen), center.y + sinT * (innerR + barLen))
            drawLine(
                brush =
                    Brush.linearGradient(
                        colors =
                            listOf(
                                SvaraColors.CrimsonPrimary.copy(alpha = (0.55f + 0.42f * activity).coerceAtMost(1f)),
                                (if (beat > 0.55f) Color(0xFFFF8A92) else SvaraColors.CrimsonBright)
                                    .copy(alpha = (0.40f + 0.58f * activity).coerceAtMost(1f)),
                            ),
                        start = start,
                        end = end,
                    ),
                start = start,
                end = end,
                strokeWidth = barWidth,
                cap = StrokeCap.Round,
            )
        }

        // 4. Outer glowing rim ring reacting to bass energy
        val rimRadius = discRadius + minDim * 0.007f
        drawCircle(
            color = SvaraColors.CrimsonPrimary.copy(alpha = (0.35f + 0.48f * beat * activity).coerceAtMost(1f)),
            radius = rimRadius,
            center = center,
            style = Stroke(width = 2.0f + 2.0f * beat),
        )

        // 5. Dual counter-rotating glowing energy arcs flaring on every kick
        val arcTopLeft = Offset(center.x - rimRadius, center.y - rimRadius)
        val arcSize = Size(rimRadius * 2f, rimRadius * 2f)
        val spinAngle = if (isPlaying) arcSpin else 0f

        drawArc(
            color = SvaraColors.CrimsonBright.copy(alpha = (0.72f + 0.28f * beat) * activity + 0.12f),
            startAngle = spinAngle,
            sweepAngle = 72f + 28f * beat,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = 3.8f + 1.8f * beat, cap = StrokeCap.Round),
        )
        drawArc(
            color = Color.White.copy(alpha = (0.42f + 0.48f * beat) * activity),
            startAngle = spinAngle + 180f,
            sweepAngle = 44f + 22f * beat,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = 2.8f + 1.2f * beat, cap = StrokeCap.Round),
        )
        drawArc(
            color = SvaraColors.CrimsonPrimary.copy(alpha = (0.55f + 0.35f * beat) * activity),
            startAngle = -spinAngle * 0.7f + 90f,
            sweepAngle = 56f + 18f * beat,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = 2.4f + 1.0f * beat, cap = StrokeCap.Round),
        )
    }
}



