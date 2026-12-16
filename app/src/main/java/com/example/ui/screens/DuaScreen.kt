package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DuaData
import com.example.data.model.DuaItem
import com.example.domain.calendar.BengaliNumbers
import com.example.ui.components.AtmosphericScreenBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.PremiumDarkGradientCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DarkSecondaryText
import com.example.ui.theme.ObsidianEspresso
import com.example.ui.theme.PureWhite

@Composable
fun DuaScreen(
    pinnedDuaIds: Set<Int> = emptySet(),
    onTogglePinDua: (Int) -> Unit = {},
    onOpenPinnedDuas: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var expandedDuaId by rememberSaveable { mutableStateOf<Int?>(null) }
    var readingDua by remember { mutableStateOf<DuaItem?>(null) }

    AtmosphericScreenBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .testTag("dua_list"),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 122.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "দুয়া",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureWhite,
                        modifier = Modifier.testTag("dua_screen_title")
                    )

                    Surface(
                        onClick = onOpenPinnedDuas,
                        shape = RoundedCornerShape(50),
                        color = Color(0x881A120E),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("open_pinned_duas_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (pinnedDuaIds.isNotEmpty()) {
                                    "পিন করা দোয়া (${BengaliNumbers.toBengaliDigits(pinnedDuaIds.size)})"
                                } else {
                                    "পিন করা দোয়া"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = PureWhite
                            )
                        }
                    }
                }
            }

            itemsIndexed(DuaData.duas, key = { _, dua -> dua.id }) { index, dua ->
                val isExpanded = expandedDuaId == dua.id
                val isPinned = dua.id in pinnedDuaIds

                DuaExpandableCard(
                    dua = dua,
                    isExpanded = isExpanded,
                    isPinned = isPinned,
                    staggerIndex = index,
                    pinButtonTag = "dua_pin_button_${dua.id}",
                    cardTag = "dua_card_${dua.id}",
                    readFullButtonTag = "dua_read_full_${dua.id}",
                    onCardClick = {
                        expandedDuaId = if (isExpanded) null else dua.id
                    },
                    onTogglePin = { onTogglePinDua(dua.id) },
                    onOpenFullReading = { readingDua = dua }
                )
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

@Composable
internal fun DuaExpandableCard(
    dua: DuaItem,
    isExpanded: Boolean,
    isPinned: Boolean,
    staggerIndex: Int,
    pinButtonTag: String,
    cardTag: String,
    readFullButtonTag: String,
    onCardClick: () -> Unit,
    onTogglePin: () -> Unit,
    onOpenFullReading: () -> Unit
) {
    PremiumDarkGradientCard(
        cornerRadius = 24.dp,
        contentPadding = 18.dp,
        floatStaggerIndex = staggerIndex,
        onClick = onCardClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(cardTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dua.heading,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PureWhite,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onTogglePin,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag(pinButtonTag)
            ) {
                Icon(
                    imageVector = if (isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                    contentDescription = if (isPinned) "পিন সরান" else "পিন করুন",
                    tint = if (isPinned) ChampagneGold else DarkSecondaryText,
                    modifier = Modifier.size(20.dp)
                )
            }
            Icon(
                imageVector = if (isExpanded) {
                    Icons.Rounded.KeyboardArrowUp
                } else {
                    Icons.Rounded.KeyboardArrowDown
                },
                contentDescription = if (isExpanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                tint = ChampagneGold
            )
        }

        if (!isExpanded && dua.previewText.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = dua.previewText,
                style = MaterialTheme.typography.bodyMedium,
                color = DarkSecondaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                Spacer(modifier = Modifier.height(12.dp))

                if (dua.body.isNotBlank()) {
                    Text(
                        text = dua.body,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 28.sp,
                        color = CreamWhite.copy(alpha = 0.96f)
                    )
                } else {
                    Text(
                        text = "উচ্চারণ:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dua.pronunciation,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 28.sp,
                        color = PureWhite
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "অর্থ:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dua.meaning,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 28.sp,
                        color = CreamWhite.copy(alpha = 0.92f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onOpenFullReading,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = ObsidianEspresso,
                            containerColor = ChampagneGold
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag(readFullButtonTag)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("সম্পূর্ণ পাঠ ভিউ", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DuaFullReadingSheet(
    dua: DuaItem,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 36.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dua.heading,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dua_sheet_pin_button_${dua.id}")
                ) {
                    Icon(
                        imageVector = if (isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                        contentDescription = if (isPinned) "পিন সরান" else "পিন করুন",
                        tint = if (isPinned) ChampagneGold else DarkSecondaryText
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "বন্ধ করুন",
                        tint = PureWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (dua.body.isNotBlank()) {
                PremiumDarkGradientCard(
                    cornerRadius = 22.dp,
                    contentPadding = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = dua.body,
                        fontSize = 18.sp,
                        lineHeight = 31.sp,
                        color = PureWhite
                    )
                }
            } else {
                PremiumDarkGradientCard(
                    cornerRadius = 22.dp,
                    contentPadding = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "উচ্চারণ:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = dua.pronunciation,
                        fontSize = 18.sp,
                        lineHeight = 31.sp,
                        color = PureWhite
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                LiquidGlassCard(
                    cornerRadius = 22.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "অর্থ:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = dua.meaning,
                        fontSize = 17.sp,
                        lineHeight = 29.sp,
                        color = CreamWhite
                    )
                }
            }
        }
    }
}
