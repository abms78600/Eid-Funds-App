package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AppStrings
import com.example.domain.BackupSettingsState
import com.example.domain.ValidatedBackup
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkText
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SubtleDivider
import com.example.ui.theme.SyncOfflineSlate
import com.example.ui.theme.SyncPendingGold
import com.example.ui.theme.SyncSuccessGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreSheet(
    strings: AppStrings,
    isPinEnabled: Boolean,
    isOnline: Boolean,
    isBackingUp: Boolean,
    backupSettings: BackupSettingsState,
    hasSelectedEid: Boolean,
    onSetupPin: () -> Unit,
    onChangePin: () -> Unit,
    onDisablePin: () -> Unit,
    onLockNow: () -> Unit,
    onToggleAutoBackup: (Boolean) -> Unit,
    onLinkBackupFolder: () -> Unit,
    onUnlinkBackupFolder: () -> Unit,
    onBackupNow: () -> Unit,
    onRestoreLocalAutoBackup: () -> Unit,
    onBackupCurrentEid: () -> Unit,
    onBackupAllEids: () -> Unit,
    onRestoreBackup: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onSharePdfWhatsApp: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val lastBackupFormatted = remember(backupSettings.lastBackupTimeMillis, strings.autoBackupNever) {
        if (backupSettings.lastBackupTimeMillis <= 0L) {
            strings.autoBackupNever
        } else {
            val formatted = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
                .format(Date(backupSettings.lastBackupTimeMillis))
            "${strings.autoBackupLastPrefix} $formatted (${backupSettings.lastBackupRecordCount})"
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.backupSheetTitle,
                style = MaterialTheme.typography.titleLarge,
                color = DeepIslamicGreen,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = strings.backupSheetSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MutedText
            )

            Spacer(Modifier.height(2.dp))

            // Offline Local Storage & Auto-Backup Card
            val (statusIcon, statusTint, statusHint) = when {
                !isOnline -> Triple(Icons.Rounded.CloudOff, SyncOfflineSlate, strings.autoBackupOfflineHint)
                backupSettings.pendingAutoBackup -> Triple(Icons.Rounded.Schedule, SyncPendingGold, strings.autoBackupPendingHint)
                else -> Triple(Icons.Rounded.CloudDone, SyncSuccessGreen, strings.autoBackupOnlineHint)
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SoftMint,
                border = BorderStroke(
                    width = 1.2.dp,
                    color = if (isOnline && !backupSettings.pendingAutoBackup) EmeraldGreen else MintBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auto_backup_settings_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DeepIslamicGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isBackingUp) Icons.Rounded.CloudSync else statusIcon,
                                contentDescription = null,
                                tint = if (isBackingUp) PremiumGold else statusTint,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.autoBackupSectionTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepIslamicGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = statusHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedText
                            )
                        }
                    }

                    Text(
                        text = lastBackupFormatted,
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepIslamicGreen,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.autoBackupToggleLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = DarkText,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = backupSettings.autoBackupEnabled,
                            onCheckedChange = onToggleAutoBackup,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PremiumGold,
                                checkedTrackColor = DeepIslamicGreen
                            ),
                            modifier = Modifier.testTag("auto_backup_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            tint = if (backupSettings.linkedFolderUri != null) EmeraldGreen else MutedText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (backupSettings.linkedFolderUri != null) {
                                strings.autoBackupFolderLinked
                            } else {
                                strings.autoBackupFolderNotLinked
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (backupSettings.linkedFolderUri != null) EmeraldGreen else MutedText,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onDismiss(); onBackupNow() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("auto_backup_now_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudSync,
                                contentDescription = null,
                                tint = PremiumGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(strings.autoBackupNowAction, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }

                        if (backupSettings.linkedFolderUri == null) {
                            OutlinedButton(
                                onClick = { onDismiss(); onLinkBackupFolder() },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, EmeraldGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("link_backup_folder_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CreateNewFolder,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = strings.autoBackupLinkFolder,
                                    color = EmeraldGreen,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = onUnlinkBackupFolder,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("unlink_backup_folder_button")
                            ) {
                                Text(strings.autoBackupRemoveFolder, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { onDismiss(); onRestoreLocalAutoBackup() },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MintBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("restore_local_snapshot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Restore,
                            contentDescription = null,
                            tint = DeepIslamicGreen,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.autoBackupRestoreLocalSnapshot,
                            color = DeepIslamicGreen,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // App Lock (PIN Security) Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SoftMint,
                border = BorderStroke(1.2.dp, if (isPinEnabled) EmeraldGreen else MintBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("app_lock_settings_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isPinEnabled) DeepIslamicGreen else CardWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPinEnabled) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                contentDescription = null,
                                tint = if (isPinEnabled) PremiumGold else MutedText,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.lockSectionTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepIslamicGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPinEnabled) strings.lockStatusOn else strings.lockStatusOff,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedText
                            )
                        }
                    }

                    if (!isPinEnabled) {
                        Button(
                            onClick = { onDismiss(); onSetupPin() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepIslamicGreen,
                                contentColor = CardWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("enable_pin_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = PremiumGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.lockEnableAction, style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onDismiss(); onLockNow() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("lock_now_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = PremiumGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(strings.lockNowAction, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onDismiss(); onChangePin() },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, EmeraldGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("change_pin_button")
                            ) {
                                Text(
                                    text = strings.lockChangePinAction,
                                    color = EmeraldGreen,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { onDismiss(); onDisablePin() },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("disable_pin_button")
                        ) {
                            Text(strings.lockDisableAction, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            HorizontalDivider(color = SubtleDivider, modifier = Modifier.padding(vertical = 4.dp))

            // Reports & Sharing
            ActionTile(
                icon = Icons.Rounded.Share,
                iconBg = Color(0xFFDCFCE7),
                iconTint = Color(0xFF15803D),
                title = strings.sharePdfWhatsApp,
                enabled = hasSelectedEid,
                testTag = "share_pdf_whatsapp_button",
                onClick = { onDismiss(); onSharePdfWhatsApp() }
            )
            ActionTile(
                icon = Icons.Rounded.PictureAsPdf,
                iconBg = Color(0xFFFEE2E2),
                iconTint = Color(0xFFB91C1C),
                title = strings.exportPdf,
                enabled = hasSelectedEid,
                testTag = "export_pdf_button",
                onClick = { onDismiss(); onExportPdf() }
            )
            ActionTile(
                icon = Icons.Rounded.Description,
                iconBg = SoftMint,
                iconTint = EmeraldGreen,
                title = strings.exportCsv,
                enabled = hasSelectedEid,
                testTag = "export_csv_button",
                onClick = { onDismiss(); onExportCsv() }
            )

            HorizontalDivider(color = SubtleDivider, modifier = Modifier.padding(vertical = 4.dp))

            // Backup & Restore Files
            ActionTile(
                icon = Icons.Rounded.CloudDownload,
                iconBg = SoftMint,
                iconTint = DeepIslamicGreen,
                title = strings.backupCurrentEid,
                enabled = hasSelectedEid,
                testTag = "backup_current_eid_button",
                onClick = { onDismiss(); onBackupCurrentEid() }
            )
            ActionTile(
                icon = Icons.Rounded.CloudUpload,
                iconBg = Color(0xFFFEF3C7),
                iconTint = Color(0xFFB45309),
                title = strings.backupAllEids,
                enabled = true,
                testTag = "backup_all_eids_button",
                onClick = { onDismiss(); onBackupAllEids() }
            )
            ActionTile(
                icon = Icons.Rounded.Restore,
                iconBg = Color(0xFFE0F2FE),
                iconTint = Color(0xFF0369A1),
                title = strings.restoreBackup,
                enabled = true,
                testTag = "restore_backup_button",
                onClick = { onDismiss(); onRestoreBackup() }
            )
        }
    }
}

@Composable
private fun ActionTile(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, SubtleDivider),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (enabled) iconBg else Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) iconTint else Color(0xFF94A3B8),
                    modifier = Modifier.size(21.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) DarkText else MutedText.copy(alpha = 0.6f),
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun RestoreConfirmDialog(
    backup: ValidatedBackup,
    strings: AppStrings,
    onMerge: () -> Unit,
    onReplace: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = strings.restoreConfirmTitle,
                style = MaterialTheme.typography.titleLarge,
                color = DeepIslamicGreen
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.restoreConfirmDetails(backup.eids.size, backup.totalRecords),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkText
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftMint,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        backup.eids.take(5).forEach { eid ->
                            Text(
                                text = "• ${eid.name} (${eid.records.size})",
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepIslamicGreen,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (backup.eids.size > 5) {
                            Text(
                                text = "+ ${backup.eids.size - 5} more...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedText
                            )
                        }
                    }
                }
                Button(
                    onClick = onMerge,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restore_merge_button")
                ) {
                    Text(strings.restoreConfirmMerge)
                }
                OutlinedButton(
                    onClick = onReplace,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DangerRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restore_replace_button")
                ) {
                    Text(strings.restoreConfirmReplace)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = MutedText)
            }
        }
    )
}
