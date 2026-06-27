package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 12.dp,
    ringColor: Color = MaterialTheme.colorScheme.primary,
    backgroundColor: Color = ringColor.copy(alpha = 0.15f)
) {
    val animatedProgress = animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ProgressRingAnimation"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sizeMin = size.minDimension
            val radius = (sizeMin - strokeWidth.toPx()) / 2
            val centerOffset = Offset(size.width / 2, size.height / 2)

            // Background Circle
            drawCircle(
                color = backgroundColor,
                radius = radius,
                center = centerOffset,
                style = Stroke(width = strokeWidth.toPx())
            )

            // Progress Arc
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = animatedProgress.value * 360f,
                useCenter = false,
                topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

// Custom Confetti Particle Animation
data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val color: Color,
    val size: Float,
    val speedX: Float,
    val speedY: Float,
    val rotation: Float,
    val rotationSpeed: Float,
    val alpha: Float = 1.0f
)

@Composable
fun ConfettiCelebration(
    trigger: Boolean,
    onAnimationEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!trigger) return

    val particles = remember { mutableStateListOf<ConfettiParticle>() }
    val colors = listOf(
        AppleGreen, AppleOrange, AppleRed, ApplePurple, AppleYellow, AppleTeal, LightPrimary
    )

    // Initialize particles on trigger
    LaunchedEffect(trigger) {
        particles.clear()
        repeat(80) {
            particles.add(
                ConfettiParticle(
                    x = 0.5f, // Centered horizontally
                    y = 0.3f, // Near top
                    color = colors.random(),
                    size = Random.nextInt(15, 30).toFloat(),
                    speedX = Random.nextFloat() * 14f - 7f,
                    speedY = Random.nextFloat() * -12f - 4f, // Upwards then fall
                    rotation = Random.nextFloat() * 360f,
                    rotationSpeed = Random.nextFloat() * 10f - 5f
                )
            )
        }

        // Particle simulation loop
        var duration = 0
        while (duration < 120 && particles.isNotEmpty()) {
            delay(16) // ~60fps
            duration++

            for (i in particles.indices) {
                val p = particles[i]
                // Apply physics
                val nextX = p.x + p.speedX * 0.002f
                val nextY = p.y + p.speedY * 0.002f
                val nextSpeedY = p.speedY + 0.15f // Gravity
                val nextRotation = (p.rotation + p.rotationSpeed) % 360f
                val nextAlpha = (1f - (duration.toFloat() / 120f)).coerceIn(0f, 1f)

                particles[i] = p.copy(
                    x = nextX,
                    y = nextY,
                    speedY = nextSpeedY,
                    rotation = nextRotation,
                    alpha = nextAlpha
                )
            }
        }
        particles.clear()
        onAnimationEnd()
    }

    if (particles.isNotEmpty()) {
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            val widthPx = constraints.maxWidth.toFloat()
            val heightPx = constraints.maxHeight.toFloat()

            Canvas(modifier = Modifier.fillMaxSize()) {
                particles.forEach { p ->
                    val screenX = p.x * widthPx
                    val screenY = p.y * heightPx

                    if (screenX in 0f..widthPx && screenY in 0f..heightPx) {
                        rotate(p.rotation, pivot = Offset(screenX, screenY)) {
                            drawRect(
                                color = p.color.copy(alpha = p.alpha),
                                topLeft = Offset(screenX - p.size / 2, screenY - p.size / 2),
                                size = Size(p.size, p.size)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Category helpers
fun getCategoryIconAndColor(category: String): Pair<String, Color> {
    return when (category) {
        "Kuliah" -> "🎓" to ApplePurple
        "Kerja" -> "💼" to LightPrimary
        "Gym" -> "💪" to AppleRed
        "Belajar" -> "📚" to ApplePurple
        "Ibadah" -> "🙏" to AppleYellow
        "Pribadi" -> "👤" to AppleTeal
        "Belanja" -> "🛒" to AppleOrange
        "Kesehatan" -> "❤️" to AppleRed
        "Lainnya" -> "📌" to AppleGreen
        else -> {
            val colors = listOf(ApplePurple, LightPrimary, AppleRed, AppleTeal, AppleOrange, AppleGreen, AppleYellow)
            val index = kotlin.math.abs(category.hashCode()) % colors.size
            "🏷️" to colors[index]
        }
    }
}

@Composable
fun FormattedResponseText(
    text: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val lines = text.split("\n")
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        lines.forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                return@forEach
            }

            // 1. Header 1: "# Text"
            if (trimmed.startsWith("# ")) {
                val headerText = trimmed.removePrefix("# ").trim()
                Text(
                    text = parseBoldText(headerText),
                    style = Header1Style,
                    color = textColor,
                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                )
            }
            // 2. Header 2: "## Text"
            else if (trimmed.startsWith("## ")) {
                val headerText = trimmed.removePrefix("## ").trim()
                Text(
                    text = parseBoldText(headerText),
                    style = Header2Style,
                    color = textColor,
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                )
            }
            // 3. Header 3: "### Text"
            else if (trimmed.startsWith("### ")) {
                val headerText = trimmed.removePrefix("### ").trim()
                Text(
                    text = parseBoldText(headerText),
                    style = Header3Style,
                    color = textColor,
                    modifier = Modifier.padding(top = 6.dp, bottom = 1.dp)
                )
            }
            // 4. Bullet Points: "* Text" or "- Text" or "• Text"
            else if (trimmed.startsWith("* ") || trimmed.startsWith("- ") || trimmed.startsWith("• ")) {
                val cleanText = trimmed.substring(2).trim()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        style = BulletPointStyle,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = parseBoldText(cleanText),
                        style = BulletPointStyle,
                        color = textColor,
                        lineHeight = 20.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            // 5. Numbered Lists: "1. Text" or "2. Text", etc.
            else if (trimmed.firstOrNull()?.isDigit() == true && trimmed.contains(". ")) {
                val dotIndex = trimmed.indexOf(". ")
                if (dotIndex in 1..4) { // reasonable limit for numbers like 1., 12., 999.
                    val numberStr = trimmed.substring(0, dotIndex).trim()
                    val restText = trimmed.substring(dotIndex + 2).trim()
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "$numberStr.",
                            style = NumberedListStyle,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = parseBoldText(restText),
                            style = BulletPointStyle,
                            color = textColor,
                            lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    NormalParagraph(trimmed, textColor)
                }
            }
            // 6. Normal body text with optional bold styling
            else {
                NormalParagraph(trimmed, textColor)
            }
        }
    }
}

@Composable
private fun NormalParagraph(text: String, textColor: Color) {
    Text(
        text = parseBoldText(text),
        color = textColor,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        modifier = Modifier.fillMaxWidth()
    )
}

// Inline helper to parse basic markdown bold: **text**
private fun parseBoldText(input: String): AnnotatedString {
    return buildAnnotatedString {
        var cursor = 0
        while (cursor < input.length) {
            val boldStart = input.indexOf("**", cursor)
            if (boldStart == -1) {
                appendRest(input.substring(cursor))
                break
            }
            
            if (boldStart > cursor) {
                appendRest(input.substring(cursor, boldStart))
            }
            
            val boldEnd = input.indexOf("**", boldStart + 2)
            if (boldEnd == -1) {
                appendRest(input.substring(boldStart))
                break
            }
            
            val boldText = input.substring(boldStart + 2, boldEnd)
            withStyle(
                style = SpanStyle(fontWeight = FontWeight.Bold)
            ) {
                appendRest(boldText)
            }
            
            cursor = boldEnd + 2
        }
    }
}

// Helper to format any embedded digits beautifully with our NumberFontFamily
private fun AnnotatedString.Builder.appendRest(text: String) {
    var cursor = 0
    while (cursor < text.length) {
        val digitStart = text.indexOfFirst(cursor) { it.isDigit() }
        if (digitStart == -1) {
            append(text.substring(cursor))
            break
        }
        
        if (digitStart > cursor) {
            append(text.substring(cursor, digitStart))
        }
        
        var digitEnd = digitStart
        while (digitEnd < text.length && text[digitEnd].isDigit()) {
            digitEnd++
        }
        
        val digitText = text.substring(digitStart, digitEnd)
        withStyle(
            style = SpanStyle(fontFamily = NumberFontFamily)
        ) {
            append(digitText)
        }
        
        cursor = digitEnd
    }
}

private inline fun CharSequence.indexOfFirst(startIndex: Int, predicate: (Char) -> Boolean): Int {
    for (index in startIndex until length) {
        if (predicate(this[index])) {
            return index
        }
    }
    return -1
}

