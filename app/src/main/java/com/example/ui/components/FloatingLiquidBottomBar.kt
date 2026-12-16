package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ui.theme.NavActiveContent
import com.example.ui.theme.NavActivePillBg
import com.example.ui.theme.NavCapsuleBg
import com.example.ui.theme.NavInactiveContent

enum class BottomNavTab(
    val route: String,
    val labelBengali: String,
    val testTag: String
) {
    HOME("home", "হোম", "nav_home"),
    DUA("dua", "দোয়া", "nav_dua"),
    FEATURES("features", "ফিচার", "nav_features"),
    HADITH("hadith", "গুরুত্বপূর্ণ হাদিস", "nav_hadith"),
    QURAN("quran_web", "কুরআন", "nav_quran"),
    JUMMAH("jummah", "জুমআ", "nav_jummah"),
    SUNNAH("sunnah", "সুন্নাহ", "nav_sunnah")
}

/**
 * Reference-matched floating dark smoked-glass capsule pill showing 4 visible tabs by default
 * and allowing manual horizontal swipe in both directions to reveal the remaining 3 tabs
 * (never auto-scrolling). Active tab features a bright pure white pill (#FFFFFF) with crisp
 * dark text & icon; inactive tabs render crisp white icons & labels.
 */
@Composable
fun FloatingLiquidBottomBar(
    currentRoute: String?,
    onTabSelected: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val listState = rememberLazyListState()
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.22f),
            Color.White.copy(alpha = 0.08f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(34.dp),
                    ambientColor = Color.Black.copy(alpha = 0.45f),
                    spotColor = Color.Black.copy(alpha = 0.55f)
                )
                .clip(RoundedCornerShape(34.dp))
                .background(NavCapsuleBg)
                .border(1.dp, borderBrush, RoundedCornerShape(34.dp))
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val itemWidth = (maxWidth / 4f).coerceAtLeast(72.dp)

            LazyRow(
                state = listState,
                flingBehavior = flingBehavior,
                contentPadding = PaddingValues(horizontal = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bottom_nav_row")
            ) {
                items(BottomNavTab.entries, key = { it.route }) { tab ->
                    val selected = currentRoute == tab.route
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) NavActivePillBg else Color.Transparent,
                        animationSpec = spring(
                            stiffness = if (animationsEnabled) Spring.StiffnessMediumLow else Spring.StiffnessHigh
                        ),
                        label = "navPillBg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) NavActiveContent else NavInactiveContent,
                        animationSpec = spring(
                            stiffness = if (animationsEnabled) Spring.StiffnessMediumLow else Spring.StiffnessHigh
                        ),
                        label = "navContentColor"
                    )

                    val interactionSource = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .width(itemWidth)
                            .clip(RoundedCornerShape(26.dp))
                            .background(pillBg)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(
                                    bounded = true,
                                    color = Color.White.copy(alpha = 0.25f)
                                ),
                                onClick = { onTabSelected(tab) }
                            )
                            .padding(vertical = 8.dp, horizontal = 3.dp)
                            .testTag(tab.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        when (tab) {
                            BottomNavTab.HOME -> HomeMosqueIcon(tint = contentColor, filled = selected, size = 21.dp)
                            BottomNavTab.DUA -> DuaCrescentIcon(tint = contentColor, filled = selected, size = 21.dp)
                            BottomNavTab.FEATURES -> FeaturesStarIcon(tint = contentColor, filled = selected, size = 21.dp)
                            BottomNavTab.HADITH -> HadithBookIcon(tint = contentColor, filled = selected, size = 21.dp)
                            BottomNavTab.QURAN -> QuranMushafIcon(tint = contentColor, filled = selected, size = 21.dp)
                            BottomNavTab.JUMMAH -> JummahMinaretIcon(tint = contentColor, filled = selected, size = 21.dp)
                            BottomNavTab.SUNNAH -> SunnahLanternIcon(tint = contentColor, filled = selected, size = 21.dp)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.labelBengali,
                            color = contentColor,
                            fontSize = if (tab == BottomNavTab.HADITH) 9.5.sp else 11.sp,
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
}
