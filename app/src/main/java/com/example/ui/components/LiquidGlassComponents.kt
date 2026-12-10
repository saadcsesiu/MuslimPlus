package com.example.ui.components

import android.animation.ValueAnimator
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.Burgundy
import com.example.ui.theme.CharcoalBlack
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftCream

@Composable
fun rememberAnimationsEnabled(): Boolean {
    return remember {
        runCatching { ValueAnimator.areAnimatorsEnabled() }.getOrDefault(true)
    }
}

/**
 * Premium Black-to-Charcoal gradient card (#151515 -> #242424) with generous rounded corners,
 * subtle inner edge sheen, soft shadow, and lightweight spring press feedback.
 */
@Composable
fun PremiumDarkGradientCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    contentPadding: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && animationsEnabled) 0.982f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "darkCardScale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val cardBrush = Brush.linearGradient(
        colors = listOf(
            CharcoalBlack,
            Color(0xFF1C1A1B),
            DarkCharcoal
        )
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.14f),
            Burgundy.copy(alpha = 0.35f),
            Color.White.copy(alpha = 0.06f)
        )
    )

    val baseModifier = modifier
        .scale(pressScale)
        .shadow(
            elevation = 14.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.22f),
            spotColor = Color.Black.copy(alpha = 0.28f)
        )
        .clip(shape)
        .background(cardBrush)
        .border(width = 1.dp, brush = borderBrush, shape = shape)
        .let { mod ->
            if (onClick != null) {
                mod.clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = PureWhite.copy(alpha = 0.2f)),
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
 * Clean secondary surface card in Warm Cream / Soft Charcoal (adapts cleanly to Light/Dark)
 * for balanced visual hierarchy alongside PremiumDarkGradientCard.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && animationsEnabled) 0.984f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "lightCardScale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF1E1B1C), Color(0xFF171516)))
    } else {
        Brush.verticalGradient(listOf(PureWhite, SoftCream.copy(alpha = 0.65f)))
    }
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.09f)
    } else {
        CreamCardBorder
    }

    val baseModifier = modifier
        .scale(pressScale)
        .shadow(
            elevation = if (isDark) 6.dp else 8.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.06f),
            spotColor = Color.Black.copy(alpha = 0.08f)
        )
        .clip(shape)
        .background(fillBrush)
        .border(width = 1.dp, color = borderColor, shape = shape)
        .let { mod ->
            if (onClick != null) {
                mod.clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = Burgundy.copy(alpha = 0.14f)),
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
    val isDark = isSystemInDarkTheme()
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
                    .shadow(6.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Muslim+",
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    lineHeight = 24.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Powered by",
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    letterSpacing = 0.6.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Sonnet",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    lineHeight = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = if (isDark) DarkCharcoal else PureWhite,
            shadowElevation = 4.dp,
            modifier = Modifier.border(
                width = 1.dp,
                color = if (isDark) Color.White.copy(alpha = 0.1f) else CreamCardBorder,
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
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
