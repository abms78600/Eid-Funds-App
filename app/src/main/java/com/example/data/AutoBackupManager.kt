package com.example.data

import android.app.backup.BackupManager
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class AutoBackupResult(
    val timestampMillis: Long,
    val totalRecords: Int,
    val wroteInternalSnapshot: Boolean,
    val wroteLinkedFolder: Boolean,
    val notifiedSystemBackup: Boolean
)

/**
 * Offline-first local snapshot & automatic backup engine (no sign-in required).
 * - Always writes a verified JSON backup snapshot into internal storage (filesDir/auto_backups)
 *   so data is safe locally even when completely offline.
 * - When internet turns ON, notifies Android Auto Backup (BackupManager.dataChanged()) AND
 *   automatically syncs the latest JSON snapshot to the user's linked SAF folder (e.g. Google Drive,
 *   Documents, or SD Card) if one was granted.
 */
object AutoBackupManager {

    private const val BACKUP_DIR_NAME = "auto_backups"
    const val LATEST_BACKUP_FILENAME = "eid_fund_auto_backup.json"

    suspend fun saveLocalSnapshot(context: Context, json: String): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.applicationContext.filesDir, BACKUP_DIR_NAME).apply { mkdirs() }
                val tempFile = File(dir, "$LATEST_BACKUP_FILENAME.tmp")
                val targetFile = File(dir, LATEST_BACKUP_FILENAME)
                tempFile.writeText(json, Charsets.UTF_8)
                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    targetFile.writeText(json, Charsets.UTF_8)
                    tempFile.delete()
                }
                targetFile
            }
        }

    suspend fun readLocalSnapshot(context: Context): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val targetFile = File(
                    File(context.applicationContext.filesDir, BACKUP_DIR_NAME),
                    LATEST_BACKUP_FILENAME
                )
                require(targetFile.exists() && targetFile.length() > 0L) { "No local snapshot found" }
                targetFile.readText(Charsets.UTF_8)
            }
        }

    suspend fun performBackup(
        context: Context,
        json: String,
        totalRecords: Int,
        linkedFolderUri: String?,
        triggerSystemCloudBackup: Boolean
    ): Result<AutoBackupResult> = withContext(Dispatchers.IO) {
        runCatching {
            val appCtx = context.applicationContext
            val localOk = saveLocalSnapshot(appCtx, json).isSuccess

            var folderOk = false
            if (!linkedFolderUri.isNullOrBlank()) {
                folderOk = writeSnapshotToTreeFolder(
                    context = appCtx,
                    treeUri = Uri.parse(linkedFolderUri),
                    fileName = LATEST_BACKUP_FILENAME,
                    content = json
                ).isSuccess
            }

            var systemNotified = false
            if (triggerSystemCloudBackup) {
                systemNotified = runCatching {
                    BackupManager(appCtx).dataChanged()
                    true
                }.getOrDefault(false)
            }

            check(localOk || folderOk) { "Unable to write backup snapshot" }

            AutoBackupResult(
                timestampMillis = System.currentTimeMillis(),
                totalRecords = totalRecords,
                wroteInternalSnapshot = localOk,
                wroteLinkedFolder = folderOk,
                notifiedSystemBackup = systemNotified
            )
        }
    }

    /**
     * Writes or overwrites a JSON file inside a user-linked SAF DocumentTree URI
     * without requiring any broad storage permission or third-party dependencies.
     */
    private fun writeSnapshotToTreeFolder(
        context: Context,
        treeUri: Uri,
        fileName: String,
        content: String
    ): Result<Unit> = runCatching {
        val resolver = context.contentResolver
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
        val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)

        var existingDocUri: Uri? = null
        resolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME
            ),
            null,
            null,
            null
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            while (cursor.moveToNext()) {
                if (nameIdx >= 0 && idIdx >= 0 && cursor.getString(nameIdx) == fileName) {
                    existingDocUri = DocumentsContract.buildDocumentUriUsingTree(
                        treeUri,
                        cursor.getString(idIdx)
                    )
                    break
                }
            }
        }

        val targetUri = existingDocUri ?: DocumentsContract.createDocument(
            resolver,
            parentDocUri,
            "application/json",
            fileName
        ) ?: error("Unable to create backup file in selected folder")

        resolver.openOutputStream(targetUri, "wt")?.use { out ->
            out.write(content.toByteArray(Charsets.UTF_8))
            out.flush()
        } ?: error("Unable to open backup folder stream")
    }
}
