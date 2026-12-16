package com.example.ui.components

import android.animation.ValueAnimator
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.example.R
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneSand
import com.example.ui.theme.DeepEspresso
import com.example.ui.theme.DeepVoidBlack
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassCardBottom
import com.example.ui.theme.GlassCardTop
import com.example.ui.theme.GlassLightFrostedBottom
import com.example.ui.theme.GlassLightFrostedTop
import com.example.ui.theme.ObsidianEspresso
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBeigeMid
import com.example.ui.theme.SkyStoneTop
import com.example.ui.theme.WarmAmberBrown
import com.example.ui.theme.WarmGoldSoft
import java.util.concurrent.atomic.AtomicInteger

private object FloatingCardStaggerCounter {
    private val counter = AtomicInteger(0)
    fun next(): Int = (counter.getAndIncrement() and 0x7FFFFFFF) % 6
}

@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val animatorsEnabled = runCatching { ValueAnimator.areAnimatorsEnabled() }.getOrDefault(true)
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
        animatorsEnabled && scale > 0f
    }
}

/**
 * Applies a calm, GPU-accelerated vertical floating motion to cards while the screen is RESUMED
 * and system animations are enabled. Automatically pauses in background / when reduced motion is active.
 */
fun Modifier.subtleFloatingCard(
    enabled: Boolean = true,
    staggerIndex: Int = -1
): Modifier = composed {
    if (!enabled) return@composed this
    val animationsEnabled = rememberAnimationsEnabled()
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isResumed = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    if (!animationsEnabled || !isResumed) {
        return@composed this
    }

    val resolvedIndex = remember(staggerIndex) {
        if (staggerIndex >= 0) staggerIndex % 6 else FloatingCardStaggerCounter.next()
    }
    val transition = rememberInfiniteTransition(label = "cardFloatTransition")
    val offsetDp by transition.animateFloat(
        initialValue = -3.2f,
        targetValue = 3.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 3400,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(offsetMillis = resolvedIndex * 450)
        ),
        label = "cardFloatY"
    )
    val density = LocalDensity.current
    val translationYPx = with(density) { offsetDp.dp.toPx() }
    this.graphicsLayer {
        translationY = translationYPx
    }
}

/**
 * Full-bleed atmospheric backdrop recreating the warm stone-beige sky -> champagne glow ->
 * deep espresso & obsidian lower gradient from the supplied visual reference screenshot.
 */
@Composable
fun AtmosphericScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    0.00f to SkyStoneTop,
                    0.22f to SkyBeigeMid,
                    0.44f to ChampagneSand,
                    0.62f to WarmAmberBrown,
                    0.80f to DeepEspresso,
                    0.92f to ObsidianEspresso,
                    1.00f to DeepVoidBlack
                )
            )
    ) {
        // Subtle champagne ambient aura in upper-middle band matching the sunset mist in the reference
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x4AF6DFC2),
                        Color(0x1CE3BE94),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.52f, size.height * 0.34f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.52f, size.height * 0.34f)
            )
            // Soft bottom obsidian vignette for floating pill legibility
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0xD90A0706)),
                    startY = size.height * 0.70f,
                    endY = size.height
                )
            )
        }
        content()
    }
}

/**
 * Translucent deep frosted glassmorphism squircle card with luminous specular border
 * and subtle spring press animation.
 */
@Composable
fun PremiumDarkGradientCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    contentPadding: Dp = 18.dp,
    floatStaggerIndex: Int = -1,
    enableFloating: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && animationsEnabled) 0.982f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassCardScale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val cardBrush = Brush.verticalGradient(
        colors = listOf(
            GlassCardTop,
            GlassCardBottom
        )
    )
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            GlassBorderLight,
            ChampagneGold.copy(alpha = 0.24f),
            GlassBorderSubtle
        )
    )

    val baseModifier = modifier
        .subtleFloatingCard(enabled = enableFloating, staggerIndex = floatStaggerIndex)
        .scale(pressScale)
        .shadow(
            elevation = 16.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.34f),
            spotColor = Color.Black.copy(alpha = 0.42f)
        )
        .clip(shape)
        .background(cardBrush)
        .border(width = 1.dp, brush = borderBrush, shape = shape)
        .let { mod ->
            if (onClick != null) {
                mod.clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = WarmGoldSoft.copy(alpha = 0.24f)),
                    onClick = onClick
                )
            } else {
                mod
            }
        }

    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content
    )
}

/**
 * Secondary frosted warm-espresso translucent glass card for supporting panels & settings groups.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    floatStaggerIndex: Int = -1,
    enableFloating: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && animationsEnabled) 0.984f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "frostedCardScale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = Brush.verticalGradient(
        colors = listOf(
            GlassLightFrostedTop,
            GlassLightFrostedBottom
        )
    )
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.24f),
            ChampagneGold.copy(alpha = 0.16f),
            Color.White.copy(alpha = 0.06f)
        )
    )

    val baseModifier = modifier
        .subtleFloatingCard(enabled = enableFloating, staggerIndex = floatStaggerIndex)
        .scale(pressScale)
        .shadow(
            elevation = 10.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.26f),
            spotColor = Color.Black.copy(alpha = 0.32f)
        )
        .clip(shape)
        .background(fillBrush)
        .border(width = 1.dp, brush = borderBrush, shape = shape)
        .let { mod ->
            if (onClick != null) {
                mod.clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = WarmGoldSoft.copy(alpha = 0.20f)),
                    onClick = onClick
                )
            } else {
                mod
            }
        }

    Column(
        modifier = baseModifier.padding(18.dp),
        content = content
    )
}

@Composable
fun MuslimPlusHeader(
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = stringResource(id = R.string.cd_app_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .shadow(8.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(14.dp)
                    )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Muslim+",
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    lineHeight = 24.sp,
                    color = PureWhite
                )
                Text(
                    text = "Powered by",
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    letterSpacing = 0.6.sp,
                    color = PureWhite.copy(alpha = 0.78f)
                )
                Text(
                    text = "Sonnet",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    lineHeight = 15.sp,
                    color = WarmGoldSoft
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = Color(0x6616110E),
            shadowElevation = 6.dp,
            modifier = Modifier.border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.28f),
                shape = CircleShape
            )
        ) {
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(id = R.string.cd_settings),
                    tint = PureWhite
                )
            }
        }
    }
}
