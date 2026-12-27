package com.example

import com.example.data.ExportManager
import com.example.domain.BackupEidBundle
import com.example.domain.BackupRecordItem
import com.example.domain.ContributionRecord
import com.example.domain.CurrencyMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CurrencyMathAndBackupTest {

    @Test
    fun parsePkrToPaisa_handlesExactValuesAndZero() {
        assertEquals(0L, CurrencyMath.parsePkrToPaisa(""))
        assertEquals(0L, CurrencyMath.parsePkrToPaisa("0"))
        assertEquals(150_000L, CurrencyMath.parsePkrToPaisa("1500"))
        assertEquals(150_000L, CurrencyMath.parsePkrToPaisa("1,500"))
        assertEquals(150_075L, CurrencyMath.parsePkrToPaisa("1500.75"))
        assertEquals(50L, CurrencyMath.parsePkrToPaisa("0.5"))
        assertNull(CurrencyMath.parsePkrToPaisa("-100"))
        assertNull(CurrencyMath.parsePkrToPaisa("12.345"))
        assertNull(CurrencyMath.parsePkrToPaisa("abc"))
    }

    @Test
    fun formatPkr_displaysReadableFormat() {
        assertEquals("Rs 0", CurrencyMath.formatPkr(0L))
        assertEquals("Rs 1,500", CurrencyMath.formatPkr(150_000L))
        assertEquals("Rs 1,500.50", CurrencyMath.formatPkr(150_050L))
        assertEquals("Rs 125,000", CurrencyMath.formatPkr(12_500_000L))
    }

    @Test
    fun calculateSummary_computesExactTotalsAndPercentages() {
        val records = listOf(
            ContributionRecord(
                id = "r1",
                personName = "Ali",
                masjidPaisa = 50_000L,
                qariPaisa = 25_000L,
                sufiRafiqPaisa = 15_000L,
                niamatPaisa = 10_000L,
                totalPaisa = 100_000L
            ),
            ContributionRecord(
                id = "r2",
                personName = "Bilal",
                masjidPaisa = 50_000L,
                qariPaisa = 25_000L,
                sufiRafiqPaisa = 15_000L,
                niamatPaisa = 10_000L,
                totalPaisa = 100_000L
            ),
            ContributionRecord(
                id = "r3",
                personName = "Zero Donor",
                masjidPaisa = 0L,
                qariPaisa = 0L,
                sufiRafiqPaisa = 0L,
                niamatPaisa = 0L,
                totalPaisa = 0L
            )
        )

        val summary = CurrencyMath.calculateSummary(records)
        assertEquals(3, summary.totalPeople)
        assertEquals(100_000L, summary.masjidTotalPaisa)
        assertEquals(50_000L, summary.qariTotalPaisa)
        assertEquals(30_000L, summary.sufiRafiqTotalPaisa)
        assertEquals(20_000L, summary.niamatTotalPaisa)
        assertEquals(200_000L, summary.grandTotalPaisa)

        assertEquals(50.0, summary.categories[0].percentage, 0.001)
        assertEquals(25.0, summary.categories[1].percentage, 0.001)
        assertEquals(15.0, summary.categories[2].percentage, 0.001)
        assertEquals(10.0, summary.categories[3].percentage, 0.001)
        assertEquals(2, summary.categories[0].donorCount)
    }

    @Test
    fun backupRoundTrip_validatesAndRejectsTamperedTotals() {
        val bundles = listOf(
            BackupEidBundle(
                name = "عید الفطر 2027",
                records = listOf(
                    BackupRecordItem(
                        personName = "Usman",
                        masjidPaisa = 100_000L,
                        qariPaisa = 50_000L,
                        sufiRafiqPaisa = 25_000L,
                        niamatPaisa = 25_000L,
                        totalPaisa = 200_000L
                    )
                )
            )
        )
        val json = ExportManager.buildBackupJson(bundles)
        val parsed = ExportManager.parseAndValidateBackup(json)
        assertTrue(parsed.isSuccess)
        assertEquals(1, parsed.getOrThrow().eids.size)
        assertEquals(1, parsed.getOrThrow().totalRecords)

        val tampered = json.replace("\"totalPaisa\": 200000", "\"totalPaisa\": 999")
        assertTrue(ExportManager.parseAndValidateBackup(tampered).isFailure)
        assertTrue(ExportManager.parseAndValidateBackup("{invalid").isFailure)
    }

    @Test
    fun csvExport_includesBomAndEscapesFormulaInjection() {
        val records = listOf(
            ContributionRecord(
                id = "r1",
                personName = "=SUM(A1)",
                masjidPaisa = 100_000L,
                qariPaisa = 0L,
                sufiRafiqPaisa = 0L,
                niamatPaisa = 0L,
                totalPaisa = 100_000L
            )
        )
        val summary = CurrencyMath.calculateSummary(records)
        val csv = ExportManager.buildCsv("Eid 1", records, summary)
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("\"'=SUM(A1)\""))
        assertTrue(csv.contains("GRAND TOTAL (1 people)"))
    }
}
