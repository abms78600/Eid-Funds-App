package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface EidFundDao {

    @Query("SELECT * FROM eids ORDER BY createdAt ASC")
    fun observeAllEids(): Flow<List<EidEntity>>

    @Query("SELECT * FROM eids ORDER BY createdAt ASC")
    suspend fun getAllEidsOnce(): List<EidEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEid(eid: EidEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEids(eids: List<EidEntity>)

    @Query("UPDATE eids SET name = :newName, updatedAt = :updatedAt WHERE id = :eidId")
    suspend fun renameEid(eidId: String, newName: String, updatedAt: Long)

    @Query("DELETE FROM eids WHERE id = :eidId")
    suspend fun deleteEidById(eidId: String)

    @Query("DELETE FROM eids")
    suspend fun deleteAllEids()

    @Query("SELECT * FROM records WHERE eidId = :eidId ORDER BY createdAt DESC")
    fun observeRecordsForEid(eidId: String): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records WHERE eidId = :eidId ORDER BY createdAt ASC")
    suspend fun getRecordsForEidOnce(eidId: String): List<RecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: RecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<RecordEntity>)

    @Query(
        """
        UPDATE records
        SET personName = :personName,
            masjidPaisa = :masjidPaisa,
            qariPaisa = :qariPaisa,
            sufiRafiqPaisa = :sufiRafiqPaisa,
            niamatPaisa = :niamatPaisa,
            totalPaisa = :totalPaisa,
            updatedAt = :updatedAt
        WHERE id = :recordId AND eidId = :eidId
        """
    )
    suspend fun updateRecord(
        eidId: String,
        recordId: String,
        personName: String,
        masjidPaisa: Long,
        qariPaisa: Long,
        sufiRafiqPaisa: Long,
        niamatPaisa: Long,
        totalPaisa: Long,
        updatedAt: Long
    )

    @Query("DELETE FROM records WHERE id = :recordId AND eidId = :eidId")
    suspend fun deleteRecordById(eidId: String, recordId: String)

    @Transaction
    suspend fun restoreBundles(
        replaceExisting: Boolean,
        eids: List<EidEntity>,
        records: List<RecordEntity>
    ) {
        if (replaceExisting) {
            deleteAllEids()
        }
        insertEids(eids)
        insertRecords(records)
    }
}
