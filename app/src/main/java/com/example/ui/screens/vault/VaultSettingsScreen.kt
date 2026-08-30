package com.example.ui.screens.vault

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.ColorPdfRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultSettingsScreen(
    viewModel: VaultViewModel = viewModel(),
    onBack: () -> Unit,
    onVaultDeletedOrLocked: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showChangeQuestionsDialog by remember { mutableStateOf(false) }
    var showAutoLockDialog by remember { mutableStateOf(false) }
    var showDeleteVaultDialog by remember { mutableStateOf(false) }
    var showSecurityAuditDialog by remember { mutableStateOf(false) }

    val autoLockOptions = listOf(
        Pair("Immediately upon leaving", 0L),
        Pair("1 Minute (Default)", 60_000L),
        Pair("5 Minutes", 300_000L),
        Pair("15 Minutes", 900_000L),
        Pair("30 Minutes", 1_800_000L)
    )

    val currentTimeoutLabel = autoLockOptions.find { it.second == uiState.config?.autoLockTimeoutMs }?.first ?: "1 Minute"

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = {
                    Text(
                        text = "Safe Area Settings",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("vault_settings_column")
        ) {
            // Header Vault Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ColorPdfRed)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Safe Area Security Suite",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "AES-256-GCM • Zero-Knowledge Architecture",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SECURITY CONFIGURATION SECTION
            Text(
                text = "SECURITY & CREDENTIALS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ColorPdfRed,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column {
                    VaultSettingsRow(
                        icon = Icons.Filled.Key,
                        title = "Change Password",
                        subtitle = "Update master vault password (re-wraps key safely)",
                        onClick = { showChangePasswordDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    VaultSettingsRow(
                        icon = Icons.Filled.QuestionAnswer,
                        title = "Change Security Questions",
                        subtitle = "Configure recovery questions used for password reset",
                        onClick = { showChangeQuestionsDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    VaultSettingsRow(
                        icon = Icons.Filled.Timer,
                        title = "Auto-Lock Timeout",
                        subtitle = "Current: $currentTimeoutLabel",
                        onClick = { showAutoLockDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // VAULT ACTIONS SECTION
            Text(
                text = "VAULT ACTIONS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ColorPdfRed,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column {
                    VaultSettingsRow(
                        icon = Icons.Filled.Lock,
                        title = "Lock Safe Area Now",
                        subtitle = "Immediately lock vault and wipe session keys",
                        onClick = {
                            viewModel.lockNow()
                            onVaultDeletedOrLocked()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    VaultSettingsRow(
                        icon = Icons.Outlined.Shield,
                        title = "Security & Encryption Details",
                        subtitle = "Inspect cryptography specifications and local isolation",
                        onClick = { showSecurityAuditDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // DESTRUCTIVE ACTION
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f))
            ) {
                VaultSettingsRow(
                    icon = Icons.Filled.DeleteForever,
                    title = "Delete Safe Area",
                    subtitle = "Permanently destroy vault, encrypted files, and reset password",
                    iconColor = MaterialTheme.colorScheme.error,
                    textColor = MaterialTheme.colorScheme.error,
                    onClick = { showDeleteVaultDialog = true }
                )
            }
        }
    }

    // =========================================================================
    // CHANGE PASSWORD DIALOG
    // =========================================================================
    if (showChangePasswordDialog) {
        var currentPwd by remember { mutableStateOf("") }
        var newPwd by remember { mutableStateOf("") }
        var confirmNewPwd by remember { mutableStateOf("") }
        var showPwd by remember { mutableStateOf(false) }
        var errorText by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showChangePasswordDialog = false },
            title = { Text("Change Master Password", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Enter your current password followed by your new password.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = currentPwd,
                        onValueChange = { currentPwd = it; errorText = null },
                        label = { Text("Current Password") },
                        singleLine = true,
                        visualTransformation = if (showPwd) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPwd = !showPwd }) {
                                Icon(if (showPwd) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = newPwd,
                        onValueChange = { newPwd = it; errorText = null },
                        label = { Text("New Password (min 4 chars)") },
                        singleLine = true,
                        visualTransformation = if (showPwd) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = confirmNewPwd,
                        onValueChange = { confirmNewPwd = it; errorText = null },
                        label = { Text("Confirm New Password") },
                        singleLine = true,
                        visualTransformation = if (showPwd) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorText != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(errorText!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (currentPwd.isBlank()) {
                            errorText = "Please enter your current password."
                        } else if (newPwd.length < 4) {
                            errorText = "New password must be at least 4 characters."
                        } else if (newPwd != confirmNewPwd) {
                            errorText = "New passwords do not match."
                        } else {
                            viewModel.changePassword(currentPwd, newPwd, confirmNewPwd) {
                                showChangePasswordDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
                ) {
                    Text("Update Password")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePasswordDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // =========================================================================
    // CHANGE SECURITY QUESTIONS DIALOG
    // =========================================================================
    if (showChangeQuestionsDialog && uiState.config != null) {
        var q1 by remember { mutableStateOf(uiState.config!!.securityQuestion1.ifEmpty { PRESET_SECURITY_QUESTIONS[0] }) }
        var a1 by remember { mutableStateOf("") }
        var q2 by remember { mutableStateOf(uiState.config!!.securityQuestion2.ifEmpty { PRESET_SECURITY_QUESTIONS[1] }) }
        var a2 by remember { mutableStateOf("") }
        var q3 by remember { mutableStateOf(uiState.config!!.securityQuestion3.ifEmpty { PRESET_SECURITY_QUESTIONS[2] }) }
        var a3 by remember { mutableStateOf("") }
        var errorText by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showChangeQuestionsDialog = false },
            title = { Text("Change Security Questions", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Enter new security questions and answers. Previous answers are never displayed.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    SecurityQuestionField(selectedQuestion = q1, onQuestionChange = { q1 = it }, answer = a1, onAnswerChange = { a1 = it; errorText = null }, questionNumber = 1)
                    Spacer(modifier = Modifier.height(10.dp))
                    SecurityQuestionField(selectedQuestion = q2, onQuestionChange = { q2 = it }, answer = a2, onAnswerChange = { a2 = it; errorText = null }, questionNumber = 2)
                    Spacer(modifier = Modifier.height(10.dp))
                    SecurityQuestionField(selectedQuestion = q3, onQuestionChange = { q3 = it }, answer = a3, onAnswerChange = { a3 = it; errorText = null }, questionNumber = 3)

                    if (errorText != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(errorText!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (a1.isBlank() || a2.isBlank() || a3.isBlank()) {
                            errorText = "Please answer all three questions."
                        } else {
                            viewModel.changeSecurityQuestions(q1, a1, q2, a2, q3, a3) {
                                showChangeQuestionsDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
                ) {
                    Text("Save Questions")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangeQuestionsDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // =========================================================================
    // AUTO-LOCK TIMEOUT DIALOG
    // =========================================================================
    if (showAutoLockDialog) {
        var selectedTimeout by remember { mutableStateOf(uiState.config?.autoLockTimeoutMs ?: 60_000L) }
        AlertDialog(
            onDismissRequest = { showAutoLockDialog = false },
            title = { Text("Auto-Lock Timeout", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Choose how quickly Safe Area locks after inactivity:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    autoLockOptions.forEach { (label, ms) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTimeout = ms }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedTimeout == ms,
                                onClick = { selectedTimeout = ms },
                                colors = RadioButtonDefaults.colors(selectedColor = ColorPdfRed)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateAutoLockTimeout(selectedTimeout)
                        showAutoLockDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAutoLockDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // =========================================================================
    // DELETE VAULT CONFIRMATION DIALOG
    // =========================================================================
    if (showDeleteVaultDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteVaultDialog = false },
            icon = { Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(32.dp)) },
            title = { Text("Delete Safe Area?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "WARNING: This will permanently wipe all encrypted files stored inside Safe Area and remove your master password. " +
                    "Files outside Safe Area will not be affected. This action CANNOT be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteVault {
                            showDeleteVaultDialog = false
                            onVaultDeletedOrLocked()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteVaultDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // =========================================================================
    // SECURITY AUDIT / ENCRYPTION INFO DIALOG
    // =========================================================================
    if (showSecurityAuditDialog) {
        AlertDialog(
            onDismissRequest = { showSecurityAuditDialog = false },
            icon = { Icon(Icons.Filled.Security, contentDescription = null, tint = ColorPdfRed) },
            title = { Text("Safe Area Cryptography Specs", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SecurityInfoRow(label = "Primary File Encryption", value = "AES-256-GCM with 128-bit authentication tag")
                    SecurityInfoRow(label = "Key Derivation Function (KDF)", value = "PBKDF2WithHmacSHA256 (100,000 iterations)")
                    SecurityInfoRow(label = "Salt & Nonces", value = "16-byte random salts + 12-byte per-file random IVs")
                    SecurityInfoRow(label = "Master Key Architecture", value = "Dual-wrapped AES-256 (Password & Zero-Knowledge Recovery)")
                    SecurityInfoRow(label = "Security Answer Storage", value = "Salted cryptographic SHA-256 hashes (never plaintext)")
                    SecurityInfoRow(label = "Memory Hygiene", value = "Cryptographic arrays zeroed out on lock / timeout")
                    SecurityInfoRow(label = "Data Isolation", value = "100% segregated local sandbox, excluded from normal queries")
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSecurityAuditDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun VaultSettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    iconColor: Color = ColorPdfRed,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconColor.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(20.dp))
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = textColor)
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
    }
}
