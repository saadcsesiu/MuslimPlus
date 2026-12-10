package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Burgundy
import com.example.ui.theme.BurgundyRoseAccent
import com.example.ui.theme.CreamCardBorder
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText

enum class BottomNavTab(
    val route: String,
    val labelBengali: String,
    val testTag: String
) {
    HOME("home", "হোম", "nav_home"),
    DUA("dua", "দোয়া", "nav_dua"),
    FEATURES("features", "ফিচার", "nav_features"),
    HADITH("hadith", "গুরুত্বপূর্ণ হাদিস", "nav_hadith")
}

@Composable
fun FloatingLiquidBottomBar(
    currentRoute: String?,
    onTabSelected: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val animationsEnabled = rememberAnimationsEnabled()
    val barBg = if (isDark) Color(0xF0181617) else Color(0xFAFFFFFF)
    val borderBrush = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.05f))
        } else {
            listOf(PureWhite, CreamCardBorder)
        }
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = Color.Black.copy(alpha = 0.14f),
                    spotColor = Color.Black.copy(alpha = 0.18f)
                )
                .clip(RoundedCornerShape(30.dp))
                .background(barBg)
                .border(1.dp, borderBrush, RoundedCornerShape(30.dp))
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                val targetPillBg = when {
                    selected && !isDark -> Burgundy
                    selected && isDark -> Burgundy
                    else -> Color.Transparent
                }
                val targetContentColor = when {
                    selected -> PureWhite
                    isDark -> Color(0xFFB3ACA6)
                    else -> SecondaryText
                }

                val pillBg by animateColorAsState(
                    targetValue = targetPillBg,
                    animationSpec = spring(stiffness = if (animationsEnabled) Spring.StiffnessMediumLow else Spring.StiffnessHigh),
                    label = "pillBg"
                )
                val contentColor by animateColorAsState(
                    targetValue = targetContentColor,
                    animationSpec = spring(stiffness = if (animationsEnabled) Spring.StiffnessMediumLow else Spring.StiffnessHigh),
                    label = "contentColor"
                )

                val interactionSource = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(pillBg)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(
                                bounded = true,
                                color = if (isDark) BurgundyRoseAccent else Burgundy
                            ),
                            onClick = { onTabSelected(tab) }
                        )
                        .padding(vertical = 9.dp, horizontal = 4.dp)
                        .testTag(tab.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    when (tab) {
                        BottomNavTab.HOME -> HomeMosqueIcon(tint = contentColor, filled = selected, size = 21.dp)
                        BottomNavTab.DUA -> DuaCrescentIcon(tint = contentColor, filled = selected, size = 21.dp)
                        BottomNavTab.FEATURES -> FeaturesStarIcon(tint = contentColor, filled = selected, size = 21.dp)
                        BottomNavTab.HADITH -> HadithBookIcon(tint = contentColor, filled = selected, size = 21.dp)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.labelBengali,
                        color = contentColor,
                        fontSize = if (tab == BottomNavTab.HADITH) 10.sp else 11.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
