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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DuaData
import com.example.data.model.DuaItem
import com.example.domain.calendar.BengaliNumbers
import com.example.ui.components.AtmosphericScreenBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkSecondaryText
import com.example.ui.theme.PureWhite

@Composable
fun PinnedDuasScreen(
    pinnedDuaIds: Set<Int>,
    onTogglePinDua: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var expandedDuaId by rememberSaveable { mutableStateOf<Int?>(null) }
    var readingDua by remember { mutableStateOf<DuaItem?>(null) }

    val pinnedDuas = remember(pinnedDuaIds) {
        DuaData.duas.filter { it.id in pinnedDuaIds }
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
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("pinned_duas_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(id = R.string.cd_back),
                        tint = PureWhite
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "পিন করা দোয়া",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        modifier = Modifier.testTag("pinned_duas_title")
                    )
                    Text(
                        text = "মোট ${BengaliNumbers.toBengaliDigits(pinnedDuas.size)}টি পিন করা দোয়া",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold
                    )
                }
            }

            if (pinnedDuas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .testTag("pinned_duas_empty"),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PushPin,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "কোনো দোয়া পিন করা হয়নি",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "দুয়া তালিকা থেকে যেকোনো দোয়ার পিন আইকনে ট্যাপ করলে তা এখানে সংরক্ষিত থাকবে।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkSecondaryText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("pinned_duas_list"),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(pinnedDuas, key = { _, dua -> dua.id }) { index, dua ->
                        val isExpanded = expandedDuaId == dua.id
                        DuaExpandableCard(
                            dua = dua,
                            isExpanded = isExpanded,
                            isPinned = true,
                            staggerIndex = index,
                            pinButtonTag = "pinned_dua_unpin_${dua.id}",
                            cardTag = "pinned_dua_card_${dua.id}",
                            readFullButtonTag = "pinned_dua_read_full_${dua.id}",
                            onCardClick = {
                                expandedDuaId = if (isExpanded) null else dua.id
                            },
                            onTogglePin = { onTogglePinDua(dua.id) },
                            onOpenFullReading = { readingDua = dua }
                        )
                    }
                }
            }
        }
    }

    readingDua?.let { dua ->
        DuaFullReadingSheet(
            dua = dua,
            isPinned = dua.id in pinnedDuaIds,
            onTogglePin = { onTogglePinDua(dua.id) },
            onDismiss = { readingDua = null }
        )
    }
}
