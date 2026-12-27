package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.AccountingSummary
import com.example.domain.AppStrings
import com.example.domain.CategorySummary
import com.example.domain.CurrencyMath
import com.example.domain.EidLedger
import com.example.domain.FundCategory
import com.example.domain.SyncStatus
import com.example.ui.components.CrescentMoonIcon
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BrandCreditTextStyle
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CategoryMasjid
import com.example.ui.theme.CategoryMasjidBg
import com.example.ui.theme.CategoryNiamat
import com.example.ui.theme.CategoryNiamatBg
import com.example.ui.theme.CategoryQari
import com.example.ui.theme.CategoryQariBg
import com.example.ui.theme.CategorySufi
import com.example.ui.theme.CategorySufiBg
import com.example.ui.theme.DarkText
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.DeepIslamicGreenDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintTint
import com.example.ui.theme.MutedText
import com.example.ui.theme.NumericTextStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldBright
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.SyncOfflineSlate
import com.example.ui.theme.SyncPendingGold
import com.example.ui.theme.SyncSuccessGreen

@Composable
fun DashboardScreen(
    selectedEid: EidLedger?,
    summary: AccountingSummary,
    syncStatus: SyncStatus,
    strings: AppStrings,
    onCreateFirstEid: () -> Unit,
    onQuickAddRecord: () -> Unit,
    onViewAllRecords: () -> Unit,
    onSharePdfWhatsApp: () -> Unit,
    onOpenBackupSheet: () -> Unit
) {
    val previewHero = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_eid_hero_banner_1798392246179)
    } else null
    val previewEmpty = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_ledger_1798392246091)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        if (selectedEid == null) {
            // Onboarding prompt to create the first Eid ledger
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.5.dp, PremiumGold.copy(alpha = 0.55f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_empty_ledger_1798392246091,
                                contentDescription = strings.createFirstEidTitle,
                                placeholder = previewEmpty,
                                error = previewEmpty,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(RoundedCornerShape(20.dp))
                            )
                            Text(
                                text = strings.createFirstEidTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = DeepIslamicGreen,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = strings.createFirstEidSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedText,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onCreateFirstEid,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DeepIslamicGreen,
                                    contentColor = CardWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("create_first_eid_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = PremiumGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.addNewEid,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenBackupSheet,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, EmeraldGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Backup,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(strings.restoreBackup, color = EmeraldGreen)
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Grand Total Banner Card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grand_total_card"),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.5.dp, PremiumGold.copy(alpha = 0.72f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepIslamicGreen)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = R.drawable.img_eid_hero_banner_1798392246179,
                                contentDescription = null,
                                placeholder = previewHero,
                                error = previewHero,
                                contentScale = ContentScale.Crop,
                                alpha = 0.32f,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                DeepIslamicGreenDark.copy(alpha = 0.90f),
                                                DeepIslamicGreen.copy(alpha = 0.80f),
                                                EmeraldGreen.copy(alpha = 0.65f)
                                            )
                                        )
                                    )
                            )
                            // Ornamental top gold shimmer line
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .align(Alignment.TopCenter)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                PremiumGoldBright,
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = Color.White.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.55f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            CrescentMoonIcon(size = 14.dp, tint = PremiumGold)
                                            Text(
                                                text = selectedEid.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = CardWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = PremiumGold.copy(alpha = 0.22f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Groups,
                                                contentDescription = strings.totalRegisteredPeople,
                                                tint = PremiumGold,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "${summary.totalPeople}",
                                                style = NumericTextStyle.copy(
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = CardWhite
                                            )
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = strings.grandTotal,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = CurrencyMath.formatPkr(summary.grandTotalPaisa),
                                        style = NumericTextStyle.copy(
                                            fontSize = 34.sp,
                                            lineHeight = 40.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = PremiumGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("grand_total_amount")
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.13f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = strings.totalRegisteredPeople,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CardWhite.copy(alpha = 0.92f)
                                        )
                                        Text(
                                            text = "${summary.totalPeople} ${strings.peopleCountSuffix}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CardWhite,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.testTag("total_people_count")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Compact Offline Local Storage & Auto-Backup Status Strip
                item {
                    val (stripIcon, stripTint, stripText) = when (syncStatus) {
                        SyncStatus.OFFLINE_LOCAL -> Triple(Icons.Rounded.CloudOff, SyncOfflineSlate, strings.autoBackupOfflineHint)
                        SyncStatus.BACKUP_PENDING -> Triple(Icons.Rounded.Schedule, SyncPendingGold, strings.autoBackupPendingHint)
                        SyncStatus.SAVING -> Triple(Icons.Rounded.CloudDone, SyncPendingGold, strings.statusSaving)
                        else -> Triple(Icons.Rounded.CloudDone, SyncSuccessGreen, strings.autoBackupOnlineHint)
                    }
                    Surface(
                        onClick = onOpenBackupSheet,
                        shape = RoundedCornerShape(16.dp),
                        color = MintTint,
                        border = BorderStroke(1.dp, MintBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_backup_status_strip")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(DeepIslamicGreen.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = stripIcon,
                                    contentDescription = null,
                                    tint = stripTint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = stripText,
                                style = MaterialTheme.typography.bodySmall,
                                color = DarkText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = strings.backupAndReports,
                                tint = MutedText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Section Title: Category Breakdown
                item {
                    Text(
                        text = strings.categoryBreakdown,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepIslamicGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }

                // 4 Category Cards (2x2 on all standard phones, clean spacing)
                item {
                    val cats = summary.categories
                    if (cats.size == 4) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CategoryAccountingCard(
                                    item = cats[0],
                                    strings = strings,
                                    modifier = Modifier.weight(1f)
                                )
                                CategoryAccountingCard(
                                    item = cats[1],
                                    strings = strings,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CategoryAccountingCard(
                                    item = cats[2],
                                    strings = strings,
                                    modifier = Modifier.weight(1f)
                                )
                                CategoryAccountingCard(
                                    item = cats[3],
                                    strings = strings,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Quick Actions Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onQuickAddRecord,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepIslamicGreen,
                                contentColor = CardWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("dashboard_quick_add_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = PremiumGold,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.quickAddRecord,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = onSharePdfWhatsApp,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, EmeraldGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldGreen),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("dashboard_share_whatsapp_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.shareSummary,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // View All Records subtle link card
                item {
                    Surface(
                        onClick = onViewAllRecords,
                        shape = RoundedCornerShape(16.dp),
                        color = SoftMint,
                        border = BorderStroke(1.dp, MintBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_view_records_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FormatListBulleted,
                                    contentDescription = null,
                                    tint = DeepIslamicGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = strings.viewAllRecords,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepIslamicGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "${summary.totalPeople}",
                                style = NumericTextStyle.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = EmeraldGreen
                            )
                        }
                    }
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SoftMint,
                            border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = strings.footerCredit,
                                style = BrandCreditTextStyle,
                                color = DeepIslamicGreen,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryAccountingCard(
    item: CategorySummary,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val (accent, bg, icon) = categoryVisuals(item.category)
    val animatedProgress by animateFloatAsState(
        targetValue = (item.percentage / 100.0).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "catProgress"
    )

    Card(
        modifier = modifier.testTag("category_card_${item.category.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, SubtleDivider),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top subtle colored accent stripe for crisp financial hierarchy
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(accent, accent.copy(alpha = 0.45f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = strings.categoryLabel(item.category, forDashboard = true),
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = bg
                    ) {
                        Text(
                            text = CurrencyMath.formatPercent(item.percentage),
                            style = NumericTextStyle.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = strings.categoryLabel(item.category, forDashboard = true),
                        style = MaterialTheme.typography.titleSmall,
                        color = DarkText,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = CurrencyMath.formatPkr(item.amountPaisa),
                        style = NumericTextStyle.copy(
                            fontSize = 18.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Visual Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(bg)
                ) {
                    if (animatedProgress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(accent, accent.copy(alpha = 0.72f))
                                    )
                                )
                        )
                    }
                }

                Text(
                    text = "${item.donorCount} ${strings.contributorsShort}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText,
                    maxLines = 1
                )
            }
        }
    }
}

fun categoryVisuals(category: FundCategory): Triple<Color, Color, ImageVector> = when (category) {
    FundCategory.MASJID -> Triple(CategoryMasjid, CategoryMasjidBg, Icons.Rounded.Mosque)
    FundCategory.QARI -> Triple(CategoryQari, CategoryQariBg, Icons.Rounded.MenuBook)
    FundCategory.SUFI_RAFIQ -> Triple(CategorySufi, CategorySufiBg, Icons.Rounded.Handshake)
    FundCategory.NIAMAT -> Triple(CategoryNiamat, CategoryNiamatBg, Icons.Rounded.Celebration)
}
