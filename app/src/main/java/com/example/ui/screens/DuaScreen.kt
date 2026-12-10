package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DuaData
import com.example.data.model.DuaItem
import com.example.ui.components.PremiumDarkGradientCard
import com.example.ui.theme.Burgundy
import com.example.ui.theme.BurgundyRoseAccent
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSecondaryText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftCream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaScreen(
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    var expandedDuaId by rememberSaveable { mutableStateOf<Int?>(null) }
    var readingDua by remember { mutableStateOf<DuaItem?>(null) }

    val pageBackground = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(DarkBackground, Color(0xFF161214), DarkBackground)
        } else {
            listOf(CreamWhite, SoftCream, CreamWhite)
        }
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(pageBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "দুয়া",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }

        items(DuaData.duas, key = { it.id }) { dua ->
            val isExpanded = expandedDuaId == dua.id

            PremiumDarkGradientCard(
                cornerRadius = 24.dp,
                contentPadding = 18.dp,
                onClick = {
                    expandedDuaId = if (isExpanded) null else dua.id
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dua_card_${dua.id}")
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
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (isExpanded) {
                            Icons.Rounded.KeyboardArrowUp
                        } else {
                            Icons.Rounded.KeyboardArrowDown
                        },
                        contentDescription = if (isExpanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                        tint = BurgundyRoseAccent
                    )
                }

                if (!isExpanded) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dua.pronunciation,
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
                        HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "উচ্চারণ:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = BurgundyRoseAccent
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
                            color = BurgundyRoseAccent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = dua.meaning,
                            style = MaterialTheme.typography.bodyLarge,
                            lineHeight = 28.sp,
                            color = CreamWhite.copy(alpha = 0.90f)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { readingDua = dua },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = PureWhite,
                                    containerColor = Burgundy.copy(alpha = 0.85f)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("dua_read_full_${dua.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("সম্পূর্ণ পাঠ ভিউ")
                            }
                        }
                    }
                }
            }
        }
    }

    readingDua?.let { dua ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { readingDua = null },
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
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { readingDua = null },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "বন্ধ করুন"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                PremiumDarkGradientCard(
                    cornerRadius = 22.dp,
                    contentPadding = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "উচ্চারণ:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BurgundyRoseAccent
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

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "অর্থ:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dua.meaning,
                            fontSize = 17.sp,
                            lineHeight = 29.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
