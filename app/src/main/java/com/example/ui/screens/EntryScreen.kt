package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppStrings
import com.example.domain.ContributionRecord
import com.example.domain.CurrencyMath
import com.example.domain.FundCategory
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DarkText
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.DeepIslamicGreenDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.NumericTextStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldBright
import com.example.ui.theme.SoftMint
import com.example.ui.theme.SubtleDivider

@Composable
fun EntryScreen(
    hasSelectedEid: Boolean,
    editingRecord: ContributionRecord?,
    isSaving: Boolean,
    clearFormSignal: Int,
    strings: AppStrings,
    hasDuplicateName: (String, String?) -> Boolean,
    onSave: (name: String, masjidPaisa: Long, qariPaisa: Long, sufiPaisa: Long, niamatPaisa: Long) -> Unit,
    onCancelEdit: () -> Unit,
    onCreateFirstEid: () -> Unit
) {
    var personName by remember(editingRecord?.id) { mutableStateOf(editingRecord?.personName ?: "") }
    var masjidText by remember(editingRecord?.id) {
        mutableStateOf(editingRecord?.let { CurrencyMath.formatForInput(it.masjidPaisa) } ?: "")
    }
    var qariText by remember(editingRecord?.id) {
        mutableStateOf(editingRecord?.let { CurrencyMath.formatForInput(it.qariPaisa) } ?: "")
    }
    var sufiText by remember(editingRecord?.id) {
        mutableStateOf(editingRecord?.let { CurrencyMath.formatForInput(it.sufiRafiqPaisa) } ?: "")
    }
    var niamatText by remember(editingRecord?.id) {
        mutableStateOf(editingRecord?.let { CurrencyMath.formatForInput(it.niamatPaisa) } ?: "")
    }

    var nameError by remember { mutableStateOf<String?>(null) }
    var masjidError by remember { mutableStateOf(false) }
    var qariError by remember { mutableStateOf(false) }
    var sufiError by remember { mutableStateOf(false) }
    var niamatError by remember { mutableStateOf(false) }
    var pendingDuplicatePayload by remember { mutableStateOf<List<Any>?>(null) }

    LaunchedEffect(clearFormSignal) {
        if (clearFormSignal > 0 && editingRecord == null) {
            personName = ""
            masjidText = ""
            qariText = ""
            sufiText = ""
            niamatText = ""
            nameError = null
            masjidError = false
            qariError = false
            sufiError = false
            niamatError = false
        }
    }

    val liveMasjid = CurrencyMath.parsePkrToPaisa(masjidText) ?: 0L
    val liveQari = CurrencyMath.parsePkrToPaisa(qariText) ?: 0L
    val liveSufi = CurrencyMath.parsePkrToPaisa(sufiText) ?: 0L
    val liveNiamat = CurrencyMath.parsePkrToPaisa(niamatText) ?: 0L
    val liveTotal = CurrencyMath.safeAdd(
        CurrencyMath.safeAdd(liveMasjid, liveQari),
        CurrencyMath.safeAdd(liveSufi, liveNiamat)
    )

    fun clearFields() {
        personName = ""
        masjidText = ""
        qariText = ""
        sufiText = ""
        niamatText = ""
        nameError = null
        masjidError = false
        qariError = false
        sufiError = false
        niamatError = false
    }

    fun validateAndSubmit(ignoreDuplicateCheck: Boolean) {
        val trimmedName = personName.trim()
        val pMasjid = CurrencyMath.parsePkrToPaisa(masjidText)
        val pQari = CurrencyMath.parsePkrToPaisa(qariText)
        val pSufi = CurrencyMath.parsePkrToPaisa(sufiText)
        val pNiamat = CurrencyMath.parsePkrToPaisa(niamatText)

        nameError = if (trimmedName.isEmpty()) strings.personNameRequired else null
        masjidError = pMasjid == null
        qariError = pQari == null
        sufiError = pSufi == null
        niamatError = pNiamat == null

        if (nameError != null || masjidError || qariError || sufiError || niamatError) return

        val m = pMasjid!!
        val q = pQari!!
        val s = pSufi!!
        val n = pNiamat!!

        if (!ignoreDuplicateCheck && hasDuplicateName(trimmedName, editingRecord?.id)) {
            pendingDuplicatePayload = listOf(trimmedName, m, q, s, n)
            return
        }

        onSave(trimmedName, m, q, s, n)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        if (!hasSelectedEid) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(Modifier.height(40.dp))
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
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = PremiumGold)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.addNewEid)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (editingRecord != null) strings.editEntryTitle else strings.newEntryTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepIslamicGreen,
                        fontWeight = FontWeight.Bold
                    )
                    if (editingRecord != null) {
                        OutlinedButton(
                            onClick = {
                                onCancelEdit()
                                clearFields()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MutedText),
                            modifier = Modifier.testTag("cancel_edit_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = MutedText)
                            Spacer(Modifier.width(4.dp))
                            Text(strings.cancelEdit, color = MutedText, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                // Live Auto-Calculated Total Preview Banner
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DeepIslamicGreen,
                    border = BorderStroke(1.5.dp, PremiumGold.copy(alpha = 0.78f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(DeepIslamicGreenDark, DeepIslamicGreen, EmeraldGreen)
                                )
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.liveTotalPreview,
                                style = MaterialTheme.typography.titleSmall,
                                color = CardWhite.copy(alpha = 0.92f)
                            )
                            Text(
                                text = CurrencyMath.formatPkr(liveTotal),
                                style = NumericTextStyle.copy(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PremiumGoldBright,
                                modifier = Modifier.testTag("entry_live_total")
                            )
                        }
                    }
                }

                // Main Form Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, SubtleDivider),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Person Name
                        OutlinedTextField(
                            value = personName,
                            onValueChange = {
                                if (it.length <= 100) {
                                    personName = it
                                    nameError = null
                                }
                            },
                            label = { Text(strings.personNameLabel) },
                            placeholder = { Text(strings.personNameHint) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = DeepIslamicGreen)
                            },
                            singleLine = true,
                            isError = nameError != null,
                            supportingText = nameError?.let { { Text(it, color = DangerRed) } },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldGreen,
                                unfocusedBorderColor = MintBorder,
                                focusedLabelColor = DeepIslamicGreen,
                                cursorColor = DeepIslamicGreen
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("entry_name_input")
                        )

                        Text(
                            text = strings.zeroAmountHelper,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText
                        )

                        CategoryAmountField(
                            category = FundCategory.MASJID,
                            label = strings.categoryMasjid,
                            value = masjidText,
                            isError = masjidError,
                            errorText = strings.invalidAmountError,
                            hint = strings.amountHint,
                            pkrUnit = strings.pkrUnit,
                            testTag = "entry_masjid_input",
                            imeAction = ImeAction.Next,
                            onValueChange = {
                                masjidText = sanitizeAmountInput(it)
                                masjidError = false
                            }
                        )

                        CategoryAmountField(
                            category = FundCategory.QARI,
                            label = strings.categoryQari,
                            value = qariText,
                            isError = qariError,
                            errorText = strings.invalidAmountError,
                            hint = strings.amountHint,
                            pkrUnit = strings.pkrUnit,
                            testTag = "entry_qari_input",
                            imeAction = ImeAction.Next,
                            onValueChange = {
                                qariText = sanitizeAmountInput(it)
                                qariError = false
                            }
                        )

                        CategoryAmountField(
                            category = FundCategory.SUFI_RAFIQ,
                            label = strings.categorySufiRafiq,
                            value = sufiText,
                            isError = sufiError,
                            errorText = strings.invalidAmountError,
                            hint = strings.amountHint,
                            pkrUnit = strings.pkrUnit,
                            testTag = "entry_sufi_input",
                            imeAction = ImeAction.Next,
                            onValueChange = {
                                sufiText = sanitizeAmountInput(it)
                                sufiError = false
                            }
                        )

                        CategoryAmountField(
                            category = FundCategory.NIAMAT,
                            label = strings.categoryNiamatEntry,
                            value = niamatText,
                            isError = niamatError,
                            errorText = strings.invalidAmountError,
                            hint = strings.amountHint,
                            pkrUnit = strings.pkrUnit,
                            testTag = "entry_niamat_input",
                            imeAction = ImeAction.Done,
                            onValueChange = {
                                niamatText = sanitizeAmountInput(it)
                                niamatError = false
                            }
                        )
                    }
                }

                // Submit & Clear Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { clearFields() },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MintBorder),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("entry_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CleaningServices,
                            contentDescription = strings.clearForm,
                            tint = MutedText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(strings.clearForm, color = MutedText)
                    }

                    Button(
                        onClick = { validateAndSubmit(ignoreDuplicateCheck = false) },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepIslamicGreen,
                            contentColor = CardWhite
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("entry_save_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = PremiumGold,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(strings.saving, style = MaterialTheme.typography.labelLarge)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = PremiumGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (editingRecord != null) strings.updateRecord else strings.saveRecord,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }

    pendingDuplicatePayload?.let { payload ->
        ConfirmActionDialog(
            title = strings.duplicateNameWarningTitle,
            message = strings.duplicateNameWarningMsg,
            confirmLabel = strings.saveAnyway,
            cancelLabel = strings.cancel,
            onConfirm = {
                pendingDuplicatePayload = null
                onSave(
                    payload[0] as String,
                    payload[1] as Long,
                    payload[2] as Long,
                    payload[3] as Long,
                    payload[4] as Long
                )
            },
            onDismiss = { pendingDuplicatePayload = null }
        )
    }
}

@Composable
private fun CategoryAmountField(
    category: FundCategory,
    label: String,
    value: String,
    isError: Boolean,
    errorText: String,
    hint: String,
    pkrUnit: String,
    testTag: String,
    imeAction: ImeAction,
    onValueChange: (String) -> Unit
) {
    val (accent, bg, icon) = categoryVisuals(category)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(hint, style = NumericTextStyle) },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
        },
        suffix = {
            Text(
                text = pkrUnit,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
        },
        textStyle = NumericTextStyle.copy(
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkText
        ),
        singleLine = true,
        isError = isError,
        supportingText = if (isError) {
            { Text(errorText, color = DangerRed) }
        } else null,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = imeAction
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = MintBorder,
            focusedLabelColor = accent,
            cursorColor = accent
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

private fun sanitizeAmountInput(raw: String): String {
    val filtered = buildString {
        var seenDot = false
        var decimals = 0
        for (ch in raw) {
            when {
                ch.isDigit() -> {
                    if (!seenDot) {
                        if (length < 11) append(ch)
                    } else if (decimals < 2) {
                        append(ch)
                        decimals++
                    }
                }
                ch == '.' && !seenDot -> {
                    seenDot = true
                    append(ch)
                }
            }
        }
    }
    return filtered
}
