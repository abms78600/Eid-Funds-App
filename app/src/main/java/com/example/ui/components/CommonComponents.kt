package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppStrings
import com.example.domain.AppTab
import com.example.domain.EidLedger
import com.example.domain.SyncStatus
import com.example.ui.theme.BrandCreditTextStyle
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedBg
import com.example.ui.theme.DarkText
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.DeepIslamicGreenDark
import com.example.ui.theme.DeepIslamicGreenMid
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldBright
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.SyncErrorRed
import com.example.ui.theme.SyncOfflineSlate
import com.example.ui.theme.SyncPendingGold
import com.example.ui.theme.SyncSuccessGreen

/**
 * Custom crisp vector crescent moon + subtle star drawn directly on Compose Canvas.
 */
@Composable
fun CrescentMoonIcon(
    size: Dp = 28.dp,
    tint: Color = PremiumGold,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val outer = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            center = Offset(w * 0.48f, h * 0.50f),
                            radius = w * 0.42f
                        )
                    )
                }
                val inner = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            center = Offset(w * 0.62f, h * 0.41f),
                            radius = w * 0.35f
                        )
                    )
                }
                val crescent = Path().apply {
                    op(outer, inner, PathOperation.Difference)
                }
                val sx = w * 0.72f
                val sy = h * 0.30f
                val rOuter = w * 0.11f
                val rInner = w * 0.04f
                val star = Path().apply {
                    moveTo(sx, sy - rOuter)
                    lineTo(sx + rInner, sy - rInner)
                    lineTo(sx + rOuter, sy)
                    lineTo(sx + rInner, sy + rInner)
                    lineTo(sx, sy + rOuter)
                    lineTo(sx - rInner, sy + rInner)
                    lineTo(sx - rOuter, sy)
                    lineTo(sx - rInner, sy - rInner)
                    close()
                }
                onDrawBehind {
                    drawPath(crescent, color = tint)
                    drawPath(star, color = tint)
                }
            }
    )
}

@Composable
fun BrandHeader(
    strings: AppStrings,
    selectedEid: EidLedger?,
    syncStatus: SyncStatus,
    isPinEnabled: Boolean,
    onToggleLanguage: () -> Unit,
    onLockClick: () -> Unit,
    onOpenEidSelector: () -> Unit,
    onOpenBackupSheet: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DeepIslamicGreen,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DeepIslamicGreenDark, DeepIslamicGreen, DeepIslamicGreenMid)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            // Top Brand Row + Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.4.dp, PremiumGold.copy(alpha = 0.75f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        CrescentMoonIcon(size = 26.dp, tint = PremiumGoldBright)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.titleMedium,
                            color = CardWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.madeBy,
                            style = BrandCreditTextStyle,
                            color = PremiumGoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    // Language Toggle (48.dp touch target)
                    IconButton(
                        onClick = onToggleLanguage,
                        modifier = Modifier.testTag("header_language_toggle")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = strings.languageToggleLabel,
                                    tint = PremiumGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = strings.languageToggleLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CardWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Quick App Lock Button (48.dp touch target)
                    IconButton(
                        onClick = onLockClick,
                        modifier = Modifier.testTag("header_lock_button")
                    ) {
                        Icon(
                            imageVector = if (isPinEnabled) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = strings.lockIconDescription,
                            tint = if (isPinEnabled) PremiumGold else CardWhite.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Settings / Backup / Export Button (48.dp touch target)
                    IconButton(
                        onClick = onOpenBackupSheet,
                        modifier = Modifier.testTag("header_backup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Backup,
                            contentDescription = strings.backupAndReports,
                            tint = CardWhite,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }
            }

            // Bottom Row: Active Eid Dropdown + Sync Indicator Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onOpenEidSelector,
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("eid_selector_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            CrescentMoonIcon(size = 16.dp, tint = PremiumGold)
                            Text(
                                text = selectedEid?.name ?: strings.noEidYet,
                                style = MaterialTheme.typography.labelLarge,
                                color = CardWhite,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = strings.selectEidTitle,
                            tint = PremiumGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                SyncStatusBadge(
                    status = syncStatus,
                    label = strings.syncLabel(syncStatus),
                    onClick = onOpenBackupSheet
                )
            }
            }
            // Subtle ornamental gold hairline accent along bottom of header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PremiumGold.copy(alpha = 0.15f),
                                PremiumGold.copy(alpha = 0.85f),
                                PremiumGold.copy(alpha = 0.15f)
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun SyncStatusBadge(
    status: SyncStatus,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val (bgColor, dotColor, icon) = when (status) {
        SyncStatus.SAVED_LOCALLY -> Triple(
            SyncSuccessGreen.copy(alpha = 0.22f),
            SyncSuccessGreen,
            Icons.Rounded.CloudDone
        )
        SyncStatus.SAVING -> Triple(
            SyncPendingGold.copy(alpha = 0.24f),
            SyncPendingGold,
            Icons.Rounded.CloudSync
        )
        SyncStatus.OFFLINE_LOCAL -> Triple(
            SyncOfflineSlate.copy(alpha = 0.38f),
            Color(0xFFE2E8F0),
            Icons.Rounded.CloudOff
        )
        SyncStatus.BACKUP_PENDING -> Triple(
            SyncPendingGold.copy(alpha = 0.24f),
            PremiumGoldBright,
            Icons.Rounded.Schedule
        )
        SyncStatus.ERROR -> Triple(
            SyncErrorRed.copy(alpha = 0.25f),
            Color(0xFFFCA5A5),
            Icons.Rounded.ErrorOutline
        )
    }

    val animatedBg by animateColorAsState(bgColor, tween(250), label = "syncBg")

    val clickableModifier = if (onClick != null) {
        modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = clickableModifier,
        shape = RoundedCornerShape(14.dp),
        color = animatedBg,
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = dotColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CardWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EidBottomNavigationBar(
    activeTab: AppTab,
    strings: AppStrings,
    onSelectTab: (AppTab) -> Unit
) {
    Surface(
        shadowElevation = 10.dp,
        color = CardWhite,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = SubtleDivider, thickness = 1.dp)
            NavigationBar(
                containerColor = CardWhite,
                windowInsets = WindowInsets.navigationBars,
                tonalElevation = 0.dp
            ) {
                val items = listOf(
                    Triple(AppTab.DASHBOARD, strings.navDashboard, Pair(Icons.Rounded.Assessment, Icons.Outlined.Assessment)),
                    Triple(AppTab.RECORDS, strings.navRecords, Pair(Icons.Rounded.FormatListBulleted, Icons.Outlined.FormatListBulleted)),
                    Triple(AppTab.ENTRY, strings.navEntry, Pair(Icons.Rounded.EditNote, Icons.Outlined.EditNote))
                )
                items.forEach { (tab, label, icons) ->
                    val selected = activeTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectTab(tab) },
                        icon = {
                            Icon(
                                imageVector = if (selected) icons.first else icons.second,
                                contentDescription = label,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DeepIslamicGreen,
                            selectedTextColor = DeepIslamicGreen,
                            indicatorColor = SoftMint,
                            unselectedIconColor = MutedText,
                            unselectedTextColor = MutedText
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
fun EidNavigationRail(
    activeTab: AppTab,
    strings: AppStrings,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationRail(
        containerColor = CardWhite,
        modifier = Modifier.padding(top = 8.dp)
    ) {
        val items = listOf(
            Triple(AppTab.DASHBOARD, strings.navDashboard, Pair(Icons.Rounded.Assessment, Icons.Outlined.Assessment)),
            Triple(AppTab.RECORDS, strings.navRecords, Pair(Icons.Rounded.FormatListBulleted, Icons.Outlined.FormatListBulleted)),
            Triple(AppTab.ENTRY, strings.navEntry, Pair(Icons.Rounded.EditNote, Icons.Outlined.EditNote))
        )
        items.forEach { (tab, label, icons) ->
            val selected = activeTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label
                    )
                },
                label = { Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = DeepIslamicGreen,
                    selectedTextColor = DeepIslamicGreen,
                    indicatorColor = SoftMint,
                    unselectedIconColor = MutedText,
                    unselectedTextColor = MutedText
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EidSelectorSheet(
    eids: List<EidLedger>,
    selectedEidId: String?,
    strings: AppStrings,
    onSelectEid: (String) -> Unit,
    onAddEid: (String) -> Unit,
    onRenameEid: (String, String) -> Unit,
    onDeleteEid: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAddDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<EidLedger?>(null) }
    var deleteTarget by remember { mutableStateOf<EidLedger?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.selectEidTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepIslamicGreen,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepIslamicGreen,
                        contentColor = CardWhite
                    ),
                    modifier = Modifier.testTag("add_new_eid_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp), tint = PremiumGold)
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addNewEid, style = MaterialTheme.typography.labelMedium)
                }
            }

            if (eids.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftMint,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.createFirstEidSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedText,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(eids, key = { it.id }) { eid ->
                        val isSelected = eid.id == selectedEidId
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) SoftMint else CardWhite,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) EmeraldGreen else SubtleDivider
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectEid(eid.id)
                                    onDismiss()
                                }
                                .testTag("eid_item_${eid.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CrescentMoonIcon(
                                    size = 20.dp,
                                    tint = if (isSelected) PremiumGold else MutedText.copy(alpha = 0.6f)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = eid.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) DeepIslamicGreen else DarkText,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldGreen,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .padding(end = 2.dp)
                                    )
                                }
                                IconButton(onClick = { renameTarget = eid }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = strings.renameEid,
                                        tint = EmeraldGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = { deleteTarget = eid }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = strings.deleteEid,
                                        tint = DangerRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        EidNameDialog(
            title = strings.addNewEid,
            initialName = "",
            strings = strings,
            onConfirm = { newName ->
                onAddEid(newName)
                showAddDialog = false
                onDismiss()
            },
            onDismiss = { showAddDialog = false }
        )
    }

    renameTarget?.let { target ->
        EidNameDialog(
            title = strings.renameEid,
            initialName = target.name,
            strings = strings,
            onConfirm = { updated ->
                onRenameEid(target.id, updated)
                renameTarget = null
            },
            onDismiss = { renameTarget = null }
        )
    }

    deleteTarget?.let { target ->
        ConfirmActionDialog(
            title = strings.deleteEidConfirmTitle,
            message = "${target.name}\n\n${strings.deleteEidConfirmMessage}",
            confirmLabel = strings.delete,
            cancelLabel = strings.cancel,
            isDestructive = true,
            onConfirm = {
                onDeleteEid(target.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun EidNameDialog(
    title: String,
    initialName: String,
    strings: AppStrings,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CrescentMoonIcon(size = 20.dp, tint = PremiumGold)
                Text(title, style = MaterialTheme.typography.titleLarge, color = DeepIslamicGreen)
            }
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    if (it.length <= 80) {
                        name = it
                        showError = false
                    }
                },
                label = { Text(strings.eidNameLabel) },
                placeholder = { Text(strings.eidNameHint) },
                singleLine = true,
                isError = showError,
                supportingText = if (showError) {
                    { Text(strings.eidNameRequired, color = DangerRed) }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldGreen,
                    focusedLabelColor = DeepIslamicGreen,
                    cursorColor = DeepIslamicGreen
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("eid_name_input")
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        showError = true
                    } else {
                        onConfirm(trimmed)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                modifier = Modifier.testTag("eid_name_confirm_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = MutedText)
            }
        }
    )
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmLabel: String,
    cancelLabel: String,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = if (isDestructive) DangerRed else DeepIslamicGreen
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = DarkText
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) DangerRed else DeepIslamicGreen,
                    contentColor = CardWhite
                ),
                modifier = Modifier.testTag("dialog_confirm_button")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(cancelLabel, color = MutedText)
            }
        }
    )
}

@Composable
fun BrandedSplashOverlay(strings: AppStrings) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepIslamicGreenDark, DeepIslamicGreen, EmeraldGreen)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.5.dp, PremiumGold.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(2.dp, PremiumGold.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CrescentMoonIcon(size = 56.dp, tint = PremiumGoldBright)
                }
            }
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.headlineMedium,
                color = CardWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = strings.splashTagline,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.6f))
            ) {
                Text(
                    text = strings.madeBy,
                    style = BrandCreditTextStyle.copy(fontSize = 13.sp),
                    color = PremiumGoldBright,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
        }
    }
}
