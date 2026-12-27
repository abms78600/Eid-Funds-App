package com.example.ui.screens

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppPreferences
import com.example.domain.AppStrings
import com.example.ui.components.CrescentMoonIcon
import com.example.ui.theme.BrandCreditTextStyle
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.DeepIslamicGreenDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NumericTextStyle
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldBright
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class PinMode {
    UNLOCK,
    SETUP_FIRST,
    SETUP_CONFIRM,
    VERIFY_TO_CHANGE,
    VERIFY_TO_DISABLE
}

@Composable
fun PinLockScreen(
    mode: PinMode,
    strings: AppStrings,
    onVerifyPin: suspend (String) -> Boolean,
    onSaveNewPin: suspend (String) -> Unit,
    onDisablePin: suspend () -> Unit,
    onCompleted: (PinMode) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    var activeMode by remember(mode) { mutableStateOf(mode) }
    var firstSetupPin by remember(mode) { mutableStateOf("") }
    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    val shakeOffset = remember { Animatable(0f) }

    fun triggerErrorShake(msg: String) {
        errorMessage = msg
        scope.launch {
            for (target in listOf(-22f, 22f, -16f, 16f, -8f, 8f, 0f)) {
                shakeOffset.animateTo(target, animationSpec = tween(42))
            }
            delay(180L)
            enteredPin = ""
            isBusy = false
        }
    }

    LaunchedEffect(enteredPin) {
        if (enteredPin.length == AppPreferences.PIN_LENGTH && !isBusy) {
            isBusy = true
            when (activeMode) {
                PinMode.UNLOCK -> {
                    if (onVerifyPin(enteredPin)) {
                        errorMessage = null
                        isBusy = false
                        onCompleted(PinMode.UNLOCK)
                    } else {
                        triggerErrorShake(strings.lockWrongPinError)
                    }
                }
                PinMode.SETUP_FIRST -> {
                    firstSetupPin = enteredPin
                    enteredPin = ""
                    errorMessage = null
                    activeMode = PinMode.SETUP_CONFIRM
                    isBusy = false
                }
                PinMode.SETUP_CONFIRM -> {
                    if (enteredPin == firstSetupPin) {
                        onSaveNewPin(enteredPin)
                        errorMessage = null
                        isBusy = false
                        onCompleted(PinMode.SETUP_CONFIRM)
                    } else {
                        firstSetupPin = ""
                        activeMode = PinMode.SETUP_FIRST
                        triggerErrorShake(strings.lockMismatchError)
                    }
                }
                PinMode.VERIFY_TO_CHANGE -> {
                    if (onVerifyPin(enteredPin)) {
                        enteredPin = ""
                        errorMessage = null
                        activeMode = PinMode.SETUP_FIRST
                        isBusy = false
                    } else {
                        triggerErrorShake(strings.lockWrongPinError)
                    }
                }
                PinMode.VERIFY_TO_DISABLE -> {
                    if (onVerifyPin(enteredPin)) {
                        onDisablePin()
                        errorMessage = null
                        isBusy = false
                        onCompleted(PinMode.VERIFY_TO_DISABLE)
                    } else {
                        triggerErrorShake(strings.lockWrongPinError)
                    }
                }
            }
        }
    }

    val (title, subtitle) = when (activeMode) {
        PinMode.UNLOCK -> strings.lockTitleUnlock to strings.lockSubtitleUnlock
        PinMode.SETUP_FIRST -> strings.lockTitleSetup to strings.lockSubtitleSetup
        PinMode.SETUP_CONFIRM -> strings.lockTitleConfirm to strings.lockSubtitleConfirm
        PinMode.VERIFY_TO_CHANGE -> strings.lockTitleVerifyChange to strings.lockSubtitleVerifyChange
        PinMode.VERIFY_TO_DISABLE -> strings.lockTitleVerifyDisable to strings.lockSubtitleVerifyDisable
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepIslamicGreenDark, DeepIslamicGreen, EmeraldGreen)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        if (onCancel != null && activeMode != PinMode.UNLOCK) {
            IconButton(
                onClick = onCancel,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .testTag("pin_cancel_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = strings.cancel,
                    tint = CardWhite,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 400.dp)
                .align(Alignment.Center)
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Branding & Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.13f))
                        .border(1.5.dp, PremiumGold.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (activeMode == PinMode.UNLOCK) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = PremiumGold,
                            modifier = Modifier.size(34.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = PremiumGold,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CrescentMoonIcon(size = 18.dp, tint = PremiumGold)
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleSmall,
                        color = PremiumGold,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CardWhite,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.82f),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                // 4-Digit PIN Dot Indicator
                Row(
                    modifier = Modifier
                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                        .testTag("pin_dots_row"),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(AppPreferences.PIN_LENGTH) { index ->
                        val filled = index < enteredPin.length
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) PremiumGold else Color.White.copy(alpha = 0.14f)
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = if (filled) PremiumGold else Color.White.copy(alpha = 0.55f),
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                    contentAlignment = Alignment.Center
                ) {
                    errorMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFB91C1C).copy(alpha = 0.9f)
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = CardWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Custom Numeric Keypad (always LTR so 1-2-3 order stays natural in Urdu & English)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9")
                    )
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            row.forEach { digit ->
                                PinDigitKey(
                                    digit = digit,
                                    enabled = !isBusy && enteredPin.length < AppPreferences.PIN_LENGTH,
                                    onClick = {
                                        errorMessage = null
                                        enteredPin += digit
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.size(72.dp))

                        PinDigitKey(
                            digit = "0",
                            enabled = !isBusy && enteredPin.length < AppPreferences.PIN_LENGTH,
                            onClick = {
                                errorMessage = null
                                enteredPin += "0"
                            }
                        )

                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .clickable(enabled = !isBusy && enteredPin.isNotEmpty()) {
                                    errorMessage = null
                                    enteredPin = enteredPin.dropLast(1)
                                }
                                .testTag("pin_key_backspace"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = strings.lockBackspaceDescription,
                                tint = if (enteredPin.isNotEmpty()) CardWhite else Color.White.copy(alpha = 0.35f),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Text(
                        text = strings.madeBy,
                        style = BrandCreditTextStyle,
                        color = PremiumGoldBright.copy(alpha = 0.9f),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PinDigitKey(
    digit: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, PremiumGold.copy(alpha = 0.35f)),
        modifier = Modifier
            .size(72.dp)
            .testTag("pin_key_$digit")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit,
                style = NumericTextStyle.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = CardWhite
            )
        }
    }
}
