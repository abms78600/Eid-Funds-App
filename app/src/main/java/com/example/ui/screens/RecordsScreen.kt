package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.domain.AppStrings
import com.example.domain.ContributionRecord
import com.example.domain.CurrencyMath
import com.example.domain.FundCategory
import com.example.domain.SortOption
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CategoryMasjid
import com.example.ui.theme.CategoryMasjidBg
import com.example.ui.theme.CategoryNiamat
import com.example.ui.theme.CategoryNiamatBg
import com.example.ui.theme.CategoryQari
import com.example.ui.theme.CategoryQariBg
import com.example.ui.theme.CategorySufi
import com.example.ui.theme.CategorySufiBg
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkText
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.NumericTextStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SubtleDivider

@Composable
fun RecordsScreen(
    records: List<ContributionRecord>,
    totalRecordsCount: Int,
    hasSelectedEid: Boolean,
    searchQuery: String,
    sortOption: SortOption,
    strings: AppStrings,
    onSearchChange: (String) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onEditRecord: (ContributionRecord) -> Unit,
    onDeleteRecord: (ContributionRecord) -> Unit,
    onGoToEntry: () -> Unit,
    onCreateFirstEid: () -> Unit
) {
    var detailRecord by remember { mutableStateOf<ContributionRecord?>(null) }
    var deleteTarget by remember { mutableStateOf<ContributionRecord?>(null) }

    val previewEmpty = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_ledger_1798392246091)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            // Title + Total Registered Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.recordsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepIslamicGreen,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftMint,
                    border = BorderStroke(1.dp, MintBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = DeepIslamicGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$totalRecordsCount ${strings.peopleCountSuffix}",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepIslamicGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Instant Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = strings.searchPlaceholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedText
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = EmeraldGreen
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.clearSearch,
                                tint = MutedText
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardWhite,
                    unfocusedContainerColor = CardWhite,
                    focusedBorderColor = EmeraldGreen,
                    unfocusedBorderColor = MintBorder,
                    cursorColor = DeepIslamicGreen
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("records_search_input")
            )

            Spacer(Modifier.height(8.dp))

            // Sort Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val options = listOf(
                    SortOption.RECENT to strings.sortRecent,
                    SortOption.NAME_ASC to strings.sortName,
                    SortOption.AMOUNT_DESC to strings.sortHighest,
                    SortOption.AMOUNT_ASC to strings.sortLowest
                )
                options.forEach { (opt, label) ->
                    val selected = sortOption == opt
                    FilterChip(
                        selected = selected,
                        onClick = { onSortChange(opt) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepIslamicGreen,
                            selectedLabelColor = CardWhite,
                            containerColor = CardWhite,
                            labelColor = MutedText
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MintBorder,
                            selectedBorderColor = DeepIslamicGreen
                        ),
                        modifier = Modifier.testTag("sort_chip_${opt.name.lowercase()}")
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (!hasSelectedEid) {
                EmptyStateCard(
                    title = strings.createFirstEidTitle,
                    subtitle = strings.createFirstEidSubtitle,
                    actionLabel = strings.addNewEid,
                    previewPainter = previewEmpty,
                    onAction = onCreateFirstEid
                )
            } else if (records.isEmpty()) {
                if (totalRecordsCount == 0) {
                    EmptyStateCard(
                        title = strings.emptyRecordsTitle,
                        subtitle = strings.emptyRecordsSubtitle,
                        actionLabel = strings.quickAddRecord,
                        previewPainter = previewEmpty,
                        onAction = onGoToEntry
                    )
                } else {
                    EmptyStateCard(
                        title = strings.noSearchMatchesTitle,
                        subtitle = strings.noSearchMatchesSubtitle,
                        actionLabel = strings.clearSearch,
                        previewPainter = previewEmpty,
                        onAction = { onSearchChange("") }
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(records, key = { it.id }) { record ->
                        PersonRecordCard(
                            record = record,
                            strings = strings,
                            onClick = { detailRecord = record },
                            onEdit = { onEditRecord(record) },
                            onDelete = { deleteTarget = record }
                        )
                    }
                }
            }
        }
    }

    detailRecord?.let { rec ->
        RecordDetailSheet(
            record = rec,
            strings = strings,
            onEdit = {
                detailRecord = null
                onEditRecord(rec)
            },
            onDelete = {
                detailRecord = null
                deleteTarget = rec
            },
            onDismiss = { detailRecord = null }
        )
    }

    deleteTarget?.let { target ->
        ConfirmActionDialog(
            title = strings.deleteRecordConfirmTitle,
            message = "${target.personName} (${CurrencyMath.formatPkr(target.computedTotalPaisa())})\n\n${strings.deleteRecordConfirmMessage}",
            confirmLabel = strings.delete,
            cancelLabel = strings.cancel,
            isDestructive = true,
            onConfirm = {
                onDeleteRecord(target)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun PersonRecordCard(
    record: ContributionRecord,
    strings: AppStrings,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val total = record.computedTotalPaisa()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("record_card_${record.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, SubtleDivider),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val initial = record.personName.trim().firstOrNull()?.uppercase() ?: "•"
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(DeepIslamicGreen)
                        .border(1.5.dp, PremiumGold.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.titleMedium,
                        color = PremiumGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = record.personName,
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SoftMint
                    ) {
                        Text(
                            text = CurrencyMath.formatPkr(total),
                            style = NumericTextStyle.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = DeepIslamicGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_record_${record.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = strings.edit,
                        tint = EmeraldGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_record_${record.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = strings.delete,
                        tint = DangerRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            HorizontalDivider(color = SubtleDivider, thickness = 0.8.dp)

            // 4 individual category amount pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniCategoryChip(
                    label = strings.categoryMasjid,
                    amountPaisa = record.masjidPaisa,
                    color = CategoryMasjid,
                    bg = CategoryMasjidBg,
                    modifier = Modifier.weight(1f)
                )
                MiniCategoryChip(
                    label = strings.categoryQari,
                    amountPaisa = record.qariPaisa,
                    color = CategoryQari,
                    bg = CategoryQariBg,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniCategoryChip(
                    label = strings.categorySufiRafiq,
                    amountPaisa = record.sufiRafiqPaisa,
                    color = CategorySufi,
                    bg = CategorySufiBg,
                    modifier = Modifier.weight(1f)
                )
                MiniCategoryChip(
                    label = strings.categoryNiamatEntry,
                    amountPaisa = record.niamatPaisa,
                    color = CategoryNiamat,
                    bg = CategoryNiamatBg,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MiniCategoryChip(
    label: String,
    amountPaisa: Long,
    color: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = DarkText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = CurrencyMath.formatPkr(amountPaisa).removePrefix("Rs "),
                style = NumericTextStyle.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EmptyStateCard(
    title: String,
    subtitle: String,
    actionLabel: String,
    previewPainter: androidx.compose.ui.graphics.painter.Painter?,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 28.dp, start = 12.dp, end = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = R.drawable.img_empty_ledger_1798392246091,
            contentDescription = title,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(160.dp)
                .clip(RoundedCornerShape(24.dp))
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = DeepIslamicGreen,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedText,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = onAction,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
            modifier = Modifier.height(48.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(actionLabel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordDetailSheet(
    record: ContributionRecord,
    strings: AppStrings,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.recordDetailTitle,
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldGreen
            )
            Text(
                text = record.personName,
                style = MaterialTheme.typography.headlineSmall,
                color = DeepIslamicGreen,
                fontWeight = FontWeight.Bold
            )

            HorizontalDivider(color = SubtleDivider)

            DetailRow(FundCategory.MASJID, strings.categoryMasjid, record.masjidPaisa)
            DetailRow(FundCategory.QARI, strings.categoryQari, record.qariPaisa)
            DetailRow(FundCategory.SUFI_RAFIQ, strings.categorySufiRafiq, record.sufiRafiqPaisa)
            DetailRow(FundCategory.NIAMAT, strings.categoryNiamatEntry, record.niamatPaisa)

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DeepIslamicGreen,
                border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.totalContribution,
                        style = MaterialTheme.typography.titleMedium,
                        color = CardWhite
                    )
                    Text(
                        text = CurrencyMath.formatPkr(record.computedTotalPaisa()),
                        style = NumericTextStyle.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PremiumGold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onEdit,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.edit)
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DangerRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.delete)
                }
            }
        }
    }
}

@Composable
private fun DetailRow(category: FundCategory, label: String, amountPaisa: Long) {
    val (accent, bg, icon) = categoryVisuals(category)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(text = label, style = MaterialTheme.typography.titleSmall, color = DarkText)
        }
        Text(
            text = CurrencyMath.formatPkr(amountPaisa),
            style = NumericTextStyle.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            ),
            color = accent
        )
    }
}
