package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PdfHadisEntry
import com.example.domain.calendar.BengaliNumbers
import com.example.ui.components.AtmosphericScreenBackground
import com.example.ui.components.PremiumDarkGradientCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianEspresso
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmGoldSoft

@Composable
fun PdfHadisDetailScreen(
    entry: PdfHadisEntry?,
    totalCount: Int,
    onMarkRead: (Int) -> Unit,
    onNavigateEntry: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    // Mark as read strictly ONLY when the full-content screen opens
    LaunchedEffect(entry?.id) {
        if (entry != null) {
            onMarkRead(entry.id)
        }
    }

    AtmosphericScreenBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "হাদিস",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )

                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("hadis_detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(id = R.string.cd_back),
                        tint = PureWhite
                    )
                }
            }

            if (entry == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "হাদিসটি লোড হচ্ছে...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = PureWhite
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("hadis_detail_content"),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        PremiumDarkGradientCard(
                            cornerRadius = 28.dp,
                            contentPadding = 22.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ChampagneGold.copy(alpha = 0.20f)
                                ) {
                                    Text(
                                        text = "হাদিস ${BengaliNumbers.toBengaliDigits(entry.id)} / ${
                                            BengaliNumbers.toBengaliDigits(totalCount.coerceAtLeast(entry.id))
                                        }",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = ChampagneGold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ChampagneGold
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = ObsidianEspresso,
                                            modifier = Modifier.padding(end = 4.dp)
                                        )
                                        Text(
                                            text = "পঠিত",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = ObsidianEspresso
                                        )
                                    }
                                }
                            }

                            if (entry.section.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = entry.section,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (entry.title.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${entry.numberLabel} ${entry.title}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            val fullBody = if (entry.title.isBlank()) {
                                "${entry.numberLabel} ${entry.text}"
                            } else {
                                entry.text
                            }
                            Text(
                                text = fullBody,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 17.5.sp,
                                    lineHeight = 29.sp
                                ),
                                color = PureWhite,
                                modifier = Modifier.testTag("hadis_detail_text")
                            )

                            if (entry.reference.isNotBlank()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = entry.reference,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = WarmGoldSoft
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { if (entry.id > 1) onNavigateEntry(entry.id - 1) },
                                enabled = entry.id > 1,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "← পূর্ববর্তী",
                                    color = if (entry.id > 1) PureWhite else Color.White.copy(alpha = 0.35f)
                                )
                            }

                            OutlinedButton(
                                onClick = { if (entry.id < totalCount) onNavigateEntry(entry.id + 1) },
                                enabled = entry.id < totalCount,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "পরবর্তী →",
                                    color = if (entry.id < totalCount) ChampagneGold else Color.White.copy(alpha = 0.35f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
