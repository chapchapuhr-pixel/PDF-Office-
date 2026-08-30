package com.example.data.security

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

/**
 * Manages the in-memory Safe Area / Vault session lifecycle, master key security,
 * auto-lock countdowns, and temporary file sanitization.
 */
object VaultSessionManager {

    private var masterKey: ByteArray? = null
    private var lastActiveTime: Long = System.currentTimeMillis()
    private var autoLockTimeoutMs: Long = 60_000L // Default: 1 minute

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Default)
    private var autoLockJob: Job? = null

    /**
     * Unlock vault in memory with the decrypted Master Key.
     */
    fun unlock(key: ByteArray, timeoutMs: Long) {
        // Safely clear any previous key
        VaultCrypto.wipe(masterKey)
        
        masterKey = key.copyOf()
        autoLockTimeoutMs = timeoutMs
        lastActiveTime = System.currentTimeMillis()
        _isUnlocked.value = true

        startAutoLockMonitor()
    }

    /**
     * Lock the vault immediately, wipe the master key from memory, and delete all temporary decrypted files.
     */
    fun lock(context: Context? = null) {
        autoLockJob?.cancel()
        autoLockJob = null

        VaultCrypto.wipe(masterKey)
        masterKey = null
        _isUnlocked.value = false

        if (context != null) {
            clearDecryptedTempFiles(context)
        }
    }

    /**
     * Get the master key if currently unlocked; throws IllegalStateException if locked.
     */
    fun requireMasterKey(): ByteArray {
        val key = masterKey
        check(key != null && _isUnlocked.value) { "Safe Area is locked. Authentication required." }
        return key
    }

    /**
     * Update user activity timestamp to keep the session alive.
     */
    fun recordActivity() {
        lastActiveTime = System.currentTimeMillis()
    }

    /**
     * Update auto lock timeout configuration.
     */
    fun setAutoLockTimeout(timeoutMs: Long) {
        autoLockTimeoutMs = timeoutMs
        if (_isUnlocked.value) {
            startAutoLockMonitor()
        }
    }

    /**
     * Check if auto lock should trigger immediately or if timeout has elapsed.
     */
    fun checkAutoLock(context: Context? = null) {
        if (!_isUnlocked.value) return

        if (autoLockTimeoutMs == 0L) {
            // Immediate lock on leaving screen/app
            lock(context)
            return
        }

        val elapsed = System.currentTimeMillis() - lastActiveTime
        if (elapsed >= autoLockTimeoutMs) {
            lock(context)
        }
    }

    private fun startAutoLockMonitor() {
        autoLockJob?.cancel()
        if (autoLockTimeoutMs == 0L) return

        autoLockJob = scope.launch {
            while (isActive && _isUnlocked.value) {
                delay(5000L) // Check every 5 seconds
                val elapsed = System.currentTimeMillis() - lastActiveTime
                if (elapsed >= autoLockTimeoutMs) {
                    lock()
                    break
                }
            }
        }
    }

    /**
     * Called when the app or activity is sent to the background.
     */
    fun onAppBackgrounded(context: Context? = null) {
        if (autoLockTimeoutMs == 0L) {
            lock(context)
        } else {
            checkAutoLock(context)
        }
    }

    /**
     * Shred and purge all temporary decrypted files cached during document viewing.
     */
    fun clearDecryptedTempFiles(context: Context) {
        try {
            val tempDir = File(context.cacheDir, "vault_temp")
            if (tempDir.exists() && tempDir.isDirectory) {
                tempDir.listFiles()?.forEach { file ->
                    try {
                        // Overwrite with zeroes before deleting for extra security
                        if (file.isFile && file.length() > 0) {
                            file.writeBytes(ByteArray(file.length().toInt().coerceAtMost(1024 * 1024)))
                        }
                        file.delete()
                    } catch (ignored: Exception) {
                        file.delete()
                    }
                }
            }
        } catch (ignored: Exception) {
        }
    }
}
