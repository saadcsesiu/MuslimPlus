package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SunnahEntry
import com.example.ui.components.AtmosphericScreenBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.rememberAnimationsEnabled
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianEspresso
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmGoldSoft

@Composable
fun SunnahScreen(
    entries: List<SunnahEntry>,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    var expandedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val animationsEnabled = rememberAnimationsEnabled()

    AtmosphericScreenBackground(modifier = modifier) {
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ChampagneGold)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .testTag("sunnah_list"),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp)) {
                        Text(
                            text = "দৈনন্দিন জীবনের সুন্নাহ",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            modifier = Modifier.testTag("sunnah_screen_title")
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "প্রতিটি সুন্নাহ বিষয়ে ট্যাপ করে আমল ও রেফারেন্স দেখুন",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.84f)
                        )
                    }
                }

                items(entries, key = { it.id }) { entry ->
                    val isExpanded = expandedId == entry.id
                    LiquidGlassCard(
                        cornerRadius = 22.dp,
                        onClick = {
                            expandedId = if (isExpanded) null else entry.id
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sunnah_card_${entry.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ChampagneGold
                                ) {
                                    Text(
                                        text = entry.numberLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = ObsidianEspresso,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            }

                            Icon(
                                imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = if (isExpanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                                tint = ChampagneGold
                            )
                        }

                        if (animationsEnabled) {
                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                SunnahExpandedContent(entry = entry)
                            }
                        } else if (isExpanded) {
                            SunnahExpandedContent(entry = entry)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SunnahExpandedContent(entry: SunnahEntry) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
        Spacer(modifier = Modifier.height(10.dp))

        entry.points.forEach { bullet ->
            Text(
                text = bullet,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                color = PureWhite,
                modifier = Modifier.padding(vertical = 3.dp)
            )
        }

        if (entry.reference.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = entry.reference,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = WarmGoldSoft
            )
        }
    }
}
