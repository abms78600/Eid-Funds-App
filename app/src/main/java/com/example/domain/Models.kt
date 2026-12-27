package com.example.domain

enum class AppLanguage(val code: String) {
    URDU("ur"),
    ENGLISH("en");

    val isUrdu: Boolean get() = this == URDU

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: URDU
    }
}

enum class AppTab {
    DASHBOARD,
    RECORDS,
    ENTRY
}

enum class SortOption {
    RECENT,
    NAME_ASC,
    AMOUNT_DESC,
    AMOUNT_ASC
}

enum class SyncStatus {
    SAVED_LOCALLY,
    SAVING,
    OFFLINE_LOCAL,
    BACKUP_PENDING,
    ERROR
}

data class BackupSettingsState(
    val autoBackupEnabled: Boolean = true,
    val pendingAutoBackup: Boolean = false,
    val lastBackupTimeMillis: Long = 0L,
    val lastBackupRecordCount: Int = 0,
    val linkedFolderUri: String? = null
)

enum class FundCategory {
    MASJID,
    QARI,
    SUFI_RAFIQ,
    NIAMAT
}

data class EidLedger(
    val id: String = "",
    val name: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class ContributionRecord(
    val id: String = "",
    val eidId: String = "",
    val personName: String = "",
    val masjidPaisa: Long = 0L,
    val qariPaisa: Long = 0L,
    val sufiRafiqPaisa: Long = 0L,
    val niamatPaisa: Long = 0L,
    val totalPaisa: Long = 0L,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    fun computedTotalPaisa(): Long =
        CurrencyMath.safeAdd(
            CurrencyMath.safeAdd(masjidPaisa, qariPaisa),
            CurrencyMath.safeAdd(sufiRafiqPaisa, niamatPaisa)
        )
}

data class CategorySummary(
    val category: FundCategory,
    val amountPaisa: Long,
    val percentage: Double,
    val donorCount: Int
)

data class AccountingSummary(
    val masjidTotalPaisa: Long = 0L,
    val qariTotalPaisa: Long = 0L,
    val sufiRafiqTotalPaisa: Long = 0L,
    val niamatTotalPaisa: Long = 0L,
    val grandTotalPaisa: Long = 0L,
    val totalPeople: Int = 0,
    val categories: List<CategorySummary> = emptyList()
)

data class BackupEidBundle(
    val name: String,
    val records: List<BackupRecordItem>
)

data class BackupRecordItem(
    val personName: String,
    val masjidPaisa: Long,
    val qariPaisa: Long,
    val sufiRafiqPaisa: Long,
    val niamatPaisa: Long,
    val totalPaisa: Long
)

data class ValidatedBackup(
    val version: Int,
    val exportedAt: String,
    val eids: List<BackupEidBundle>
) {
    val totalRecords: Int get() = eids.sumOf { it.records.size }
}
