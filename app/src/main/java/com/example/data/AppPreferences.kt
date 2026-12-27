package com.example.data

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppLanguage
import com.example.domain.BackupSettingsState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.eidFundDataStore by preferencesDataStore(name = "eid_fund_prefs")

class AppPreferences(private val context: Context) {

    private val languageKey = stringPreferencesKey("app_language")
    private val lastEidKey = stringPreferencesKey("last_selected_eid_id")
    private val pinEnabledKey = booleanPreferencesKey("app_pin_enabled")
    private val pinSaltKey = stringPreferencesKey("app_pin_salt")
    private val pinHashKey = stringPreferencesKey("app_pin_hash")
    private val autoBackupEnabledKey = booleanPreferencesKey("auto_backup_enabled")
    private val pendingAutoBackupKey = booleanPreferencesKey("pending_auto_backup")
    private val lastBackupTimeKey = longPreferencesKey("last_backup_time_millis")
    private val lastBackupRecordsKey = intPreferencesKey("last_backup_record_count")
    private val linkedFolderUriKey = stringPreferencesKey("linked_backup_folder_uri")

    val languageFlow: Flow<AppLanguage> = context.eidFundDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[languageKey])
    }

    val lastSelectedEidIdFlow: Flow<String?> = context.eidFundDataStore.data.map { prefs ->
        prefs[lastEidKey]?.takeIf { it.isNotBlank() }
    }

    val pinEnabledFlow: Flow<Boolean> = context.eidFundDataStore.data.map { prefs ->
        val enabled = prefs[pinEnabledKey] ?: false
        val hasHash = !prefs[pinHashKey].isNullOrBlank() && !prefs[pinSaltKey].isNullOrBlank()
        enabled && hasHash
    }

    val backupSettingsFlow: Flow<BackupSettingsState> = context.eidFundDataStore.data.map { prefs ->
        BackupSettingsState(
            autoBackupEnabled = prefs[autoBackupEnabledKey] ?: true,
            pendingAutoBackup = prefs[pendingAutoBackupKey] ?: false,
            lastBackupTimeMillis = prefs[lastBackupTimeKey] ?: 0L,
            lastBackupRecordCount = prefs[lastBackupRecordsKey] ?: 0,
            linkedFolderUri = prefs[linkedFolderUriKey]?.takeIf { it.isNotBlank() }
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.eidFundDataStore.edit { prefs ->
            prefs[languageKey] = language.code
        }
    }

    suspend fun setLastSelectedEidId(eidId: String?) {
        context.eidFundDataStore.edit { prefs ->
            if (eidId.isNullOrBlank()) {
                prefs.remove(lastEidKey)
            } else {
                prefs[lastEidKey] = eidId
            }
        }
    }

    suspend fun isPinEnabledOnce(): Boolean = pinEnabledFlow.first()

    /** Stores a freshly salted PBKDF2-HMAC-SHA256 hash of the 4-digit PIN (never plaintext). */
    suspend fun setPin(pin: String) {
        require(pin.length == PIN_LENGTH && pin.all { it.isDigit() }) { "PIN must be 4 digits" }
        val (saltB64, hashB64) = withContext(Dispatchers.Default) {
            val salt = ByteArray(16)
            SecureRandom().nextBytes(salt)
            val hash = derivePinHash(pin, salt)
            Base64.encodeToString(salt, Base64.NO_WRAP) to Base64.encodeToString(hash, Base64.NO_WRAP)
        }
        context.eidFundDataStore.edit { prefs ->
            prefs[pinSaltKey] = saltB64
            prefs[pinHashKey] = hashB64
            prefs[pinEnabledKey] = true
        }
    }

    /** Verifies entered PIN using constant-time comparison against stored salted hash. */
    suspend fun verifyPin(pin: String): Boolean {
        val prefs = context.eidFundDataStore.data.first()
        val saltB64 = prefs[pinSaltKey] ?: return false
        val storedHashB64 = prefs[pinHashKey] ?: return false
        return withContext(Dispatchers.Default) {
            runCatching {
                val salt = Base64.decode(saltB64, Base64.NO_WRAP)
                val storedHash = Base64.decode(storedHashB64, Base64.NO_WRAP)
                val candidateHash = derivePinHash(pin, salt)
                MessageDigest.isEqual(storedHash, candidateHash)
            }.getOrDefault(false)
        }
    }

    suspend fun disablePin() {
        context.eidFundDataStore.edit { prefs ->
            prefs[pinEnabledKey] = false
            prefs.remove(pinSaltKey)
            prefs.remove(pinHashKey)
        }
    }

    suspend fun setAutoBackupEnabled(enabled: Boolean) {
        context.eidFundDataStore.edit { prefs ->
            prefs[autoBackupEnabledKey] = enabled
        }
    }

    suspend fun markBackupPending() {
        context.eidFundDataStore.edit { prefs ->
            prefs[pendingAutoBackupKey] = true
        }
    }

    suspend fun recordBackupCompleted(timestampMillis: Long, recordCount: Int) {
        context.eidFundDataStore.edit { prefs ->
            prefs[pendingAutoBackupKey] = false
            prefs[lastBackupTimeKey] = timestampMillis
            prefs[lastBackupRecordsKey] = recordCount
        }
    }

    suspend fun setLinkedBackupFolderUri(uri: String?) {
        context.eidFundDataStore.edit { prefs ->
            if (uri.isNullOrBlank()) {
                prefs.remove(linkedFolderUriKey)
            } else {
                prefs[linkedFolderUriKey] = uri
            }
        }
    }

    private fun derivePinHash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, HASH_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    companion object {
        const val PIN_LENGTH = 4
        private const val PBKDF2_ITERATIONS = 10_000
        private const val HASH_BITS = 256
    }
}
