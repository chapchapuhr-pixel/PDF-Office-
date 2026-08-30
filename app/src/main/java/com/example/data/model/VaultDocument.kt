package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing an encrypted document stored exclusively inside Safe Area.
 * Stored in a separate table from normal documents.
 */
@Entity(tableName = "vault_documents")
data class VaultDocument(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val encryptedFileName: String,     // e.g. "vault_doc_1725000000_abc123.enc"
    val originalFileName: String,      // e.g. "Confidential_Agreement.pdf"
    val fileType: DocumentFileType,    // PDF, WORD, EXCEL, POWERPOINT, TEXT, IMAGE, OTHER
    val fileSizeBytes: Long,
    val category: String = "Documents", // e.g. "Documents", "PDFs", "Finance", "Personal", "Images", "Other"
    val dateAdded: Long = System.currentTimeMillis(),
    val lastAccessed: Long = System.currentTimeMillis(),
    val isStarred: Boolean = false,
    val notes: String = ""
) {
    val formattedFileSize: String
        get() {
            val kb = fileSizeBytes / 1024.0
            val mb = kb / 1024.0
            return when {
                mb >= 1.0 -> String.format(java.util.Locale.US, "%.1f MB", mb)
                kb >= 1.0 -> String.format(java.util.Locale.US, "%.1f KB", kb)
                else -> "$fileSizeBytes B"
            }
        }
}
