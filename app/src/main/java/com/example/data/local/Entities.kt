package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.ContributionRecord
import com.example.domain.EidLedger

@Entity(tableName = "eids")
data class EidEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): EidLedger = EidLedger(
        id = id,
        name = name,
        createdAtMillis = createdAt,
        updatedAtMillis = updatedAt
    )
}

@Entity(
    tableName = "records",
    foreignKeys = [
        ForeignKey(
            entity = EidEntity::class,
            parentColumns = ["id"],
            childColumns = ["eidId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["eidId"])]
)
data class RecordEntity(
    @PrimaryKey val id: String,
    val eidId: String,
    val personName: String,
    val masjidPaisa: Long,
    val qariPaisa: Long,
    val sufiRafiqPaisa: Long,
    val niamatPaisa: Long,
    val totalPaisa: Long,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): ContributionRecord = ContributionRecord(
        id = id,
        eidId = eidId,
        personName = personName,
        masjidPaisa = masjidPaisa,
        qariPaisa = qariPaisa,
        sufiRafiqPaisa = sufiRafiqPaisa,
        niamatPaisa = niamatPaisa,
        totalPaisa = totalPaisa,
        createdAtMillis = createdAt,
        updatedAtMillis = updatedAt
    )
}
