package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Vault configuration entity for password derivation salts, wrapped master keys,
 * and salted recovery question hashes.
 *
 * NOTE: The user's actual password or security answers are NEVER stored.
 * Only salts, salted verification hashes, and AES-GCM encrypted master keys are persisted.
 */
@Entity(tableName = "vault_config")
data class VaultConfig(
    @PrimaryKey val id: Int = 1,
    val isConfigured: Boolean = false,
    val passwordSaltHex: String = "",
    val wrappedMasterKeyPasswordHex: String = "",
    val masterKeyIvPasswordHex: String = "",
    val recoverySaltHex: String = "",
    val wrappedMasterKeyRecoveryHex: String = "",
    val masterKeyIvRecoveryHex: String = "",
    val securityQuestion1: String = "",
    val securityAnswerHash1: String = "",
    val securityQuestion2: String = "",
    val securityAnswerHash2: String = "",
    val securityQuestion3: String = "",
    val securityAnswerHash3: String = "",
    val autoLockTimeoutMs: Long = 60_000L, // Default: 1 minute
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
