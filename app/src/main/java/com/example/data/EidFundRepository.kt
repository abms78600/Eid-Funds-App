package com.example.data

import com.example.data.local.EidEntity
import com.example.data.local.EidFundDao
import com.example.data.local.RecordEntity
import com.example.domain.BackupEidBundle
import com.example.domain.BackupRecordItem
import com.example.domain.ContributionRecord
import com.example.domain.CurrencyMath
import com.example.domain.EidLedger
import com.example.domain.ValidatedBackup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class EidFundRepository(
    private val dao: EidFundDao
) {
    fun observeEids(): Flow<List<EidLedger>> =
        dao.observeAllEids().map { entities -> entities.map { it.toDomain() } }

    fun observeRecords(eidId: String): Flow<List<ContributionRecord>> =
        dao.observeRecordsForEid(eidId).map { entities -> entities.map { it.toDomain() } }

    suspend fun createEid(rawName: String): Result<String> = try {
        val name = rawName.trim()
        require(name.length in 1..80) { "Eid name must be between 1 and 80 characters" }
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        dao.insertEid(
            EidEntity(
                id = id,
                name = name,
                createdAt = now,
                updatedAt = now
            )
        )
        Result.success(id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun renameEid(eidId: String, rawName: String): Result<Unit> = try {
        val name = rawName.trim()
        require(eidId.isNotBlank()) { "Eid ID must not be blank" }
        require(name.length in 1..80) { "Eid name must be between 1 and 80 characters" }
        dao.renameEid(eidId = eidId, newName = name, updatedAt = System.currentTimeMillis())
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteEidAndRecords(eidId: String): Result<Unit> = try {
        require(eidId.isNotBlank()) { "Eid ID must not be blank" }
        // ForeignKey.CASCADE removes all associated records atomically in SQLite
        dao.deleteEidById(eidId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun addRecord(
        eidId: String,
        rawPersonName: String,
        masjidPaisa: Long,
        qariPaisa: Long,
        sufiRafiqPaisa: Long,
        niamatPaisa: Long
    ): Result<String> = try {
        val personName = rawPersonName.trim()
        require(eidId.isNotBlank()) { "Eid ID must not be blank" }
        require(personName.length in 1..100) { "Person name must be between 1 and 100 characters" }
        validateAmountBounds(masjidPaisa, qariPaisa, sufiRafiqPaisa, niamatPaisa)

        val totalPaisa = CurrencyMath.safeAdd(
            CurrencyMath.safeAdd(masjidPaisa, qariPaisa),
            CurrencyMath.safeAdd(sufiRafiqPaisa, niamatPaisa)
        )
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        dao.insertRecord(
            RecordEntity(
                id = id,
                eidId = eidId,
                personName = personName,
                masjidPaisa = masjidPaisa,
                qariPaisa = qariPaisa,
                sufiRafiqPaisa = sufiRafiqPaisa,
                niamatPaisa = niamatPaisa,
                totalPaisa = totalPaisa,
                createdAt = now,
                updatedAt = now
            )
        )
        Result.success(id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateRecord(
        eidId: String,
        recordId: String,
        rawPersonName: String,
        masjidPaisa: Long,
        qariPaisa: Long,
        sufiRafiqPaisa: Long,
        niamatPaisa: Long
    ): Result<Unit> = try {
        val personName = rawPersonName.trim()
        require(eidId.isNotBlank() && recordId.isNotBlank()) { "IDs must not be blank" }
        require(personName.length in 1..100) { "Person name must be between 1 and 100 characters" }
        validateAmountBounds(masjidPaisa, qariPaisa, sufiRafiqPaisa, niamatPaisa)

        val totalPaisa = CurrencyMath.safeAdd(
            CurrencyMath.safeAdd(masjidPaisa, qariPaisa),
            CurrencyMath.safeAdd(sufiRafiqPaisa, niamatPaisa)
        )
        dao.updateRecord(
            eidId = eidId,
            recordId = recordId,
            personName = personName,
            masjidPaisa = masjidPaisa,
            qariPaisa = qariPaisa,
            sufiRafiqPaisa = sufiRafiqPaisa,
            niamatPaisa = niamatPaisa,
            totalPaisa = totalPaisa,
            updatedAt = System.currentTimeMillis()
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteRecord(eidId: String, recordId: String): Result<Unit> = try {
        require(eidId.isNotBlank() && recordId.isNotBlank()) { "IDs must not be blank" }
        dao.deleteRecordById(eidId, recordId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun fetchAllEidBundles(): Result<List<BackupEidBundle>> = try {
        val eids = dao.getAllEidsOnce()
        val bundles = eids.map { eid ->
            val records = dao.getRecordsForEidOnce(eid.id)
            BackupEidBundle(
                name = eid.name,
                records = records.map { rec ->
                    BackupRecordItem(
                        personName = rec.personName,
                        masjidPaisa = rec.masjidPaisa,
                        qariPaisa = rec.qariPaisa,
                        sufiRafiqPaisa = rec.sufiRafiqPaisa,
                        niamatPaisa = rec.niamatPaisa,
                        totalPaisa = CurrencyMath.safeAdd(
                            CurrencyMath.safeAdd(rec.masjidPaisa, rec.qariPaisa),
                            CurrencyMath.safeAdd(rec.sufiRafiqPaisa, rec.niamatPaisa)
                        )
                    )
                }
            )
        }
        Result.success(bundles)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun restoreBackup(
        backup: ValidatedBackup,
        replaceExisting: Boolean
    ): Result<String?> = try {
        val baseTime = System.currentTimeMillis()
        val eidEntities = mutableListOf<EidEntity>()
        val recordEntities = mutableListOf<RecordEntity>()
        var firstRestoredEidId: String? = null

        backup.eids.forEachIndexed { eidIdx, bundle ->
            val eidId = UUID.randomUUID().toString()
            if (firstRestoredEidId == null) firstRestoredEidId = eidId
            val eidTime = baseTime + eidIdx
            eidEntities.add(
                EidEntity(
                    id = eidId,
                    name = bundle.name.trim().take(80),
                    createdAt = eidTime,
                    updatedAt = eidTime
                )
            )
            bundle.records.forEachIndexed { recIdx, rec ->
                val exactTotal = CurrencyMath.safeAdd(
                    CurrencyMath.safeAdd(rec.masjidPaisa, rec.qariPaisa),
                    CurrencyMath.safeAdd(rec.sufiRafiqPaisa, rec.niamatPaisa)
                )
                val recTime = baseTime + recIdx
                recordEntities.add(
                    RecordEntity(
                        id = UUID.randomUUID().toString(),
                        eidId = eidId,
                        personName = rec.personName.trim().take(100),
                        masjidPaisa = rec.masjidPaisa,
                        qariPaisa = rec.qariPaisa,
                        sufiRafiqPaisa = rec.sufiRafiqPaisa,
                        niamatPaisa = rec.niamatPaisa,
                        totalPaisa = exactTotal,
                        createdAt = recTime,
                        updatedAt = recTime
                    )
                )
            }
        }

        dao.restoreBundles(
            replaceExisting = replaceExisting,
            eids = eidEntities,
            records = recordEntities
        )
        Result.success(firstRestoredEidId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun validateAmountBounds(vararg amounts: Long) {
        for (amount in amounts) {
            require(amount in 0L..CurrencyMath.MAX_SINGLE_AMOUNT_PAISA) {
                "Amount out of valid range: $amount"
            }
        }
    }
}
