package com.example.data.security

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Arrays
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Enterprise-grade cryptographic security utility for Safe Area / Secure Vault.
 * Uses AES-256-GCM authenticated encryption and PBKDF2-HMAC-SHA256 key derivation.
 */
object VaultCrypto {

    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val AES_GCM_ALGORITHM = "AES/GCM/NoPadding"
    private const val KEY_ALGORITHM_AES = "AES"
    
    const val KEY_LENGTH_BITS = 256
    const val GCM_IV_LENGTH_BYTES = 12
    const val GCM_TAG_LENGTH_BITS = 128
    const val SALT_LENGTH_BYTES = 16
    const val PBKDF2_ITERATIONS = 100_000

    private val secureRandom = SecureRandom()

    /**
     * Generate a cryptographically secure 256-bit random Master Vault Key.
     */
    fun generateMasterKey(): ByteArray {
        val key = ByteArray(32) // 256 bits
        secureRandom.nextBytes(key)
        return key
    }

    /**
     * Generate a cryptographically secure random salt.
     */
    fun generateSalt(length: Int = SALT_LENGTH_BYTES): ByteArray {
        val salt = ByteArray(length)
        secureRandom.nextBytes(salt)
        return salt
    }

    /**
     * Generate a cryptographically secure random 12-byte IV for AES-GCM.
     */
    fun generateIv(): ByteArray {
        val iv = ByteArray(GCM_IV_LENGTH_BYTES)
        secureRandom.nextBytes(iv)
        return iv
    }

    /**
     * Derive a 256-bit AES key from a password and salt using PBKDF2-HMAC-SHA256 (100,000 rounds).
     */
    fun deriveKey(password: CharArray, salt: ByteArray, iterations: Int = PBKDF2_ITERATIONS): SecretKey {
        val keySpec = PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
        val keyBytes = factory.generateSecret(keySpec).encoded
        return SecretKeySpec(keyBytes, KEY_ALGORITHM_AES)
    }

    /**
     * Wrap (encrypt) the master key using a derived wrapping key.
     */
    fun wrapMasterKey(masterKeyBytes: ByteArray, wrappingKey: SecretKey, iv: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(AES_GCM_ALGORITHM)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.ENCRYPT_MODE, wrappingKey, spec)
        return cipher.doFinal(masterKeyBytes)
    }

    /**
     * Unwrap (decrypt) the master key using a derived wrapping key.
     * Throws an exception if authentication fails (wrong password/answers).
     */
    fun unwrapMasterKey(wrappedMasterKey: ByteArray, wrappingKey: SecretKey, iv: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(AES_GCM_ALGORITHM)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, wrappingKey, spec)
        return cipher.doFinal(wrappedMasterKey)
    }

    /**
     * Encrypt file bytes using AES-256-GCM with the Master Key.
     * The returned ByteArray has the format: [12-byte IV] + [Ciphertext with GCM tag].
     */
    fun encryptFileBytes(fileBytes: ByteArray, masterKey: ByteArray): ByteArray {
        val iv = generateIv()
        val keySpec = SecretKeySpec(masterKey, KEY_ALGORITHM_AES)
        val cipher = Cipher.getInstance(AES_GCM_ALGORITHM)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, spec)
        val encryptedData = cipher.doFinal(fileBytes)

        val output = ByteArray(iv.size + encryptedData.size)
        System.arraycopy(iv, 0, output, 0, iv.size)
        System.arraycopy(encryptedData, 0, output, iv.size, encryptedData.size)
        return output
    }

    /**
     * Decrypt file bytes using AES-256-GCM with the Master Key.
     * Expects input format: [12-byte IV] + [Ciphertext with GCM tag].
     */
    fun decryptFileBytes(encryptedFileBytes: ByteArray, masterKey: ByteArray): ByteArray {
        require(encryptedFileBytes.size > GCM_IV_LENGTH_BYTES) { "Corrupted or invalid encrypted file data" }
        
        val iv = ByteArray(GCM_IV_LENGTH_BYTES)
        System.arraycopy(encryptedFileBytes, 0, iv, 0, GCM_IV_LENGTH_BYTES)
        
        val ciphertextLength = encryptedFileBytes.size - GCM_IV_LENGTH_BYTES
        val ciphertext = ByteArray(ciphertextLength)
        System.arraycopy(encryptedFileBytes, GCM_IV_LENGTH_BYTES, ciphertext, 0, ciphertextLength)

        val keySpec = SecretKeySpec(masterKey, KEY_ALGORITHM_AES)
        val cipher = Cipher.getInstance(AES_GCM_ALGORITHM)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, keySpec, spec)
        return cipher.doFinal(ciphertext)
    }

    /**
     * Generate a salted cryptographic SHA-256 hash for verifying security questions.
     * Answers are normalized (trimmed and lowercased) before hashing.
     */
    fun hashSecurityAnswer(answer: String, salt: ByteArray): String {
        val normalized = answer.trim().lowercase(java.util.Locale.ROOT)
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        val hash = digest.digest(normalized.toByteArray(StandardCharsets.UTF_8))
        return bytesToHex(hash)
    }

    /**
     * Derive a recovery key from normalized security questions & answers.
     */
    fun deriveRecoveryKey(
        q1: String, a1: String,
        q2: String, a2: String,
        q3: String, a3: String,
        salt: ByteArray
    ): SecretKey {
        val combined = buildString {
            append(q1.trim()).append("::").append(a1.trim().lowercase(java.util.Locale.ROOT)).append("||")
            append(q2.trim()).append("::").append(a2.trim().lowercase(java.util.Locale.ROOT)).append("||")
            append(q3.trim()).append("::").append(a3.trim().lowercase(java.util.Locale.ROOT))
        }
        return deriveKey(combined.toCharArray(), salt, PBKDF2_ITERATIONS)
    }

    /**
     * Safely zero out sensitive byte array from memory.
     */
    fun wipe(bytes: ByteArray?) {
        if (bytes != null) {
            Arrays.fill(bytes, 0.toByte())
        }
    }

    /**
     * Safely zero out char array from memory.
     */
    fun wipe(chars: CharArray?) {
        if (chars != null) {
            Arrays.fill(chars, '0')
        }
    }

    fun bytesToHex(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            sb.append(String.format("%02x", b))
        }
        return sb.toString()
    }

    fun hexToBytes(hex: String): ByteArray {
        val len = hex.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(hex[i], 16) shl 4) + Character.digit(hex[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }
}
