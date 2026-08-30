package com.example.ui.screens.vault

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.DocuProDatabase
import com.example.data.model.VaultConfig
import com.example.data.model.VaultDocument
import com.example.data.repository.VaultRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class VaultUiState(
    val isConfigured: Boolean = false,
    val isUnlocked: Boolean = false,
    val selectedCategory: String = "All",
    val documents: List<VaultDocument> = emptyList(),
    val config: VaultConfig? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val recoveredMasterKey: ByteArray? = null // Temporary key during forgot-password flow
)

class VaultViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DocuProDatabase.getDatabase(application)
    val repository = VaultRepository(application, db.vaultDao())

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _successMessage = MutableStateFlow<String?>(null)
    private val _recoveredMasterKey = MutableStateFlow<ByteArray?>(null)

    val uiState: StateFlow<VaultUiState> = combine(
        repository.getVaultConfigFlow(),
        repository.isUnlocked,
        _selectedCategory,
        repository.getAllVaultDocuments(),
        _isLoading,
        _errorMessage,
        _successMessage,
        _recoveredMasterKey
    ) { params ->
        val config = params[0] as? VaultConfig
        val isUnlocked = params[1] as Boolean
        val selectedCategory = params[2] as String
        @Suppress("UNCHECKED_CAST")
        val allDocs = params[3] as List<VaultDocument>
        val isLoading = params[4] as Boolean
        val error = params[5] as? String
        val success = params[6] as? String
        val recoveredKey = params[7] as? ByteArray

        val filteredDocs = if (selectedCategory == "All") {
            allDocs
        } else {
            allDocs.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        }

        VaultUiState(
            isConfigured = config?.isConfigured == true,
            isUnlocked = isUnlocked,
            selectedCategory = selectedCategory,
            documents = filteredDocs,
            config = config,
            isLoading = isLoading,
            errorMessage = error,
            successMessage = success,
            recoveredMasterKey = recoveredKey
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VaultUiState()
    )

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        repository.lockVault() // activity check handled safely
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun setupVault(
        password: String,
        confirmPassword: String,
        q1: String, a1: String,
        q2: String, a2: String,
        q3: String, a3: String,
        onSuccess: () -> Unit
    ) {
        if (password.length < 4) {
            _errorMessage.value = "Password must be at least 4 characters"
            return
        }
        if (password != confirmPassword) {
            _errorMessage.value = "Passwords do not match. Please re-enter."
            return
        }
        if (a1.isBlank() || a2.isBlank() || a3.isBlank()) {
            _errorMessage.value = "Please answer all three security questions."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.setupVault(password, q1, a1, q2, a2, q3, a3)
            _isLoading.value = false
            if (result.isSuccess) {
                _successMessage.value = "Safe Area initialized & secured with AES-256-GCM!"
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Setup failed. Please try again."
            }
        }
    }

    fun unlockVault(password: String, onSuccess: () -> Unit = {}) {
        if (password.isBlank()) {
            _errorMessage.value = "Please enter your password"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.unlockVault(password)
            _isLoading.value = false
            if (result.isSuccess) {
                _successMessage.value = "Vault Unlocked"
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Incorrect password"
            }
        }
    }

    fun verifySecurityAnswersForRecovery(
        a1: String,
        a2: String,
        a3: String,
        onSuccess: () -> Unit
    ) {
        if (a1.isBlank() || a2.isBlank() || a3.isBlank()) {
            _errorMessage.value = "Please answer all security questions"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.verifySecurityAnswersAndUnwrapKey(a1, a2, a3)
            _isLoading.value = false
            if (result.isSuccess) {
                _recoveredMasterKey.value = result.getOrNull()
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Incorrect answers. Verification failed."
            }
        }
    }

    fun completePasswordReset(
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        val masterKey = _recoveredMasterKey.value
        if (masterKey == null) {
            _errorMessage.value = "Session expired. Please re-verify security answers."
            return
        }
        if (newPassword.length < 4) {
            _errorMessage.value = "New password must be at least 4 characters"
            return
        }
        if (newPassword != confirmPassword) {
            _errorMessage.value = "Passwords do not match"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.resetPasswordWithMasterKey(masterKey, newPassword)
            _isLoading.value = false
            _recoveredMasterKey.value = null
            if (result.isSuccess) {
                _successMessage.value = "Password reset successfully! Vault unlocked."
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Reset failed"
            }
        }
    }

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        if (newPassword.length < 4) {
            _errorMessage.value = "New password must be at least 4 characters"
            return
        }
        if (newPassword != confirmPassword) {
            _errorMessage.value = "New passwords do not match"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.changePassword(currentPassword, newPassword)
            _isLoading.value = false
            if (result.isSuccess) {
                _successMessage.value = "Password changed successfully"
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Current password incorrect"
            }
        }
    }

    fun changeSecurityQuestions(
        q1: String, a1: String,
        q2: String, a2: String,
        q3: String, a3: String,
        onSuccess: () -> Unit
    ) {
        if (a1.isBlank() || a2.isBlank() || a3.isBlank()) {
            _errorMessage.value = "All security answers are required"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.changeSecurityQuestions(q1, a1, q2, a2, q3, a3)
            _isLoading.value = false
            if (result.isSuccess) {
                _successMessage.value = "Security questions updated securely"
                onSuccess()
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Failed to update questions"
            }
        }
    }

    fun updateAutoLockTimeout(timeoutMs: Long) {
        viewModelScope.launch {
            repository.updateAutoLockTimeout(timeoutMs)
            _successMessage.value = "Auto-lock timeout updated"
        }
    }

    fun lockNow() {
        repository.lockVault()
        _successMessage.value = "Safe Area Locked"
    }

    fun deleteVault(onComplete: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.deleteVault()
            _isLoading.value = false
            if (result.isSuccess) {
                _successMessage.value = "Safe Area reset & destroyed"
                onComplete()
            } else {
                _errorMessage.value = "Failed to reset vault"
            }
        }
    }

    fun importDocument(uri: Uri, targetCategory: String = "Documents") {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.importDocument(uri, targetCategory)
            _isLoading.value = false
            if (result.isSuccess) {
                _successMessage.value = "Document encrypted & imported into Safe Area!"
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Failed to import document"
            }
        }
    }

    fun decryptAndOpenDocument(vaultDoc: VaultDocument, onReady: (File) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.decryptDocumentToTempFile(vaultDoc)
            _isLoading.value = false
            if (result.isSuccess) {
                result.getOrNull()?.let { onReady(it) }
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Decryption failed or corrupted file"
            }
        }
    }

    fun exportDocument(vaultDoc: VaultDocument, destinationUri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.exportDocument(vaultDoc, destinationUri)
            _isLoading.value = false
            if (result.isSuccess) {
                _successMessage.value = "Document exported successfully!"
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Failed to export document"
            }
        }
    }

    fun renameDocument(id: Long, newName: String) {
        viewModelScope.launch {
            val result = repository.renameDocument(id, newName)
            if (result.isSuccess) {
                _successMessage.value = "Document renamed"
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Rename failed"
            }
        }
    }

    fun updateCategory(id: Long, newCategory: String) {
        viewModelScope.launch {
            val result = repository.updateDocumentCategory(id, newCategory)
            if (result.isSuccess) {
                _successMessage.value = "Folder updated"
            }
        }
    }

    fun deleteDocument(vaultDoc: VaultDocument) {
        viewModelScope.launch {
            val result = repository.deleteDocument(vaultDoc)
            if (result.isSuccess) {
                _successMessage.value = "Document permanently removed from vault"
            } else {
                _errorMessage.value = "Failed to delete document"
            }
        }
    }
}
