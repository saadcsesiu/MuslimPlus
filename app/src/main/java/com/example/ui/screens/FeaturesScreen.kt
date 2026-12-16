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
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.NotificationsActive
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
import com.example.ui.components.FeaturesStarIcon
import com.example.ui.components.HomeMosqueIcon
import com.example.ui.components.PremiumDarkGradientCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkSecondaryText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmBrownBadge

@Composable
fun FeaturesScreen(
    onOpenNamazBasics: () -> Unit,
    onOpenNamazWaqtRakat: () -> Unit,
    onOpenFastingReminder: () -> Unit = {},
    onOpenAzanSettings: () -> Unit = {},
    onOpenQiblaCompass: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    AtmosphericScreenBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 122.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "ফিচার",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                )
            }

            item {
                PremiumDarkGradientCard(
                    cornerRadius = 26.dp,
                    contentPadding = 20.dp,
                    onClick = onOpenNamazBasics,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feature_namaz_basics")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = WarmBrownBadge,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                FeaturesStarIcon(
                                    tint = ChampagneGold,
                                    filled = true,
                                    size = 28.dp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "নামাজের প্রাথমিক বিষয়াবলী",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "আহকাম, আরকান, ওয়াজিব, সুন্নাত, মাকরুহ ও নামাজ ভঙ্গের কারণ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkSecondaryText
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = ChampagneGold
                        )
                    }
                }
            }

            item {
                PremiumDarkGradientCard(
                    cornerRadius = 26.dp,
                    contentPadding = 20.dp,
                    onClick = onOpenNamazWaqtRakat,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feature_namaz_waqt_rakat")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = WarmBrownBadge,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                HomeMosqueIcon(
                                    tint = ChampagneGold,
                                    filled = true,
                                    size = 28.dp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "নামাজের ওয়াক্ত ও রাকাত",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "সহী হাদিছ অনুসারে পাঁচ ওয়াক্ত নামাজের সময় ও রাকাত বিবরণ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkSecondaryText
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = ChampagneGold
                        )
                    }
                }
            }

            item {
                PremiumDarkGradientCard(
                    cornerRadius = 26.dp,
                    contentPadding = 20.dp,
                    onClick = onOpenFastingReminder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feature_fasting_reminder")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = WarmBrownBadge,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.NightsStay,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🌙 রোযার রিমাইন্ডার",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "আইয়ামে বীজ (১৩, ১৪, ১৫ হিজরী) ও সোম-বৃহস্পতিবারের নফল রোযার অগ্রিম রিমাইন্ডার",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkSecondaryText
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = ChampagneGold
                        )
                    }
                }
            }

            item {
                PremiumDarkGradientCard(
                    cornerRadius = 26.dp,
                    contentPadding = 20.dp,
                    onClick = onOpenAzanSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feature_azan_notifications")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = WarmBrownBadge,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "আযান ও নামাজের নোটিফিকেশন",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "লোকেশন অনুযায়ী ৫ ওয়াক্তের আযান, আলাদা নিয়ন্ত্রণ ও ভলিউম সেটিংস",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkSecondaryText
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = ChampagneGold
                        )
                    }
                }
            }

            item {
                PremiumDarkGradientCard(
                    cornerRadius = 26.dp,
                    contentPadding = 20.dp,
                    onClick = onOpenQiblaCompass,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feature_qibla_compass")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = WarmBrownBadge,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Explore,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "কিবলা কম্পাস",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "আপনার অবস্থান থেকে কাবা শরীফের সঠিক দিক ও ক্যালিব্রেশন গাইড",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkSecondaryText
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = ChampagneGold
                        )
                    }
                }
            }
        }
    }
}
