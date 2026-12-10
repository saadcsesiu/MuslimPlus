package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.HadithEntity
import com.example.ui.components.PremiumDarkGradientCard
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.ProhibitedRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftCream

@Composable
fun HadithDetailScreen(
    hadith: HadithEntity?,
    onEdit: (existing: HadithEntity, newHeading: String, newBody: String) -> Unit,
    onDeleteConfirmed: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isDark = isSystemInDarkTheme()
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showEditSheet by remember { mutableStateOf(false) }

    val pageBackground = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(DarkBackground, Color(0xFF161214), DarkBackground)
        } else {
            listOf(CreamWhite, SoftCream, CreamWhite)
        }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(pageBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("hadith_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(id = R.string.cd_back),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "হাদিস বিস্তারিত",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (hadith != null) {
                Row {
                    IconButton(
                        onClick = { showEditSheet = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hadith_edit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(id = R.string.cd_edit_hadith),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hadith_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(id = R.string.cd_delete_hadith),
                            tint = ProhibitedRed
                        )
                    }
                }
            }
        }

        if (hadith != null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 36.dp)
            ) {
                item {
                    PremiumDarkGradientCard(
                        cornerRadius = 26.dp,
                        contentPadding = 20.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = hadith.heading,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 32.sp,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = hadith.body,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 17.sp,
                            lineHeight = 30.sp,
                            color = CreamWhite.copy(alpha = 0.94f)
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && hadith != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = RoundedCornerShape(26.dp),
            title = {
                Text(
                    text = "হাদিস মুছে ফেলবেন?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("এই হাদিসটি স্থায়ীভাবে মুছে ফেলা হবে। নিশ্চিত করতে 'মুছুন' চাপুন।")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteConfirmed(hadith.id)
                        onBack()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ProhibitedRed),
                    modifier = Modifier.testTag("confirm_delete_hadith")
                ) {
                    Text("মুছুন", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    if (showEditSheet && hadith != null) {
        HadithEditorBottomSheet(
            title = "হাদিস সম্পাদনা করুন",
            initialHeading = hadith.heading,
            initialBody = hadith.body,
            onDismiss = { showEditSheet = false },
            onSave = { newHeading, newBody ->
                onEdit(hadith, newHeading, newBody)
                showEditSheet = false
            }
        )
    }
}
