package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Authentic full-coverage Urdu Nastaliq typeface (Gulzar — inspired by Jameel Noori Nastaleeq)
val GulzarNastaliqFamily = FontFamily(
    Font(R.font.gulzar, FontWeight.Normal)
)

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal)
)

// Tabular Latin font ideal for crisp financial PKR numbers in both Urdu and English modes
val NumericTextStyle = TextStyle(
    fontFamily = PlusJakartaSansFamily,
    fontFeatureSettings = "tnum"
)

// Dedicated English brand credit style so "By 👑Abu Baker Mughal🥰" always looks crisp
val BrandCreditTextStyle = TextStyle(
    fontFamily = PlusJakartaSansFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 11.5.sp,
    lineHeight = 16.sp
)

fun buildAppTypography(isUrdu: Boolean): Typography {
    val activeFamily = if (isUrdu) GulzarNastaliqFamily else PlusJakartaSansFamily
    val lineHeightScale = if (isUrdu) 1.72f else 1.25f
    val platformStyle = PlatformTextStyle(includeFontPadding = isUrdu)

    return Typography(
        displaySmall = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            letterSpacing = (-0.5).sp,
            fontFeatureSettings = "tnum"
        ),
        headlineMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isUrdu) 21.sp else 24.sp,
            lineHeight = (22 * lineHeightScale).sp,
            platformStyle = platformStyle
        ),
        headlineSmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isUrdu) 18.sp else 20.sp,
            lineHeight = (19 * lineHeightScale).sp,
            platformStyle = platformStyle
        ),
        titleLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isUrdu) 17.sp else 19.sp,
            lineHeight = (18 * lineHeightScale).sp,
            platformStyle = platformStyle
        ),
        titleMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isUrdu) 15.sp else 16.sp,
            lineHeight = (16 * lineHeightScale).sp,
            platformStyle = platformStyle
        ),
        titleSmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Medium,
            fontSize = if (isUrdu) 13.5.sp else 14.sp,
            lineHeight = (14.5 * lineHeightScale).sp,
            platformStyle = platformStyle
        ),
        bodyLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isUrdu) 14.5.sp else 15.sp,
            lineHeight = (15 * lineHeightScale).sp,
            platformStyle = platformStyle
        ),
        bodyMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isUrdu) 13.sp else 14.sp,
            lineHeight = (14 * lineHeightScale).sp,
            platformStyle = platformStyle
        ),
        bodySmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (isUrdu) 11.5.sp else 12.sp,
            lineHeight = (12.5 * lineHeightScale).sp,
            platformStyle = platformStyle
        ),
        labelLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isUrdu) 13.5.sp else 14.sp,
            lineHeight = (14.5 * lineHeightScale).sp,
            platformStyle = platformStyle
        ),
        labelMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = FontWeight.Medium,
            fontSize = if (isUrdu) 11.5.sp else 12.sp,
            lineHeight = (12.5 * lineHeightScale).sp,
            platformStyle = platformStyle
        ),
        labelSmall = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp
        )
    )
}
