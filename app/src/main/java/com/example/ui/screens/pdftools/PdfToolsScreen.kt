package com.example.ui.screens.pdftools

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CallMerge
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.LowPriority
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Reorder
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.db.DocuProDatabase
import com.example.data.engine.OrganizedPageItem
import com.example.data.engine.PdfDocumentEngine
import com.example.data.model.DocumentFileType
import com.example.data.model.DocumentItem
import com.example.data.repository.DocumentRepository
import com.example.ui.theme.ColorPdfRed
import com.example.ui.theme.PrimaryBlue600
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ToolWorkflowStep {
    INITIAL_UPLOAD,
    PREVIEW_CONFIGURE,
    PROCESSING,
    SUCCESS
}

data class MergePdfItem(
    val uri: Uri,
    val fileName: String,
    val pageCount: Int,
    val thumbnail: Bitmap? = null
)

data class SplitPageThumbnail(
    val pageIndex: Int, // 0-based
    val thumbnail: Bitmap? = null,
    val isSelected: Boolean = true
)

data class OrganizePageCard(
    val originalPageIndex: Int, // 0-based
    val thumbnail: Bitmap? = null,
    val rotationDegrees: Int = 0,
    val isDeleted: Boolean = false
)

enum class SplitMode {
    EXTRACT_SELECTED,
    SPLIT_INDIVIDUAL_ZIP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfToolsScreen(
    initialToolIndex: Int = 0,
    onBack: () -> Unit,
    onOpenDocument: (DocumentItem) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pdfEngine = remember { PdfDocumentEngine() }
    val db = remember { DocuProDatabase.getDatabase(context) }
    val repository = remember {
        DocumentRepository(context, db.documentDao(), db.annotationDao(), db.scanDao())
    }

    var selectedToolTab by remember { mutableIntStateOf(initialToolIndex.coerceIn(0, 3)) }

    // Dialog state
    var showUnsavedDialog by remember { mutableStateOf(false) }
    var generalErrorMessage by remember { mutableStateOf<String?>(null) }
    var zoomPreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var zoomPreviewTitle by remember { mutableStateOf<String>("") }

    // ========================================================
    // TOOL 1: MERGE PDF STATE
    // ========================================================
    var mergeStep by remember { mutableStateOf(ToolWorkflowStep.INITIAL_UPLOAD) }
    val mergePdfsList = remember { mutableStateListOf<MergePdfItem>() }
    var mergeProgressCurrent by remember { mutableStateOf(0) }
    var mergeProgressTotal by remember { mutableStateOf(0) }
    var mergeProgressMessage by remember { mutableStateOf("") }
    var mergeGeneratedFile by remember { mutableStateOf<File?>(null) }
    var mergeGeneratedDocItem by remember { mutableStateOf<DocumentItem?>(null) }
    var mergeIsDownloaded by remember { mutableStateOf(false) }

    // ========================================================
    // TOOL 2: SPLIT PDF STATE
    // ========================================================
    var splitStep by remember { mutableStateOf(ToolWorkflowStep.INITIAL_UPLOAD) }
    var splitSourceUri by remember { mutableStateOf<Uri?>(null) }
    var splitSourceFileName by remember { mutableStateOf("") }
    var splitTotalPages by remember { mutableIntStateOf(0) }
    val splitThumbnails = remember { mutableStateListOf<SplitPageThumbnail>() }
    var splitMode by remember { mutableStateOf(SplitMode.EXTRACT_SELECTED) }
    var splitProgressCurrent by remember { mutableStateOf(0) }
    var splitProgressTotal by remember { mutableStateOf(0) }
    var splitProgressMessage by remember { mutableStateOf("") }
    var splitGeneratedFile by remember { mutableStateOf<File?>(null) }
    var splitGeneratedDocItem by remember { mutableStateOf<DocumentItem?>(null) }
    var splitIsZipResult by remember { mutableStateOf(false) }
    var splitIsDownloaded by remember { mutableStateOf(false) }

    // ========================================================
    // TOOL 3: ORGANIZE PDF STATE
    // ========================================================
    var organizeStep by remember { mutableStateOf(ToolWorkflowStep.INITIAL_UPLOAD) }
    var organizeSourceUri by remember { mutableStateOf<Uri?>(null) }
    var organizeSourceFileName by remember { mutableStateOf("") }
    val organizePagesList = remember { mutableStateListOf<OrganizePageCard>() }
    var organizeProgressCurrent by remember { mutableStateOf(0) }
    var organizeProgressTotal by remember { mutableStateOf(0) }
    var organizeProgressMessage by remember { mutableStateOf("") }
    var organizeGeneratedFile by remember { mutableStateOf<File?>(null) }
    var organizeGeneratedDocItem by remember { mutableStateOf<DocumentItem?>(null) }
    var organizeIsDownloaded by remember { mutableStateOf(false) }

    // Check if user has active unsaved work in current tab
    val hasUnsavedWork = remember(selectedToolTab, mergeStep, splitStep, organizeStep, mergePdfsList.size) {
        when (selectedToolTab) {
            0 -> mergePdfsList.isNotEmpty() && mergeStep != ToolWorkflowStep.SUCCESS
            1 -> splitSourceUri != null && splitStep != ToolWorkflowStep.SUCCESS
            2 -> organizeSourceUri != null && organizeStep != ToolWorkflowStep.SUCCESS
            else -> false
        }
    }

    BackHandler(enabled = hasUnsavedWork) {
        showUnsavedDialog = true
    }

    // Launchers
    val mergeAddLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                uris.forEach { uri ->
                    val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "Document_${mergePdfsList.size + 1}.pdf"
                    val pageCount = pdfEngine.getPdfPageCount(context, uri)
                    val thumb = pdfEngine.renderPageBitmap(context, uri, 0, targetWidth = 280)
                    mergePdfsList.add(MergePdfItem(uri, fileName, pageCount, thumb))
                }
                if (mergePdfsList.isNotEmpty() && mergeStep == ToolWorkflowStep.INITIAL_UPLOAD) {
                    mergeStep = ToolWorkflowStep.PREVIEW_CONFIGURE
                }
            }
        }
    }

    val splitPdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            splitSourceUri = uri
            splitSourceFileName = uri.lastPathSegment?.substringAfterLast('/') ?: "Document.pdf"
            splitStep = ToolWorkflowStep.PREVIEW_CONFIGURE
            scope.launch {
                splitThumbnails.clear()
                val pageCount = pdfEngine.getPdfPageCount(context, uri)
                splitTotalPages = pageCount
                for (i in 0 until pageCount) {
                    val thumb = pdfEngine.renderPageBitmap(context, uri, i, targetWidth = 280)
                    splitThumbnails.add(SplitPageThumbnail(pageIndex = i, thumbnail = thumb, isSelected = true))
                }
            }
        }
    }

    val organizePdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            organizeSourceUri = uri
            organizeSourceFileName = uri.lastPathSegment?.substringAfterLast('/') ?: "Document.pdf"
            organizeStep = ToolWorkflowStep.PREVIEW_CONFIGURE
            scope.launch {
                organizePagesList.clear()
                val pageCount = pdfEngine.getPdfPageCount(context, uri)
                for (i in 0 until pageCount) {
                    val thumb = pdfEngine.renderPageBitmap(context, uri, i, targetWidth = 320)
                    organizePagesList.add(OrganizePageCard(originalPageIndex = i, thumbnail = thumb))
                }
            }
        }
    }

    // ==========================================
    // ACTION FUNCTIONS
    // ==========================================
    fun executeMergePdf() {
        if (mergePdfsList.size < 2) {
            generalErrorMessage = "Please select at least 2 PDF files to merge."
            return
        }
        mergeStep = ToolWorkflowStep.PROCESSING
        mergeProgressCurrent = 0
        mergeProgressTotal = mergePdfsList.size
        mergeProgressMessage = "Preparing to combine documents..."

        scope.launch {
            val dateSlug = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val timeStamp = System.currentTimeMillis()
            val outputFile = File(context.filesDir, "MERGED_$timeStamp.pdf")

            val success = pdfEngine.mergePdfs(
                context = context,
                pdfUris = mergePdfsList.map { it.uri },
                outputFile = outputFile,
                onProgress = { currentDoc, totalDocs, docName ->
                    mergeProgressCurrent = currentDoc
                    mergeProgressTotal = totalDocs
                    mergeProgressMessage = "Processing document $currentDoc of $totalDocs: $docName"
                }
            )

            if (success && outputFile.exists()) {
                val totalPages = mergePdfsList.sumOf { it.pageCount }
                val doc = DocumentItem(
                    uriString = Uri.fromFile(outputFile).toString(),
                    displayName = "merged-$dateSlug.pdf",
                    extension = "pdf",
                    fileType = DocumentFileType.PDF,
                    sizeBytes = outputFile.length().coerceAtLeast(1024L),
                    dateModified = System.currentTimeMillis(),
                    pageCount = totalPages,
                    filePath = outputFile.absolutePath
                )
                repository.insertDocument(doc)
                mergeGeneratedFile = outputFile
                mergeGeneratedDocItem = doc
                mergeIsDownloaded = false
                mergeStep = ToolWorkflowStep.SUCCESS
            } else {
                mergeStep = ToolWorkflowStep.PREVIEW_CONFIGURE
                generalErrorMessage = "Unable to merge selected PDF documents. One or more files may be corrupted."
            }
        }
    }

    fun executeSplitPdf() {
        val uri = splitSourceUri ?: return
        val selected = splitThumbnails.filter { it.isSelected }
        if (selected.isEmpty()) {
            generalErrorMessage = "Please select at least one page to split."
            return
        }

        splitStep = ToolWorkflowStep.PROCESSING
        splitProgressCurrent = 0
        splitProgressTotal = selected.size
        splitProgressMessage = "Processing pages..."

        scope.launch {
            val dateSlug = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val timeStamp = System.currentTimeMillis()

            if (splitMode == SplitMode.EXTRACT_SELECTED) {
                // Extract into a single PDF
                val outputFile = File(context.filesDir, "SPLIT_$timeStamp.pdf")
                val success = pdfEngine.splitPdf(
                    context = context,
                    pdfUri = uri,
                    splitPages = selected.map { it.pageIndex },
                    outputFile = outputFile,
                    onProgress = { cur, tot ->
                        splitProgressCurrent = cur
                        splitProgressTotal = tot
                        splitProgressMessage = "Processing page $cur of $tot"
                    }
                )

                if (success && outputFile.exists()) {
                    val doc = DocumentItem(
                        uriString = Uri.fromFile(outputFile).toString(),
                        displayName = "split-pages-$dateSlug.pdf",
                        extension = "pdf",
                        fileType = DocumentFileType.PDF,
                        sizeBytes = outputFile.length().coerceAtLeast(1024L),
                        dateModified = System.currentTimeMillis(),
                        pageCount = selected.size,
                        filePath = outputFile.absolutePath
                    )
                    repository.insertDocument(doc)
                    splitGeneratedFile = outputFile
                    splitGeneratedDocItem = doc
                    splitIsZipResult = false
                    splitIsDownloaded = false
                    splitStep = ToolWorkflowStep.SUCCESS
                } else {
                    splitStep = ToolWorkflowStep.PREVIEW_CONFIGURE
                    generalErrorMessage = "Unable to split document. Please check the PDF."
                }
            } else {
                // Split into separate individual PDFs inside ZIP
                val outputZip = File(context.filesDir, "SPLIT_PAGES_$timeStamp.zip")
                val baseName = splitSourceFileName.removeSuffix(".pdf").take(15)
                val success = pdfEngine.splitPdfToIndividualZip(
                    context = context,
                    pdfUri = uri,
                    splitPages = selected.map { it.pageIndex },
                    outputZipFile = outputZip,
                    baseName = baseName,
                    onProgress = { cur, tot ->
                        splitProgressCurrent = cur
                        splitProgressTotal = tot
                        splitProgressMessage = "Packaging page $cur of $tot into ZIP"
                    }
                )

                if (success && outputZip.exists()) {
                    splitGeneratedFile = outputZip
                    splitGeneratedDocItem = null
                    splitIsZipResult = true
                    splitIsDownloaded = false
                    splitStep = ToolWorkflowStep.SUCCESS
                } else {
                    splitStep = ToolWorkflowStep.PREVIEW_CONFIGURE
                    generalErrorMessage = "Unable to package individual pages into ZIP."
                }
            }
        }
    }

    fun executeOrganizePdf() {
        val uri = organizeSourceUri ?: return
        val activePages = organizePagesList.filterNot { it.isDeleted }
        if (activePages.isEmpty()) {
            generalErrorMessage = "Document cannot be empty. Please keep at least one page."
            return
        }

        organizeStep = ToolWorkflowStep.PROCESSING
        organizeProgressCurrent = 0
        organizeProgressTotal = activePages.size
        organizeProgressMessage = "Rebuilding document..."

        scope.launch {
            val dateSlug = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val timeStamp = System.currentTimeMillis()
            val outputFile = File(context.filesDir, "ORGANIZED_$timeStamp.pdf")

            val organizedItems = activePages.map {
                OrganizedPageItem(
                    originalIndex = it.originalPageIndex,
                    rotationDegrees = it.rotationDegrees,
                    isDeleted = false
                )
            }

            val success = pdfEngine.organizePdfPages(
                context = context,
                pdfUri = uri,
                organizedPages = organizedItems,
                outputFile = outputFile,
                onProgress = { cur, tot ->
                    organizeProgressCurrent = cur
                    organizeProgressTotal = tot
                    organizeProgressMessage = "Rendering page $cur of $tot"
                }
            )

            if (success && outputFile.exists()) {
                val doc = DocumentItem(
                    uriString = Uri.fromFile(outputFile).toString(),
                    displayName = "organized-$dateSlug.pdf",
                    extension = "pdf",
                    fileType = DocumentFileType.PDF,
                    sizeBytes = outputFile.length().coerceAtLeast(1024L),
                    dateModified = System.currentTimeMillis(),
                    pageCount = activePages.size,
                    filePath = outputFile.absolutePath
                )
                repository.insertDocument(doc)
                organizeGeneratedFile = outputFile
                organizeGeneratedDocItem = doc
                organizeIsDownloaded = false
                organizeStep = ToolWorkflowStep.SUCCESS
            } else {
                organizeStep = ToolWorkflowStep.PREVIEW_CONFIGURE
                generalErrorMessage = "Unable to organize PDF pages. Please verify the document."
            }
        }
    }

    // ==========================================
    // DIALOGS
    // ==========================================
    if (showUnsavedDialog) {
        AlertDialog(
            onDismissRequest = { showUnsavedDialog = false },
            title = { Text("Unsaved Work", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to leave? You will lose your current PDF operation.") },
            confirmButton = {
                Button(
                    onClick = {
                        showUnsavedDialog = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
                ) {
                    Text("Leave")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnsavedDialog = false }) {
                    Text("Stay")
                }
            }
        )
    }

    generalErrorMessage?.let { err ->
        AlertDialog(
            onDismissRequest = { generalErrorMessage = null },
            title = { Text("Notice", fontWeight = FontWeight.Bold, color = ColorPdfRed) },
            text = { Text(err) },
            confirmButton = {
                Button(
                    onClick = { generalErrorMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue600)
                ) {
                    Text("OK")
                }
            }
        )
    }

    zoomPreviewBitmap?.let { bmp ->
        Dialog(
            onDismissRequest = { zoomPreviewBitmap = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (zoomPreviewTitle.isNotBlank()) {
                        Text(
                            text = zoomPreviewTitle,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Page Preview",
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Fit
                    )
                }

                IconButton(
                    onClick = { zoomPreviewBitmap = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    Text(
                        text = "PDF Professional Tools",
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (hasUnsavedWork) {
                            showUnsavedDialog = true
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("pdf_tools_screen")
        ) {
            // ==========================================
            // TABS: MERGE, SPLIT, ORGANIZE, IMAGE TO PDF
            // ==========================================
            TabRow(
                selectedTabIndex = selectedToolTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = ColorPdfRed,
                indicator = { tabPositions ->
                    if (selectedToolTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedToolTab]),
                            color = ColorPdfRed
                        )
                    }
                }
            ) {
                Tab(
                    selected = selectedToolTab == 0,
                    onClick = { selectedToolTab = 0 },
                    text = { Text("Merge PDF", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                    icon = { Icon(imageVector = Icons.Filled.CallMerge, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedToolTab == 1,
                    onClick = { selectedToolTab = 1 },
                    text = { Text("Split PDF", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                    icon = { Icon(imageVector = Icons.Filled.CallSplit, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedToolTab == 2,
                    onClick = { selectedToolTab = 2 },
                    text = { Text("Organize PDF", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                    icon = { Icon(imageVector = Icons.Filled.Reorder, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (selectedToolTab) {
                    // ========================================================
                    // TAB 0: MERGE PDF
                    // ========================================================
                    0 -> {
                        when (mergeStep) {
                            ToolWorkflowStep.INITIAL_UPLOAD -> {
                                InitialUploadView(
                                    icon = Icons.Filled.CallMerge,
                                    title = "Merge PDF",
                                    subtitle = "Combine multiple PDF documents into one file.",
                                    buttonLabel = "Select PDF Files",
                                    hint = "Upload 2 or more PDF documents to merge",
                                    onSelect = { mergeAddLauncher.launch(arrayOf("application/pdf")) }
                                )
                            }
                            ToolWorkflowStep.PREVIEW_CONFIGURE -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "PDFs to Combine",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${mergePdfsList.size} file(s) selected • Drag or use arrows to reorder",
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = { mergeAddLauncher.launch(arrayOf("application/pdf")) },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Add More", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    LazyColumn(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        contentPadding = PaddingValues(bottom = 16.dp)
                                    ) {
                                        itemsIndexed(mergePdfsList) { index, item ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    // Position Badge
                                                    Box(
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(CircleShape)
                                                            .background(ColorPdfRed),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "${index + 1}",
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp
                                                        )
                                                    }

                                                    Spacer(modifier = Modifier.width(10.dp))

                                                    // Thumbnail preview
                                                    Box(
                                                        modifier = Modifier
                                                            .size(width = 54.dp, height = 72.dp)
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(Color(0xFFE2E8F0))
                                                            .clickable {
                                                                if (item.thumbnail != null) {
                                                                    zoomPreviewBitmap = item.thumbnail
                                                                    zoomPreviewTitle = item.fileName
                                                                }
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (item.thumbnail != null) {
                                                            Image(
                                                                bitmap = item.thumbnail.asImageBitmap(),
                                                                contentDescription = "Thumb",
                                                                modifier = Modifier.fillMaxSize(),
                                                                contentScale = ContentScale.Crop
                                                            )
                                                        } else {
                                                            Icon(
                                                                imageVector = Icons.Filled.PictureAsPdf,
                                                                contentDescription = null,
                                                                tint = ColorPdfRed,
                                                                modifier = Modifier.size(28.dp)
                                                            )
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.width(12.dp))

                                                    // Info
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = item.fileName,
                                                            fontSize = 15.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = "📄 ${item.pageCount} page(s)",
                                                            fontSize = 13.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }

                                                    // Move up/down
                                                    Column {
                                                        IconButton(
                                                            onClick = {
                                                                if (index > 0) {
                                                                    val tmp = mergePdfsList[index]
                                                                    mergePdfsList[index] = mergePdfsList[index - 1]
                                                                    mergePdfsList[index - 1] = tmp
                                                                }
                                                            },
                                                            enabled = index > 0,
                                                            modifier = Modifier.size(28.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.ArrowUpward,
                                                                contentDescription = "Up",
                                                                tint = if (index > 0) MaterialTheme.colorScheme.primary else Color.LightGray,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                if (index < mergePdfsList.size - 1) {
                                                                    val tmp = mergePdfsList[index]
                                                                    mergePdfsList[index] = mergePdfsList[index + 1]
                                                                    mergePdfsList[index + 1] = tmp
                                                                }
                                                            },
                                                            enabled = index < mergePdfsList.size - 1,
                                                            modifier = Modifier.size(28.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.ArrowDownward,
                                                                contentDescription = "Down",
                                                                tint = if (index < mergePdfsList.size - 1) MaterialTheme.colorScheme.primary else Color.LightGray,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.width(4.dp))

                                                    // Remove
                                                    IconButton(
                                                        onClick = {
                                                            mergePdfsList.removeAt(index)
                                                            if (mergePdfsList.isEmpty()) {
                                                                mergeStep = ToolWorkflowStep.INITIAL_UPLOAD
                                                            }
                                                        },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Delete,
                                                            contentDescription = "Remove",
                                                            tint = ColorPdfRed,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Button(
                                        onClick = { executeMergePdf() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed),
                                        enabled = mergePdfsList.size >= 2
                                    ) {
                                        Icon(imageVector = Icons.Filled.CallMerge, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (mergePdfsList.size < 2) "Select at least 2 PDFs" else "Merge PDFs (${mergePdfsList.size} files)",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            ToolWorkflowStep.PROCESSING -> {
                                ProcessingView(
                                    title = "Merging PDF files...",
                                    message = mergeProgressMessage,
                                    current = mergeProgressCurrent,
                                    total = mergeProgressTotal
                                )
                            }
                            ToolWorkflowStep.SUCCESS -> {
                                SuccessView(
                                    title = "PDFs Merged Successfully",
                                    subtitle = "${mergePdfsList.size} PDF files have been combined into one document.",
                                    downloadButtonLabel = if (mergeIsDownloaded) "Download Again" else "Download Merged PDF",
                                    onDownload = {
                                        val file = mergeGeneratedFile ?: return@SuccessView
                                        val docItem = mergeGeneratedDocItem
                                        scope.launch {
                                            val dateSlug = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                            pdfEngine.saveFileToPublicDownloads(context, file, "merged-$dateSlug.pdf", "application/pdf")
                                            mergeIsDownloaded = true
                                            Toast.makeText(context, "✓ Saved merged PDF to Downloads folder", Toast.LENGTH_LONG).show()
                                            if (docItem != null) {
                                                onOpenDocument(docItem)
                                            }
                                        }
                                    },
                                    onOpen = mergeGeneratedDocItem?.let { doc -> { onOpenDocument(doc) } },
                                    onStartAgain = {
                                        mergePdfsList.clear()
                                        mergeGeneratedFile = null
                                        mergeGeneratedDocItem = null
                                        mergeIsDownloaded = false
                                        mergeStep = ToolWorkflowStep.INITIAL_UPLOAD
                                    },
                                    startAgainLabel = "Merge More PDFs"
                                )
                            }
                        }
                    }

                    // ========================================================
                    // TAB 1: SPLIT PDF
                    // ========================================================
                    1 -> {
                        when (splitStep) {
                            ToolWorkflowStep.INITIAL_UPLOAD -> {
                                InitialUploadView(
                                    icon = Icons.Filled.CallSplit,
                                    title = "Split PDF",
                                    subtitle = "Upload a PDF and choose the pages you want to extract.",
                                    buttonLabel = "Select PDF",
                                    hint = "Supports all standard PDF documents",
                                    onSelect = { splitPdfPickerLauncher.launch(arrayOf("application/pdf")) }
                                )
                            }
                            ToolWorkflowStep.PREVIEW_CONFIGURE -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp)
                                ) {
                                    // Top summary bar
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = splitSourceFileName,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val selectedCount = splitThumbnails.count { it.isSelected }
                                            Text(
                                                text = "$selectedCount of ${splitThumbnails.size} pages selected",
                                                fontSize = 13.sp,
                                                color = if (selectedCount > 0) ColorPdfRed else MaterialTheme.colorScheme.error,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = { splitPdfPickerLauncher.launch(arrayOf("application/pdf")) },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Change PDF", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Quick Selection Chips
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilterChip(
                                            selected = splitThumbnails.all { it.isSelected },
                                            onClick = {
                                                for (i in splitThumbnails.indices) {
                                                    splitThumbnails[i] = splitThumbnails[i].copy(isSelected = true)
                                                }
                                            },
                                            label = { Text("Select All", fontSize = 12.sp) },
                                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ColorPdfRed.copy(alpha = 0.15f))
                                        )
                                        FilterChip(
                                            selected = splitThumbnails.none { it.isSelected },
                                            onClick = {
                                                for (i in splitThumbnails.indices) {
                                                    splitThumbnails[i] = splitThumbnails[i].copy(isSelected = false)
                                                }
                                            },
                                            label = { Text("Clear", fontSize = 12.sp) }
                                        )
                                        FilterChip(
                                            selected = false,
                                            onClick = {
                                                for (i in splitThumbnails.indices) {
                                                    splitThumbnails[i] = splitThumbnails[i].copy(isSelected = (i % 2 == 0))
                                                }
                                            },
                                            label = { Text("Odd Pages", fontSize = 12.sp) }
                                        )
                                        FilterChip(
                                            selected = false,
                                            onClick = {
                                                for (i in splitThumbnails.indices) {
                                                    splitThumbnails[i] = splitThumbnails[i].copy(isSelected = (i % 2 == 1))
                                                }
                                            },
                                            label = { Text("Even Pages", fontSize = 12.sp) }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Page Thumbnails Grid
                                    LazyVerticalGrid(
                                        columns = GridCells.Adaptive(minSize = 100.dp),
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(bottom = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        itemsIndexed(splitThumbnails) { index, page ->
                                            val isSel = page.isSelected
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .border(
                                                        width = if (isSel) 2.5.dp else 1.dp,
                                                        color = if (isSel) ColorPdfRed else Color.LightGray,
                                                        shape = RoundedCornerShape(10.dp)
                                                    )
                                                    .clickable {
                                                        splitThumbnails[index] = page.copy(isSelected = !isSel)
                                                    },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (isSel) ColorPdfRed.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surface
                                                )
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier.padding(6.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .aspectRatio(0.72f)
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(Color(0xFFF1F5F9)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (page.thumbnail != null) {
                                                            Image(
                                                                bitmap = page.thumbnail.asImageBitmap(),
                                                                contentDescription = "Page ${page.pageIndex + 1}",
                                                                modifier = Modifier.fillMaxSize(),
                                                                contentScale = ContentScale.Crop
                                                            )
                                                        } else {
                                                            CircularProgressIndicator(
                                                                modifier = Modifier.size(24.dp),
                                                                strokeWidth = 2.dp,
                                                                color = ColorPdfRed
                                                            )
                                                        }

                                                        // Selection Checkmark Badge
                                                        if (isSel) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.TopEnd)
                                                                    .padding(4.dp)
                                                                    .size(22.dp)
                                                                    .clip(CircleShape)
                                                                    .background(ColorPdfRed),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Filled.Check,
                                                                    contentDescription = "Selected",
                                                                    tint = Color.White,
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                            }
                                                        }

                                                        // Zoom button
                                                        IconButton(
                                                            onClick = {
                                                                if (page.thumbnail != null) {
                                                                    zoomPreviewBitmap = page.thumbnail
                                                                    zoomPreviewTitle = "Page ${page.pageIndex + 1}"
                                                                }
                                                            },
                                                            modifier = Modifier
                                                                .align(Alignment.BottomEnd)
                                                                .padding(2.dp)
                                                                .size(22.dp)
                                                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.ZoomIn,
                                                                contentDescription = "Zoom",
                                                                tint = Color.White,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.height(4.dp))

                                                    Text(
                                                        text = "Page ${page.pageIndex + 1}",
                                                        fontSize = 12.sp,
                                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isSel) ColorPdfRed else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Split Options Selection
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "SPLIT ACTION",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                letterSpacing = 1.sp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { splitMode = SplitMode.EXTRACT_SELECTED },
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = splitMode == SplitMode.EXTRACT_SELECTED,
                                                    onClick = { splitMode = SplitMode.EXTRACT_SELECTED },
                                                    colors = RadioButtonDefaults.colors(selectedColor = ColorPdfRed)
                                                )
                                                Column {
                                                    Text("Extract selected pages into 1 PDF", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                    Text("Combines selected pages into one new PDF", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { splitMode = SplitMode.SPLIT_INDIVIDUAL_ZIP },
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = splitMode == SplitMode.SPLIT_INDIVIDUAL_ZIP,
                                                    onClick = { splitMode = SplitMode.SPLIT_INDIVIDUAL_ZIP },
                                                    colors = RadioButtonDefaults.colors(selectedColor = ColorPdfRed)
                                                )
                                                Column {
                                                    Text("Split into individual PDFs (.ZIP)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                    Text("Generates single-page PDFs packaged into a ZIP archive", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    val hasSelection = splitThumbnails.any { it.isSelected }
                                    Button(
                                        onClick = { executeSplitPdf() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed),
                                        enabled = hasSelection
                                    ) {
                                        Icon(imageVector = Icons.Filled.CallSplit, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (!hasSelection) "Please select at least one page" else "Split PDF (${splitThumbnails.count { it.isSelected }} pages)",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            ToolWorkflowStep.PROCESSING -> {
                                ProcessingView(
                                    title = "Splitting PDF...",
                                    message = splitProgressMessage,
                                    current = splitProgressCurrent,
                                    total = splitProgressTotal
                                )
                            }
                            ToolWorkflowStep.SUCCESS -> {
                                SuccessView(
                                    title = "PDF Split Successfully",
                                    subtitle = if (splitIsZipResult) {
                                        "${splitThumbnails.count { it.isSelected }} individual PDF documents created in a ZIP archive."
                                    } else {
                                        "Selected pages have been extracted into a new PDF document."
                                    },
                                    downloadButtonLabel = if (splitIsZipResult) {
                                        if (splitIsDownloaded) "Download ZIP Again" else "Download ZIP"
                                    } else {
                                        if (splitIsDownloaded) "Download PDF Again" else "Download PDF"
                                    },
                                    onDownload = {
                                        val file = splitGeneratedFile ?: return@SuccessView
                                        val docItem = splitGeneratedDocItem
                                        scope.launch {
                                            val dateSlug = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                            if (splitIsZipResult) {
                                                pdfEngine.saveFileToPublicDownloads(context, file, "split-pages-$dateSlug.zip", "application/zip")
                                                Toast.makeText(context, "✓ Saved ZIP file to Downloads folder", Toast.LENGTH_LONG).show()
                                            } else {
                                                pdfEngine.saveFileToPublicDownloads(context, file, "split-pages-$dateSlug.pdf", "application/pdf")
                                                Toast.makeText(context, "✓ Saved PDF to Downloads folder", Toast.LENGTH_LONG).show()
                                                if (docItem != null) {
                                                    onOpenDocument(docItem)
                                                }
                                            }
                                            splitIsDownloaded = true
                                        }
                                    },
                                    onOpen = if (!splitIsZipResult) splitGeneratedDocItem?.let { doc -> { onOpenDocument(doc) } } else null,
                                    onStartAgain = {
                                        splitSourceUri = null
                                        splitThumbnails.clear()
                                        splitGeneratedFile = null
                                        splitGeneratedDocItem = null
                                        splitIsDownloaded = false
                                        splitStep = ToolWorkflowStep.INITIAL_UPLOAD
                                    },
                                    startAgainLabel = "Split Another PDF"
                                )
                            }
                        }
                    }

                    // ========================================================
                    // TAB 2: ORGANIZE PDF
                    // ========================================================
                    2 -> {
                        when (organizeStep) {
                            ToolWorkflowStep.INITIAL_UPLOAD -> {
                                InitialUploadView(
                                    icon = Icons.Filled.Reorder,
                                    title = "Organize PDF",
                                    subtitle = "Upload a PDF and rearrange its pages.",
                                    buttonLabel = "Select PDF",
                                    hint = "Drag and drop, rotate, or delete pages easily",
                                    onSelect = { organizePdfPickerLauncher.launch(arrayOf("application/pdf")) }
                                )
                            }
                            ToolWorkflowStep.PREVIEW_CONFIGURE -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp)
                                ) {
                                    // Top info bar
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = organizeSourceFileName,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val activeCount = organizePagesList.count { !it.isDeleted }
                                            Text(
                                                text = "$activeCount active page(s) • Use arrows to reorder or rotate",
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = { organizePdfPickerLauncher.launch(arrayOf("application/pdf")) },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Change PDF", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }

                                    // Restore Deleted Pages Notice (if any deleted)
                                    val deletedCount = organizePagesList.count { it.isDeleted }
                                    if (deletedCount > 0) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "⚠️ $deletedCount page(s) marked for deletion",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF92400E)
                                                )
                                                TextButton(
                                                    onClick = {
                                                        for (i in organizePagesList.indices) {
                                                            if (organizePagesList[i].isDeleted) {
                                                                organizePagesList[i] = organizePagesList[i].copy(isDeleted = false)
                                                            }
                                                        }
                                                    }
                                                ) {
                                                    Icon(imageVector = Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF92400E))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Restore All", fontSize = 12.sp, color = Color(0xFF92400E), fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Grid of Organize Cards
                                    LazyVerticalGrid(
                                        columns = GridCells.Adaptive(minSize = 145.dp),
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(bottom = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        itemsIndexed(organizePagesList) { index, item ->
                                            if (!item.isDeleted) {
                                                // Calculate current active position
                                                val currentPosition = organizePagesList.take(index + 1).count { !it.isDeleted }
                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(8.dp)) {
                                                        // Prominent Current Position vs Original Page
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .background(ColorPdfRed, RoundedCornerShape(6.dp))
                                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(
                                                                    text = "Pos #$currentPosition",
                                                                    color = Color.White,
                                                                    fontSize = 11.sp,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }

                                                            Text(
                                                                text = "Orig. #${item.originalPageIndex + 1}",
                                                                fontSize = 11.sp,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                fontWeight = FontWeight.Medium
                                                            )
                                                        }

                                                        Spacer(modifier = Modifier.height(6.dp))

                                                        // Thumbnail with Rotation Applied
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .aspectRatio(0.72f)
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(Color(0xFFF1F5F9))
                                                                .clickable {
                                                                    if (item.thumbnail != null) {
                                                                        zoomPreviewBitmap = item.thumbnail
                                                                        zoomPreviewTitle = "Position #$currentPosition (Original Page #${item.originalPageIndex + 1})"
                                                                    }
                                                                },
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            if (item.thumbnail != null) {
                                                                Image(
                                                                    bitmap = item.thumbnail.asImageBitmap(),
                                                                    contentDescription = "Page",
                                                                    modifier = Modifier.fillMaxSize(),
                                                                    contentScale = ContentScale.Crop
                                                                )
                                                            } else {
                                                                CircularProgressIndicator(
                                                                    modifier = Modifier.size(24.dp),
                                                                    strokeWidth = 2.dp,
                                                                    color = ColorPdfRed
                                                                )
                                                            }

                                                            // Rotation badge if rotated
                                                            if (item.rotationDegrees != 0) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .align(Alignment.BottomStart)
                                                                        .padding(4.dp)
                                                                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                                ) {
                                                                    Text(
                                                                        text = "${item.rotationDegrees}°",
                                                                        color = Color.White,
                                                                        fontSize = 10.sp,
                                                                        fontWeight = FontWeight.Bold
                                                                    )
                                                                }
                                                            }

                                                            // Zoom icon
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.BottomEnd)
                                                                    .padding(4.dp)
                                                                    .size(22.dp)
                                                                    .background(Color.Black.copy(alpha = 0.5f), CircleShape),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Icon(imageVector = Icons.Filled.ZoomIn, contentDescription = "Zoom", tint = Color.White, modifier = Modifier.size(14.dp))
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(8.dp))

                                                        // Organization Controls: Rotate Left, Rotate Right, Delete
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            IconButton(
                                                                onClick = {
                                                                    val newRot = (item.rotationDegrees - 90 + 360) % 360
                                                                    val rotatedThumb = rotateBitmap(item.thumbnail, -90)
                                                                    organizePagesList[index] = item.copy(rotationDegrees = newRot, thumbnail = rotatedThumb)
                                                                },
                                                                modifier = Modifier.size(30.dp)
                                                            ) {
                                                                Icon(imageVector = Icons.Filled.RotateLeft, contentDescription = "Rotate Left", tint = PrimaryBlue600, modifier = Modifier.size(18.dp))
                                                            }

                                                            IconButton(
                                                                onClick = {
                                                                    val newRot = (item.rotationDegrees + 90) % 360
                                                                    val rotatedThumb = rotateBitmap(item.thumbnail, 90)
                                                                    organizePagesList[index] = item.copy(rotationDegrees = newRot, thumbnail = rotatedThumb)
                                                                },
                                                                modifier = Modifier.size(30.dp)
                                                            ) {
                                                                Icon(imageVector = Icons.Filled.RotateRight, contentDescription = "Rotate Right", tint = PrimaryBlue600, modifier = Modifier.size(18.dp))
                                                            }

                                                            IconButton(
                                                                onClick = {
                                                                    organizePagesList[index] = item.copy(isDeleted = true)
                                                                },
                                                                modifier = Modifier.size(30.dp)
                                                            ) {
                                                                Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete Page", tint = ColorPdfRed, modifier = Modifier.size(18.dp))
                                                            }
                                                        }

                                                        // Move Earlier / Later Reorder Buttons
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            IconButton(
                                                                onClick = {
                                                                    if (index > 0) {
                                                                        val tmp = organizePagesList[index]
                                                                        organizePagesList[index] = organizePagesList[index - 1]
                                                                        organizePagesList[index - 1] = tmp
                                                                    }
                                                                },
                                                                enabled = index > 0,
                                                                modifier = Modifier.size(28.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Filled.ArrowBack,
                                                                    contentDescription = "Move Left",
                                                                    tint = if (index > 0) MaterialTheme.colorScheme.primary else Color.LightGray,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                            }

                                                            Text(
                                                                text = "Move",
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )

                                                            IconButton(
                                                                onClick = {
                                                                    if (index < organizePagesList.size - 1) {
                                                                        val tmp = organizePagesList[index]
                                                                        organizePagesList[index] = organizePagesList[index + 1]
                                                                        organizePagesList[index + 1] = tmp
                                                                    }
                                                                },
                                                                enabled = index < organizePagesList.size - 1,
                                                                modifier = Modifier.size(28.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Filled.ArrowForward,
                                                                    contentDescription = "Move Right",
                                                                    tint = if (index < organizePagesList.size - 1) MaterialTheme.colorScheme.primary else Color.LightGray,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    val activeCount = organizePagesList.count { !it.isDeleted }
                                    Button(
                                        onClick = { executeOrganizePdf() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed),
                                        enabled = activeCount > 0
                                    ) {
                                        Icon(imageVector = Icons.Filled.Reorder, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Organize & Save PDF ($activeCount pages)",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            ToolWorkflowStep.PROCESSING -> {
                                ProcessingView(
                                    title = "Organizing PDF...",
                                    message = organizeProgressMessage,
                                    current = organizeProgressCurrent,
                                    total = organizeProgressTotal
                                )
                            }
                            ToolWorkflowStep.SUCCESS -> {
                                SuccessView(
                                    title = "PDF Organized Successfully",
                                    subtitle = "Your new PDF is ready with your exact page order and rotation adjustments.",
                                    downloadButtonLabel = if (organizeIsDownloaded) "Download Again" else "Download PDF",
                                    onDownload = {
                                        val file = organizeGeneratedFile ?: return@SuccessView
                                        val docItem = organizeGeneratedDocItem
                                        scope.launch {
                                            val dateSlug = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                            pdfEngine.saveFileToPublicDownloads(context, file, "organized-$dateSlug.pdf", "application/pdf")
                                            organizeIsDownloaded = true
                                            Toast.makeText(context, "✓ Saved organized PDF to Downloads folder", Toast.LENGTH_LONG).show()
                                            if (docItem != null) {
                                                onOpenDocument(docItem)
                                            }
                                        }
                                    },
                                    onOpen = organizeGeneratedDocItem?.let { doc -> { onOpenDocument(doc) } },
                                    onStartAgain = {
                                        organizeSourceUri = null
                                        organizePagesList.clear()
                                        organizeGeneratedFile = null
                                        organizeGeneratedDocItem = null
                                        organizeIsDownloaded = false
                                        organizeStep = ToolWorkflowStep.INITIAL_UPLOAD
                                    },
                                    startAgainLabel = "Organize Another PDF"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun rotateBitmap(source: Bitmap?, angle: Int): Bitmap? {
    if (source == null) return null
    return try {
        val matrix = Matrix().apply { postRotate(angle.toFloat()) }
        Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    } catch (e: Exception) {
        source
    }
}

// ========================================================
// REUSABLE WORKFLOW COMPONENTS
// ========================================================

@Composable
fun InitialUploadView(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    hint: String,
    onSelect: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(ColorPdfRed.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = ColorPdfRed,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onSelect,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
        ) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = buttonLabel,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = hint,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ProcessingView(
    title: String,
    message: String,
    current: Int,
    total: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = ColorPdfRed,
            strokeWidth = 4.dp,
            modifier = Modifier.size(56.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = message,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (total > 0) {
            LinearProgressIndicator(
                progress = { (current.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = ColorPdfRed,
                trackColor = ColorPdfRed.copy(alpha = 0.2f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Please wait...",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun SuccessView(
    title: String,
    subtitle: String,
    downloadButtonLabel: String,
    onDownload: () -> Unit,
    onOpen: (() -> Unit)?,
    onStartAgain: () -> Unit,
    startAgainLabel: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(Color(0xFF10B981).copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Success",
                tint = Color(0xFF10B981),
                modifier = Modifier.size(52.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "✓ $title",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onDownload,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
        ) {
            Icon(imageVector = Icons.Filled.Download, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = downloadButtonLabel,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (onOpen != null) {
            OutlinedButton(
                onClick = onOpen,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Filled.OpenInNew, contentDescription = null, tint = PrimaryBlue600)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Open in PDF Reader",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryBlue600
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        TextButton(
            onClick = onStartAgain,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = startAgainLabel,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
