package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.AtmosphericScreenBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.PremiumDarkGradientCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkSecondaryText
import com.example.ui.theme.ObsidianEspresso
import com.example.ui.theme.PureWhite

@Composable
fun JummahScreen(
    onOpenJummahChecklist: () -> Unit,
    onOpenSurahKahf: () -> Unit,
    modifier: Modifier = Modifier
) {
    AtmosphericScreenBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 2.dp)) {
                    Text(
                        text = "জুমআ",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        modifier = Modifier.testTag("jummah_screen_title")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "পবিত্র জুমার দিনের সুন্নাত, আমল ও সূরা আল-কাহফ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.84f)
                    )
                }
            }

            item {
                PremiumDarkGradientCard(
                    cornerRadius = 26.dp,
                    contentPadding = 20.dp,
                    onClick = onOpenJummahChecklist,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jummah_checklist_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ChampagneGold.copy(alpha = 0.18f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Checklist,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ChampagneGold
                            ) {
                                Text(
                                    text = "সুন্নাত ও দলিল",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ObsidianEspresso,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "জুমার দিনের করণীয়",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "জুমার দিনের ২৫টি গুরুত্বপূর্ণ সুন্নতসমূহ ও সহীহ দলিলসমূহ পড়ুন",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkSecondaryText
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "জুমার দিনের করণীয় দেখুন",
                            tint = ChampagneGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            item {
                LiquidGlassCard(
                    cornerRadius = 26.dp,
                    onClick = onOpenSurahKahf,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jummah_surah_kahf_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ChampagneGold.copy(alpha = 0.18f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoStories,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Mosque,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "ইন-অ্যাপ কুরআন রিডার",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGold
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = "সূরা কাহফ পড়ুন",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "জুমার দিন সূরা আল-কাহফ পাঠ করলে দুই জুমার মধ্যবর্তী সময়ে আলোকিত হয়।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkSecondaryText
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "সূরা কাহফ পড়ুন",
                            tint = ChampagneGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}
