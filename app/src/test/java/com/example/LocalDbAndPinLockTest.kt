package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppPreferences
import com.example.data.EidFundRepository
import com.example.data.local.EidFundDatabase
import com.example.domain.BackupEidBundle
import com.example.domain.BackupRecordItem
import com.example.domain.ValidatedBackup
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocalDbAndPinLockTest {

    private lateinit var context: Context
    private lateinit var database: EidFundDatabase
    private lateinit var repository: EidFundRepository
    private lateinit var preferences: AppPreferences

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, EidFundDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = EidFundRepository(database.eidFundDao())
        preferences = AppPreferences(context)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun repository_crudAndCascadeDeleteWorkAccurately() = runBlocking {
        val eid1Id = repository.createEid("Eid 1").getOrThrow()
        val eid2Id = repository.createEid("Eid 2").getOrThrow()

        val recordId = repository.addRecord(
            eidId = eid1Id,
            rawPersonName = "Hamza",
            masjidPaisa = 100_000L,
            qariPaisa = 50_000L,
            sufiRafiqPaisa = 25_000L,
            niamatPaisa = 0L
        ).getOrThrow()

        val eid1Records = repository.observeRecords(eid1Id).first()
        assertEquals(1, eid1Records.size)
        assertEquals(175_000L, eid1Records.first().totalPaisa)
        assertTrue(repository.observeRecords(eid2Id).first().isEmpty())

        repository.updateRecord(
            eidId = eid1Id,
            recordId = recordId,
            rawPersonName = "Hamza Ahmed",
            masjidPaisa = 200_000L,
            qariPaisa = 50_000L,
            sufiRafiqPaisa = 25_000L,
            niamatPaisa = 25_000L
        ).getOrThrow()

        val updated = repository.observeRecords(eid1Id).first().single()
        assertEquals("Hamza Ahmed", updated.personName)
        assertEquals(300_000L, updated.totalPaisa)

        repository.deleteEidAndRecords(eid1Id).getOrThrow()
        assertTrue(repository.observeRecords(eid1Id).first().isEmpty())
        assertEquals(1, repository.observeEids().first().size)
    }

    @Test
    fun repository_restoreBackupSupportsMergeAndReplace() = runBlocking {
        val existingId = repository.createEid("Old Eid").getOrThrow()
        repository.addRecord(existingId, "Old Person", 10_000L, 0L, 0L, 0L).getOrThrow()

        val backup = ValidatedBackup(
            version = 1,
            exportedAt = "2026-12-27T00:00:00Z",
            eids = listOf(
                BackupEidBundle(
                    name = "Restored Eid",
                    records = listOf(
                        BackupRecordItem("Ali", 50_000L, 25_000L, 0L, 0L, 75_000L)
                    )
                )
            )
        )

        repository.restoreBackup(backup, replaceExisting = false).getOrThrow()
        assertEquals(2, repository.observeEids().first().size)

        repository.restoreBackup(backup, replaceExisting = true).getOrThrow()
        val eidsAfterReplace = repository.observeEids().first()
        assertEquals(1, eidsAfterReplace.size)
        assertEquals("Restored Eid", eidsAfterReplace.single().name)
        assertEquals(1, repository.observeRecords(eidsAfterReplace.single().id).first().size)
    }

    @Test
    fun appPreferences_pinLockSetVerifyChangeAndDisable() = runBlocking {
        preferences.disablePin()
        assertFalse(preferences.isPinEnabledOnce())

        preferences.setPin("2580")
        assertTrue(preferences.isPinEnabledOnce())
        assertTrue(preferences.verifyPin("2580"))
        assertFalse(preferences.verifyPin("1234"))

        preferences.setPin("9090")
        assertFalse(preferences.verifyPin("2580"))
        assertTrue(preferences.verifyPin("9090"))

        preferences.disablePin()
        assertFalse(preferences.isPinEnabledOnce())
        assertFalse(preferences.verifyPin("9090"))
    }
}
