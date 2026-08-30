package com.example.ui.screens.vault

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.VaultDocument
import com.example.ui.screens.vault.components.VaultDocumentCard
import com.example.ui.theme.ColorPdfRed
import java.io.File

val PRESET_SECURITY_QUESTIONS = listOf(
    "What was the name of your first school?",
    "What was your childhood nickname?",
    "What was the name of your first pet?",
    "In what city or town were you born?",
    "What was the model of your first car?",
    "What is your all-time favorite book?"
)

val VAULT_CATEGORIES = listOf(
    "All",
    "Documents",
    "PDFs",
    "Spreadsheets",
    "Images",
    "Finance",
    "Personal",
    "Other"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    viewModel: VaultViewModel = viewModel(),
    onBack: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenDecryptedDocument: (File, String) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showForgotRecoveryDialog by remember { mutableStateOf(false) }
    var documentToRename by remember { mutableStateOf<VaultDocument?>(null) }
    var documentToChangeFolder by remember { mutableStateOf<VaultDocument?>(null) }
    var documentToDelete by remember { mutableStateOf<VaultDocument?>(null) }
    var documentToShowInfo by remember { mutableStateOf<VaultDocument?>(null) }
    var documentToExport by remember { mutableStateOf<VaultDocument?>(null) }

    // File Picker for importing documents into Safe Area
    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importDocument(uri, uiState.selectedCategory)
        }
    }

    // Export Document Location Picker
    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { destinationUri: Uri? ->
        if (destinationUri != null && documentToExport != null) {
            viewModel.exportDocument(documentToExport!!, destinationUri)
            documentToExport = null
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(ColorPdfRed.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.isUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                contentDescription = "Safe Area",
                                tint = ColorPdfRed,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Safe Area",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (uiState.isConfigured && uiState.isUnlocked) {
                        IconButton(onClick = { viewModel.lockNow() }) {
                            Icon(Icons.Filled.Lock, contentDescription = "Lock Now", tint = ColorPdfRed)
                        }
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(Icons.Filled.Settings, contentDescription = "Vault Settings")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                !uiState.isConfigured -> {
                    // 1. FIRST-TIME SETUP FLOW
                    VaultSetupContent(
                        isLoading = uiState.isLoading,
                        onCompleteSetup = { pwd, confirm, q1, a1, q2, a2, q3, a3 ->
                            viewModel.setupVault(pwd, confirm, q1, a1, q2, a2, q3, a3) {
                                // Handled via StateFlow
                            }
                        }
                    )
                }
                !uiState.isUnlocked -> {
                    // 2. LOCKED LOGIN FLOW
                    VaultLoginContent(
                        isLoading = uiState.isLoading,
                        onUnlock = { password -> viewModel.unlockVault(password) },
                        onForgotPassword = { showForgotRecoveryDialog = true }
                    )
                }
                else -> {
                    // 3. UNLOCKED VAULT DOCUMENT STORAGE
                    VaultUnlockedContent(
                        uiState = uiState,
                        onSelectCategory = { cat -> viewModel.selectCategory(cat) },
                        onImportClick = {
                            importFileLauncher.launch(
                                arrayOf(
                                    "application/pdf",
                                    "application/msword",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                    "application/vnd.ms-excel",
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                    "application/vnd.ms-powerpoint",
                                    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                                    "text/plain",
                                    "image/*"
                                )
                            )
                        },
                        onOpenDocument = { doc ->
                            viewModel.decryptAndOpenDocument(doc) { decryptedFile ->
                                onOpenDecryptedDocument(decryptedFile, doc.originalFileName)
                            }
                        },
                        onRename = { doc -> documentToRename = doc },
                        onChangeFolder = { doc -> documentToChangeFolder = doc },
                        onExport = { doc ->
                            documentToExport = doc
                            exportFileLauncher.launch(doc.originalFileName)
                        },
                        onDelete = { doc -> documentToDelete = doc },
                        onShowInfo = { doc -> documentToShowInfo = doc }
                    )
                }
            }

            // Loading overlay
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ColorPdfRed)
                }
            }
        }
    }

    // =========================================================================
    // FORGOT PASSWORD RECOVERY DIALOG
    // =========================================================================
    if (showForgotRecoveryDialog && uiState.config != null) {
        VaultRecoveryDialog(
            config = uiState.config!!,
            onDismiss = { showForgotRecoveryDialog = false },
            onVerifyAnswers = { a1, a2, a3, onVerified ->
                viewModel.verifySecurityAnswersForRecovery(a1, a2, a3) {
                    onVerified()
                }
            },
            onCompleteReset = { newPwd, confirmPwd ->
                viewModel.completePasswordReset(newPwd, confirmPwd) {
                    showForgotRecoveryDialog = false
                }
            }
        )
    }

    // =========================================================================
    // RENAME DOCUMENT DIALOG
    // =========================================================================
    documentToRename?.let { doc ->
        var newName by remember { mutableStateOf(doc.originalFileName) }
        AlertDialog(
            onDismissRequest = { documentToRename = null },
            title = { Text("Rename Secure Document", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Document Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ColorPdfRed,
                            focusedLabelColor = ColorPdfRed
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            viewModel.renameDocument(doc.id, newName)
                            documentToRename = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { documentToRename = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // =========================================================================
    // CHANGE FOLDER DIALOG
    // =========================================================================
    documentToChangeFolder?.let { doc ->
        var selectedFolder by remember { mutableStateOf(doc.category) }
        var customFolder by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { documentToChangeFolder = null },
            title = { Text("Move to Folder", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Select a folder category:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    listOf("Documents", "PDFs", "Spreadsheets", "Images", "Finance", "Personal", "Other").forEach { folder ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedFolder = folder }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.RadioButton(
                                selected = selectedFolder == folder,
                                onClick = { selectedFolder = folder },
                                colors = androidx.compose.material3.RadioButtonDefaults.colors(selectedColor = ColorPdfRed)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(folder, fontSize = 15.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateCategory(doc.id, selectedFolder)
                        documentToChangeFolder = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
                ) {
                    Text("Move")
                }
            },
            dismissButton = {
                TextButton(onClick = { documentToChangeFolder = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // =========================================================================
    // DELETE DOCUMENT CONFIRMATION DIALOG
    // =========================================================================
    documentToDelete?.let { doc ->
        AlertDialog(
            onDismissRequest = { documentToDelete = null },
            icon = { Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete Encrypted File?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to delete '${doc.originalFileName}' from Safe Area? " +
                    "The encrypted file will be permanently wiped from on-device storage. The original file outside Safe Area remains unchanged."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteDocument(doc)
                        documentToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { documentToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // =========================================================================
    // SECURITY INFO DIALOG
    // =========================================================================
    documentToShowInfo?.let { doc ->
        AlertDialog(
            onDismissRequest = { documentToShowInfo = null },
            icon = { Icon(Icons.Filled.Security, contentDescription = null, tint = ColorPdfRed) },
            title = { Text("Vault Security Information", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SecurityInfoRow(label = "File Name", value = doc.originalFileName)
                    SecurityInfoRow(label = "Encrypted Size", value = doc.formattedFileSize)
                    SecurityInfoRow(label = "Encryption Cipher", value = "AES-256-GCM (Authenticated)")
                    SecurityInfoRow(label = "Key Derivation", value = "PBKDF2-HMAC-SHA256 (100k rounds)")
                    SecurityInfoRow(label = "Storage Location", value = "Private App Sandbox (/secure_vault)")
                    SecurityInfoRow(label = "Category", value = doc.category)
                }
            },
            confirmButton = {
                Button(
                    onClick = { documentToShowInfo = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

// =============================================================================
// 1. SETUP VIEW COMPONENT
// =============================================================================
@Composable
fun VaultSetupContent(
    isLoading: Boolean,
    onCompleteSetup: (String, String, String, String, String, String, String, String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var q1 by remember { mutableStateOf(PRESET_SECURITY_QUESTIONS[0]) }
    var a1 by remember { mutableStateOf("") }
    var q2 by remember { mutableStateOf(PRESET_SECURITY_QUESTIONS[1]) }
    var a2 by remember { mutableStateOf("") }
    var q3 by remember { mutableStateOf(PRESET_SECURITY_QUESTIONS[2]) }
    var a3 by remember { mutableStateOf("") }

    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Safe Area Header Icon
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(ColorPdfRed.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = "Safe Area",
                tint = ColorPdfRed,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Set Up Safe Area",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Create a master password and security questions to protect your sensitive documents with AES-256-GCM encryption.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Card 1: Master Password
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Key, contentDescription = null, tint = ColorPdfRed, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("1. Create Master Password", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        validationError = null
                    },
                    label = { Text("Password (min 4 characters)") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle Visibility"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_setup_password_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ColorPdfRed,
                        focusedLabelColor = ColorPdfRed
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        validationError = null
                    },
                    label = { Text("Confirm Password") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_setup_confirm_password_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ColorPdfRed,
                        focusedLabelColor = ColorPdfRed
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 2: Security Recovery Questions
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.QuestionAnswer, contentDescription = null, tint = ColorPdfRed, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("2. Recovery Security Questions", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Used for zero-knowledge password recovery if you forget your password. Answers are cryptographically salted and hashed.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Question 1
                SecurityQuestionField(
                    selectedQuestion = q1,
                    onQuestionChange = { q1 = it },
                    answer = a1,
                    onAnswerChange = { a1 = it; validationError = null },
                    questionNumber = 1
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Question 2
                SecurityQuestionField(
                    selectedQuestion = q2,
                    onQuestionChange = { q2 = it },
                    answer = a2,
                    onAnswerChange = { a2 = it; validationError = null },
                    questionNumber = 2
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Question 3
                SecurityQuestionField(
                    selectedQuestion = q3,
                    onQuestionChange = { q3 = it },
                    answer = a3,
                    onAnswerChange = { a3 = it; validationError = null },
                    questionNumber = 3
                )
            }
        }

        if (validationError != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(10.dp)
            ) {
                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.width(8.dp))
                Text(validationError!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Complete Setup Button
        Button(
            onClick = {
                when {
                    password.length < 4 -> validationError = "Password must be at least 4 characters long."
                    password != confirmPassword -> validationError = "Password confirmation does not match."
                    a1.isBlank() || a2.isBlank() || a3.isBlank() -> validationError = "Please answer all three security questions."
                    else -> {
                        validationError = null
                        onCompleteSetup(password, confirmPassword, q1, a1, q2, a2, q3, a3)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("vault_complete_setup_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed),
            enabled = !isLoading
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Complete Safe Area Setup", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// =============================================================================
// 2. LOCKED LOGIN VIEW COMPONENT
// =============================================================================
@Composable
fun VaultLoginContent(
    isLoading: Boolean,
    onUnlock: (String) -> Unit,
    onForgotPassword: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Vault Shield Icon
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(ColorPdfRed.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Safe Area Locked",
                tint = ColorPdfRed,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Safe Area Locked",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Enter your master password to unlock and decrypt your documents.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Master Password") },
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onUnlock(password) }),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Toggle Visibility"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vault_login_password_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ColorPdfRed,
                focusedLabelColor = ColorPdfRed
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = { onUnlock(password) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("vault_unlock_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed),
            enabled = !isLoading && password.isNotBlank()
        ) {
            Icon(Icons.Filled.LockOpen, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Unlock Safe Area", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = onForgotPassword,
            modifier = Modifier.testTag("vault_forgot_password_button")
        ) {
            Text(
                text = "Forgot Password?",
                color = ColorPdfRed,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

// =============================================================================
// 3. UNLOCKED VAULT CONTENT
// =============================================================================
@Composable
fun VaultUnlockedContent(
    uiState: VaultUiState,
    onSelectCategory: (String) -> Unit,
    onImportClick: () -> Unit,
    onOpenDocument: (VaultDocument) -> Unit,
    onRename: (VaultDocument) -> Unit,
    onChangeFolder: (VaultDocument) -> Unit,
    onExport: (VaultDocument) -> Unit,
    onDelete: (VaultDocument) -> Unit,
    onShowInfo: (VaultDocument) -> Unit
) {
    val totalSize = remember(uiState.documents) {
        val bytes = uiState.documents.sumOf { it.fileSizeBytes }
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        when {
            mb >= 1.0 -> String.format(java.util.Locale.US, "%.1f MB", mb)
            kb >= 1.0 -> String.format(java.util.Locale.US, "%.1f KB", kb)
            else -> "$bytes B"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("vault_unlocked_screen")
    ) {
        // Vault Statistics & Info Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = ColorPdfRed)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🔒 Secure Vault (AES-256-GCM)",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${uiState.documents.size} documents • $totalSize encrypted",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = onImportClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = ColorPdfRed
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("vault_import_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Import", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // Folder & Category Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(VAULT_CATEGORIES) { category ->
                val isSelected = uiState.selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCategory(category) },
                    label = { Text(category, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ColorPdfRed,
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        // Vault Documents List
        if (uiState.documents.isEmpty()) {
            // Empty State
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "No Secure Documents",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Import sensitive PDFs, Word, Excel, Images, or Text files to encrypt and store them safely.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onImportClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import Document Now", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.documents, key = { it.id }) { doc ->
                    VaultDocumentCard(
                        document = doc,
                        onClick = { onOpenDocument(doc) },
                        onRename = { onRename(doc) },
                        onChangeCategory = { onChangeFolder(doc) },
                        onExport = { onExport(doc) },
                        onDelete = { onDelete(doc) },
                        onShowInfo = { onShowInfo(doc) }
                    )
                }
            }
        }
    }
}

// =============================================================================
// 4. RECOVERY DIALOG
// =============================================================================
@Composable
fun VaultRecoveryDialog(
    config: com.example.data.model.VaultConfig,
    onDismiss: () -> Unit,
    onVerifyAnswers: (String, String, String, () -> Unit) -> Unit,
    onCompleteReset: (String, String) -> Unit
) {
    var step by remember { mutableStateOf(1) } // 1: Questions, 2: New Password
    var a1 by remember { mutableStateOf("") }
    var a2 by remember { mutableStateOf("") }
    var a3 by remember { mutableStateOf("") }

    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var showNewPassword by remember { mutableStateOf(false) }

    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Security, contentDescription = null, tint = ColorPdfRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (step == 1) "Verify Recovery Questions" else "Create New Password", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (step == 1) {
                    Text(
                        text = "Answer your configured security questions to recover access to your encrypted vault.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(config.securityQuestion1, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = a1,
                        onValueChange = { a1 = it; errorMsg = null },
                        placeholder = { Text("Your answer") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(config.securityQuestion2, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = a2,
                        onValueChange = { a2 = it; errorMsg = null },
                        placeholder = { Text("Your answer") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(config.securityQuestion3, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = a3,
                        onValueChange = { a3 = it; errorMsg = null },
                        placeholder = { Text("Your answer") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "Zero-knowledge verification succeeded! Set a new password to re-wrap your vault. None of your files will be lost.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it; errorMsg = null },
                        label = { Text("New Password (min 4 chars)") },
                        singleLine = true,
                        visualTransformation = if (showNewPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showNewPassword = !showNewPassword }) {
                                Icon(if (showNewPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = confirmNewPassword,
                        onValueChange = { confirmNewPassword = it; errorMsg = null },
                        label = { Text("Confirm New Password") },
                        singleLine = true,
                        visualTransformation = if (showNewPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (step == 1) {
                        if (a1.isBlank() || a2.isBlank() || a3.isBlank()) {
                            errorMsg = "Please answer all three questions."
                        } else {
                            onVerifyAnswers(a1, a2, a3) {
                                step = 2
                            }
                        }
                    } else {
                        if (newPassword.length < 4) {
                            errorMsg = "Password must be at least 4 characters."
                        } else if (newPassword != confirmNewPassword) {
                            errorMsg = "Passwords do not match."
                        } else {
                            onCompleteReset(newPassword, confirmNewPassword)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
            ) {
                Text(if (step == 1) "Verify" else "Reset & Unlock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// =============================================================================
// HELPER COMPONENTS
// =============================================================================
@Composable
fun SecurityQuestionField(
    selectedQuestion: String,
    onQuestionChange: (String) -> Unit,
    answer: String,
    onAnswerChange: (String) -> Unit,
    questionNumber: Int
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Question $questionNumber", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(4.dp))

        Box {
            OutlinedTextField(
                value = selectedQuestion,
                onValueChange = onQuestionChange,
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Question")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorPdfRed,
                    focusedLabelColor = ColorPdfRed
                )
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                PRESET_SECURITY_QUESTIONS.forEach { q ->
                    DropdownMenuItem(
                        text = { Text(q, fontSize = 13.sp) },
                        onClick = {
                            onQuestionChange(q)
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = answer,
            onValueChange = onAnswerChange,
            placeholder = { Text("Your answer (case-insensitive)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vault_setup_answer_${questionNumber}"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ColorPdfRed,
                focusedLabelColor = ColorPdfRed
            )
        )
    }
}

@Composable
fun SecurityInfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ColorPdfRed)
        Text(text = value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
        HorizontalDivider(modifier = Modifier.padding(top = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }
}
