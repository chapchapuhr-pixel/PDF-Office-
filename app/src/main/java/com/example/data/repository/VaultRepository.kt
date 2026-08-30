package com.example.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.db.VaultDao
import com.example.data.model.DocumentFileType
import com.example.data.model.VaultConfig
import com.example.data.model.VaultDocument
import com.example.data.security.VaultCrypto
import com.example.data.security.VaultSessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class VaultRepository(
    private val context: Context,
    private val vaultDao: VaultDao
) {
    private val vaultStorageDir: File = File(context.filesDir, "secure_vault").apply {
        if (!exists()) {
            mkdirs()
        }
    }

    private val tempDir: File = File(context.cacheDir, "vault_temp").apply {
        if (!exists()) {
            mkdirs()
        }
    }

    val isUnlocked: Flow<Boolean> = VaultSessionManager.isUnlocked

    fun getAllVaultDocuments(): Flow<List<VaultDocument>> = vaultDao.getAllVaultDocuments()

    fun getVaultDocumentsByCategory(category: String): Flow<List<VaultDocument>> =
        if (category == "All") vaultDao.getAllVaultDocuments() else vaultDao.getVaultDocumentsByCategory(category)

    fun getVaultConfigFlow(): Flow<VaultConfig?> = vaultDao.getVaultConfigFlow()

    suspend fun getVaultConfig(): VaultConfig? = withContext(Dispatchers.IO) {
        vaultDao.getVaultConfig()
    }

    suspend fun isVaultConfigured(): Boolean = withContext(Dispatchers.IO) {
        vaultDao.getVaultConfig()?.isConfigured == true
    }

    /**
     * Initial Vault Setup.
     * Generates Master Vault Key and wraps it with both Password Key and Recovery Key.
     */
    suspend fun setupVault(
        password: String,
        q1: String, a1: String,
        q2: String, a2: String,
        q3: String, a3: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(password.length >= 4) { "Password must be at least 4 characters" }
            require(a1.isNotBlank() && a2.isNotBlank() && a3.isNotBlank()) { "All security answers are required" }

            val masterKey = VaultCrypto.generateMasterKey()
            
            // 1. Password wrapping
            val passwordSalt = VaultCrypto.generateSalt()
            val passwordWrappingKey = VaultCrypto.deriveKey(password.toCharArray(), passwordSalt)
            val passwordIv = VaultCrypto.generateIv()
            val wrappedMasterKeyPassword = VaultCrypto.wrapMasterKey(masterKey, passwordWrappingKey, passwordIv)

            // 2. Recovery wrapping
            val recoverySalt = VaultCrypto.generateSalt()
            val recoveryWrappingKey = VaultCrypto.deriveRecoveryKey(q1, a1, q2, a2, q3, a3, recoverySalt)
            val recoveryIv = VaultCrypto.generateIv()
            val wrappedMasterKeyRecovery = VaultCrypto.wrapMasterKey(masterKey, recoveryWrappingKey, recoveryIv)

            // 3. Salted answer verification hashes
            val answerHash1 = VaultCrypto.hashSecurityAnswer(a1, recoverySalt)
            val answerHash2 = VaultCrypto.hashSecurityAnswer(a2, recoverySalt)
            val answerHash3 = VaultCrypto.hashSecurityAnswer(a3, recoverySalt)

            val config = VaultConfig(
                id = 1,
                isConfigured = true,
                passwordSaltHex = VaultCrypto.bytesToHex(passwordSalt),
                wrappedMasterKeyPasswordHex = VaultCrypto.bytesToHex(wrappedMasterKeyPassword),
                masterKeyIvPasswordHex = VaultCrypto.bytesToHex(passwordIv),
                recoverySaltHex = VaultCrypto.bytesToHex(recoverySalt),
                wrappedMasterKeyRecoveryHex = VaultCrypto.bytesToHex(wrappedMasterKeyRecovery),
                masterKeyIvRecoveryHex = VaultCrypto.bytesToHex(recoveryIv),
                securityQuestion1 = q1.trim(),
                securityAnswerHash1 = answerHash1,
                securityQuestion2 = q2.trim(),
                securityAnswerHash2 = answerHash2,
                securityQuestion3 = q3.trim(),
                securityAnswerHash3 = answerHash3,
                autoLockTimeoutMs = 60_000L,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            vaultDao.saveVaultConfig(config)
            VaultSessionManager.unlock(masterKey, config.autoLockTimeoutMs)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Unlock Vault using Password.
     */
    suspend fun unlockVault(password: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val config = vaultDao.getVaultConfig()
                ?: return@withContext Result.failure(IllegalStateException("Safe Area is not set up"))

            val passwordSalt = VaultCrypto.hexToBytes(config.passwordSaltHex)
            val wrappedMasterKey = VaultCrypto.hexToBytes(config.wrappedMasterKeyPasswordHex)
            val passwordIv = VaultCrypto.hexToBytes(config.masterKeyIvPasswordHex)

            val passwordWrappingKey = VaultCrypto.deriveKey(password.toCharArray(), passwordSalt)
            val masterKey = VaultCrypto.unwrapMasterKey(wrappedMasterKey, passwordWrappingKey, passwordIv)

            VaultSessionManager.unlock(masterKey, config.autoLockTimeoutMs)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
    }

    /**
     * Verify security answers and retrieve Master Key for password reset.
     */
    suspend fun verifySecurityAnswersAndUnwrapKey(
        a1: String,
        a2: String,
        a3: String
    ): Result<ByteArray> = withContext(Dispatchers.IO) {
        try {
            val config = vaultDao.getVaultConfig()
                ?: return@withContext Result.failure(IllegalStateException("Safe Area is not configured"))

            val recoverySalt = VaultCrypto.hexToBytes(config.recoverySaltHex)
            val recoveryWrappingKey = VaultCrypto.deriveRecoveryKey(
                config.securityQuestion1, a1,
                config.securityQuestion2, a2,
                config.securityQuestion3, a3,
                recoverySalt
            )

            val wrappedMasterKey = VaultCrypto.hexToBytes(config.wrappedMasterKeyRecoveryHex)
            val recoveryIv = VaultCrypto.hexToBytes(config.masterKeyIvRecoveryHex)

            val masterKey = VaultCrypto.unwrapMasterKey(wrappedMasterKey, recoveryWrappingKey, recoveryIv)
            Result.success(masterKey)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Incorrect security answers. Verification failed."))
        }
    }

    /**
     * Complete password reset using verified Master Key without losing any files.
     */
    suspend fun resetPasswordWithMasterKey(
        masterKey: ByteArray,
        newPassword: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(newPassword.length >= 4) { "New password must be at least 4 characters" }
            val config = vaultDao.getVaultConfig()
                ?: return@withContext Result.failure(IllegalStateException("Safe Area is not configured"))

            val newPasswordSalt = VaultCrypto.generateSalt()
            val newWrappingKey = VaultCrypto.deriveKey(newPassword.toCharArray(), newPasswordSalt)
            val newIv = VaultCrypto.generateIv()
            val newWrappedMasterKey = VaultCrypto.wrapMasterKey(masterKey, newWrappingKey, newIv)

            val updatedConfig = config.copy(
                passwordSaltHex = VaultCrypto.bytesToHex(newPasswordSalt),
                wrappedMasterKeyPasswordHex = VaultCrypto.bytesToHex(newWrappedMasterKey),
                masterKeyIvPasswordHex = VaultCrypto.bytesToHex(newIv),
                updatedAt = System.currentTimeMillis()
            )

            vaultDao.saveVaultConfig(updatedConfig)
            VaultSessionManager.unlock(masterKey, updatedConfig.autoLockTimeoutMs)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Change password when currently authenticated.
     */
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(newPassword.length >= 4) { "New password must be at least 4 characters" }
            val config = vaultDao.getVaultConfig()
                ?: return@withContext Result.failure(IllegalStateException("Safe Area is not configured"))

            val currentSalt = VaultCrypto.hexToBytes(config.passwordSaltHex)
            val currentWrappedKey = VaultCrypto.hexToBytes(config.wrappedMasterKeyPasswordHex)
            val currentIv = VaultCrypto.hexToBytes(config.masterKeyIvPasswordHex)

            val currentWrappingKey = VaultCrypto.deriveKey(currentPassword.toCharArray(), currentSalt)
            val masterKey = VaultCrypto.unwrapMasterKey(currentWrappedKey, currentWrappingKey, currentIv)

            // Re-wrap with new password
            val newSalt = VaultCrypto.generateSalt()
            val newWrappingKey = VaultCrypto.deriveKey(newPassword.toCharArray(), newSalt)
            val newIv = VaultCrypto.generateIv()
            val newWrappedKey = VaultCrypto.wrapMasterKey(masterKey, newWrappingKey, newIv)

            val updatedConfig = config.copy(
                passwordSaltHex = VaultCrypto.bytesToHex(newSalt),
                wrappedMasterKeyPasswordHex = VaultCrypto.bytesToHex(newWrappedKey),
                masterKeyIvPasswordHex = VaultCrypto.bytesToHex(newIv),
                updatedAt = System.currentTimeMillis()
            )

            vaultDao.saveVaultConfig(updatedConfig)
            VaultSessionManager.unlock(masterKey, updatedConfig.autoLockTimeoutMs)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Current password is incorrect."))
        }
    }

    /**
     * Change security questions and answers while authenticated.
     */
    suspend fun changeSecurityQuestions(
        q1: String, a1: String,
        q2: String, a2: String,
        q3: String, a3: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(a1.isNotBlank() && a2.isNotBlank() && a3.isNotBlank()) { "All answers must be filled" }
            val config = vaultDao.getVaultConfig()
                ?: return@withContext Result.failure(IllegalStateException("Safe Area is not configured"))

            val masterKey = VaultSessionManager.requireMasterKey()

            val newRecoverySalt = VaultCrypto.generateSalt()
            val newRecoveryKey = VaultCrypto.deriveRecoveryKey(q1, a1, q2, a2, q3, a3, newRecoverySalt)
            val newRecoveryIv = VaultCrypto.generateIv()
            val newWrappedRecoveryKey = VaultCrypto.wrapMasterKey(masterKey, newRecoveryKey, newRecoveryIv)

            val answerHash1 = VaultCrypto.hashSecurityAnswer(a1, newRecoverySalt)
            val answerHash2 = VaultCrypto.hashSecurityAnswer(a2, newRecoverySalt)
            val answerHash3 = VaultCrypto.hashSecurityAnswer(a3, newRecoverySalt)

            val updatedConfig = config.copy(
                recoverySaltHex = VaultCrypto.bytesToHex(newRecoverySalt),
                wrappedMasterKeyRecoveryHex = VaultCrypto.bytesToHex(newWrappedRecoveryKey),
                masterKeyIvRecoveryHex = VaultCrypto.bytesToHex(newRecoveryIv),
                securityQuestion1 = q1.trim(),
                securityAnswerHash1 = answerHash1,
                securityQuestion2 = q2.trim(),
                securityAnswerHash2 = answerHash2,
                securityQuestion3 = q3.trim(),
                securityAnswerHash3 = answerHash3,
                updatedAt = System.currentTimeMillis()
            )

            vaultDao.saveVaultConfig(updatedConfig)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update auto lock timeout duration.
     */
    suspend fun updateAutoLockTimeout(timeoutMs: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val config = vaultDao.getVaultConfig() ?: return@withContext Result.failure(IllegalStateException("Not configured"))
            val updated = config.copy(autoLockTimeoutMs = timeoutMs)
            vaultDao.saveVaultConfig(updated)
            VaultSessionManager.setAutoLockTimeout(timeoutMs)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Lock the vault immediately.
     */
    fun lockVault() {
        VaultSessionManager.lock(context)
    }

    /**
     * Delete and destroy the entire vault securely.
     */
    suspend fun deleteVault(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            VaultSessionManager.lock(context)
            // Shred all files in vault storage directory
            vaultStorageDir.listFiles()?.forEach { file ->
                try {
                    if (file.isFile) {
                        file.writeBytes(ByteArray(file.length().toInt().coerceAtMost(1024 * 1024)))
                    }
                    file.delete()
                } catch (ignored: Exception) {
                    file.delete()
                }
            }
            vaultDao.deleteAllVaultDocuments()
            vaultDao.clearVaultConfig()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Import a document into Safe Area with AES-256-GCM encryption.
     * Original document remains untouched.
     */
    suspend fun importDocument(uri: Uri, targetCategory: String = "Documents"): Result<VaultDocument> = withContext(Dispatchers.IO) {
        try {
            val masterKey = VaultSessionManager.requireMasterKey()

            // Resolve file name and size
            var originalName = "Document_${System.currentTimeMillis()}"
            var originalSize = 0L

            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx != -1) {
                        originalName = cursor.getString(nameIdx) ?: originalName
                    }
                    if (sizeIdx != -1) {
                        originalSize = cursor.getLong(sizeIdx)
                    }
                }
            }

            // Sanitize file name to prevent path traversal attacks
            val safeFileName = File(originalName).name.replace("[/\\\\:*?\"<>|]".toRegex(), "_")

            // Read file bytes
            val inputBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(IllegalArgumentException("Cannot read source file"))

            if (originalSize == 0L) {
                originalSize = inputBytes.size.toLong()
            }

            // Encrypt using AES-256-GCM with unique 12-byte IV
            val encryptedBytes = VaultCrypto.encryptFileBytes(inputBytes, masterKey)

            // Save encrypted file with random unique name in private vault storage
            val encryptedFileName = "vault_enc_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.dat"
            val targetEncryptedFile = File(vaultStorageDir, encryptedFileName)
            FileOutputStream(targetEncryptedFile).use { it.write(encryptedBytes) }

            // Determine file type
            val fileType = DocumentFileType.fromExtension(safeFileName.substringAfterLast('.', ""))

            val vaultDoc = VaultDocument(
                encryptedFileName = encryptedFileName,
                originalFileName = safeFileName,
                fileType = fileType,
                fileSizeBytes = originalSize,
                category = if (targetCategory == "All") "Documents" else targetCategory,
                dateAdded = System.currentTimeMillis(),
                lastAccessed = System.currentTimeMillis()
            )

            val id = vaultDao.insertVaultDocument(vaultDoc)
            VaultSessionManager.recordActivity()
            Result.success(vaultDoc.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Decrypt a vault document for viewing/editing into a secure temporary cache file.
     * Returns the file Uri to open in viewer.
     */
    suspend fun decryptDocumentToTempFile(vaultDoc: VaultDocument): Result<File> = withContext(Dispatchers.IO) {
        try {
            val masterKey = VaultSessionManager.requireMasterKey()
            val encryptedFile = File(vaultStorageDir, vaultDoc.encryptedFileName)
            if (!encryptedFile.exists()) {
                return@withContext Result.failure(IllegalStateException("Encrypted file not found on disk"))
            }

            val encryptedBytes = encryptedFile.readBytes()
            val decryptedBytes = VaultCrypto.decryptFileBytes(encryptedBytes, masterKey)

            val tempFile = File(tempDir, "temp_view_${System.currentTimeMillis()}_${vaultDoc.originalFileName}")
            FileOutputStream(tempFile).use { it.write(decryptedBytes) }

            vaultDao.updateVaultDocument(vaultDoc.copy(lastAccessed = System.currentTimeMillis()))
            VaultSessionManager.recordActivity()
            Result.success(tempFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Export a vault document to external destination Uri or Downloads.
     */
    suspend fun exportDocument(vaultDoc: VaultDocument, destinationUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val masterKey = VaultSessionManager.requireMasterKey()
            val encryptedFile = File(vaultStorageDir, vaultDoc.encryptedFileName)
            if (!encryptedFile.exists()) {
                return@withContext Result.failure(IllegalStateException("Encrypted file not found on disk"))
            }

            val encryptedBytes = encryptedFile.readBytes()
            val decryptedBytes = VaultCrypto.decryptFileBytes(encryptedBytes, masterKey)

            context.contentResolver.openOutputStream(destinationUri)?.use { outStream ->
                outStream.write(decryptedBytes)
            } ?: return@withContext Result.failure(IllegalStateException("Unable to open export destination stream"))

            VaultSessionManager.recordActivity()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Rename a vault document.
     */
    suspend fun renameDocument(id: Long, newName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(newName.isNotBlank()) { "Document name cannot be empty" }
            val cleanName = File(newName.trim()).name.replace("[/\\\\:*?\"<>|]".toRegex(), "_")
            vaultDao.renameVaultDocument(id, cleanName)
            VaultSessionManager.recordActivity()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Move document to category/folder.
     */
    suspend fun updateDocumentCategory(id: Long, newCategory: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            vaultDao.updateCategory(id, newCategory.trim())
            VaultSessionManager.recordActivity()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete document from vault.
     */
    suspend fun deleteDocument(vaultDoc: VaultDocument): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val encryptedFile = File(vaultStorageDir, vaultDoc.encryptedFileName)
            if (encryptedFile.exists()) {
                try {
                    if (encryptedFile.isFile) {
                        encryptedFile.writeBytes(ByteArray(encryptedFile.length().toInt().coerceAtMost(1024 * 1024)))
                    }
                    encryptedFile.delete()
                } catch (ignored: Exception) {
                    encryptedFile.delete()
                }
            }
            vaultDao.deleteVaultDocumentById(vaultDoc.id)
            VaultSessionManager.recordActivity()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
