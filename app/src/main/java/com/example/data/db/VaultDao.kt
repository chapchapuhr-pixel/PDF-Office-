package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.VaultConfig
import com.example.data.model.VaultDocument
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Safe Area / Vault operations.
 * Completely segregated from normal document queries.
 */
@Dao
interface VaultDao {

    // --- Vault Configuration ---
    @Query("SELECT * FROM vault_config WHERE id = 1 LIMIT 1")
    suspend fun getVaultConfig(): VaultConfig?

    @Query("SELECT * FROM vault_config WHERE id = 1 LIMIT 1")
    fun getVaultConfigFlow(): Flow<VaultConfig?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveVaultConfig(config: VaultConfig)

    @Query("DELETE FROM vault_config WHERE id = 1")
    suspend fun clearVaultConfig()

    // --- Vault Documents ---
    @Query("SELECT * FROM vault_documents ORDER BY dateAdded DESC")
    fun getAllVaultDocuments(): Flow<List<VaultDocument>>

    @Query("SELECT * FROM vault_documents WHERE id = :id LIMIT 1")
    suspend fun getVaultDocumentById(id: Long): VaultDocument?

    @Query("SELECT * FROM vault_documents WHERE category = :category ORDER BY dateAdded DESC")
    fun getVaultDocumentsByCategory(category: String): Flow<List<VaultDocument>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultDocument(document: VaultDocument): Long

    @Update
    suspend fun updateVaultDocument(document: VaultDocument)

    @Query("UPDATE vault_documents SET originalFileName = :newName WHERE id = :id")
    suspend fun renameVaultDocument(id: Long, newName: String)

    @Query("UPDATE vault_documents SET category = :newCategory WHERE id = :id")
    suspend fun updateCategory(id: Long, newCategory: String)

    @Query("DELETE FROM vault_documents WHERE id = :id")
    suspend fun deleteVaultDocumentById(id: Long)

    @Query("DELETE FROM vault_documents")
    suspend fun deleteAllVaultDocuments()

    @Query("SELECT COUNT(*) FROM vault_documents")
    suspend fun getVaultDocumentCount(): Int

    @Query("SELECT SUM(fileSizeBytes) FROM vault_documents")
    suspend fun getTotalVaultSizeBytes(): Long?
}
