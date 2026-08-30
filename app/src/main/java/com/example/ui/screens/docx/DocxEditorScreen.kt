package com.example.ui.screens.docx

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ads.NativeDocumentAdCard
import com.example.data.db.DocuProDatabase
import com.example.data.engine.DocxDocumentModel
import com.example.data.engine.DocxElement
import com.example.data.engine.DocxPage
import com.example.data.engine.DocxRun
import com.example.data.engine.DocxTableCell
import com.example.data.engine.DocxTableRow
import com.example.data.engine.WordDocumentEngine
import com.example.data.model.DocumentFileType
import com.example.data.model.DocumentItem
import com.example.data.model.DocumentResult
import com.example.data.repository.DocumentRepository
import com.example.ui.components.SaveAsDialog
import com.example.ui.theme.ColorWordBlue
import com.example.ui.theme.PrimaryBlue600
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DocxViewMode {
    PAGINATED_PRINT, // WPS Office standard A4 paper pages
    MOBILE_REFLOW,   // Clean mobile reading view
    EDIT_MODE        // Live document text editor
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocxEditorScreen(
    documentUri: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val wordEngine = remember { WordDocumentEngine() }
    val db = remember { DocuProDatabase.getDatabase(context) }
    val repository = remember { DocumentRepository(context, db.documentDao(), db.annotationDao(), db.scanDao()) }
    val uri = remember(documentUri) { Uri.parse(documentUri) }

    var docxModel by remember { mutableStateOf<DocxDocumentModel?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var fileName by remember { mutableStateOf("Document.docx") }
    var viewMode by remember { mutableStateOf(DocxViewMode.PAGINATED_PRINT) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var isFullScreen by remember { mutableStateOf(false) }

    // Search state
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Active page indicator
    var currentPageIndex by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()

    // Dialogs
    var showInfoDialog by remember { mutableStateOf(false) }
    var showSaveAsDialog by remember { mutableStateOf(false) }
    var previewImageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Edit mode state
    var editableText by remember { mutableStateOf(TextFieldValue("")) }

    LaunchedEffect(documentUri) {
        isLoading = true
        val result = wordEngine.parseDocument(context, uri)
        if (result is DocumentResult.Success) {
            docxModel = result.data.docxData
            fileName = result.data.title
            val plainText = result.data.textContent
            editableText = TextFieldValue(plainText)
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            if (!isFullScreen) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = fileName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.testTag("docx_title_text")
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = ColorWordBlue.copy(alpha = 0.15f),
                                    modifier = Modifier.padding(end = 6.dp)
                                ) {
                                    Text(
                                        text = "DOCX",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ColorWordBlue,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                                val pageCount = docxModel?.pages?.size ?: 1
                                Text(
                                    text = "Page ${currentPageIndex + 1} of $pageCount",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("docx_back_button")) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        // Search Toggle
                        IconButton(onClick = { isSearchActive = !isSearchActive }) {
                            Icon(
                                imageVector = if (isSearchActive) Icons.Filled.Close else Icons.Filled.Search,
                                contentDescription = "Search",
                                tint = if (isSearchActive) PrimaryBlue600 else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // View Mode Toggle (Page / Reflow / Edit)
                        IconButton(onClick = {
                            viewMode = when (viewMode) {
                                DocxViewMode.PAGINATED_PRINT -> DocxViewMode.MOBILE_REFLOW
                                DocxViewMode.MOBILE_REFLOW -> DocxViewMode.EDIT_MODE
                                DocxViewMode.EDIT_MODE -> DocxViewMode.PAGINATED_PRINT
                            }
                        }) {
                            Icon(
                                imageVector = when (viewMode) {
                                    DocxViewMode.PAGINATED_PRINT -> Icons.Filled.MenuBook
                                    DocxViewMode.MOBILE_REFLOW -> Icons.Outlined.Description
                                    DocxViewMode.EDIT_MODE -> Icons.Filled.Edit
                                },
                                contentDescription = "Switch View Mode",
                                tint = PrimaryBlue600
                            )
                        }

                        // Fullscreen Toggle
                        IconButton(onClick = { isFullScreen = !isFullScreen }) {
                            Icon(
                                imageVector = Icons.Filled.Fullscreen,
                                contentDescription = "Full Screen"
                            )
                        }

                        // Document Info
                        IconButton(onClick = { showInfoDialog = true }) {
                            Icon(imageVector = Icons.Filled.Info, contentDescription = "Document Info")
                        }

                        // Save As / Export
                        IconButton(onClick = { showSaveAsDialog = true }, modifier = Modifier.testTag("docx_save_button")) {
                            Icon(imageVector = Icons.Filled.Save, contentDescription = "Save / Export")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        },
        bottomBar = {
            if (!isFullScreen) {
                BottomAppBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.height(56.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Zoom controls
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { zoomScale = (zoomScale - 0.15f).coerceAtLeast(0.6f) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.Remove, contentDescription = "Zoom Out", modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "${(zoomScale * 100).toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .clickable { zoomScale = 1.0f }
                            )
                            IconButton(
                                onClick = { zoomScale = (zoomScale + 0.15f).coerceAtMost(2.5f) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = "Zoom In", modifier = Modifier.size(18.dp))
                            }
                        }

                        // Page Navigation (< Page X >)
                        val totalPages = docxModel?.pages?.size ?: 1
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (currentPageIndex > 0) {
                                        currentPageIndex--
                                        scope.launch { listState.animateScrollToItem(currentPageIndex) }
                                    }
                                },
                                enabled = currentPageIndex > 0,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.ChevronLeft, contentDescription = "Previous Page")
                            }

                            Text(
                                text = "${currentPageIndex + 1} / $totalPages",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )

                            IconButton(
                                onClick = {
                                    if (currentPageIndex < totalPages - 1) {
                                        currentPageIndex++
                                        scope.launch { listState.animateScrollToItem(currentPageIndex) }
                                    }
                                },
                                enabled = currentPageIndex < totalPages - 1,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = "Next Page")
                            }
                        }

                        // Mode indicator chip
                        FilterChip(
                            selected = true,
                            onClick = {
                                viewMode = when (viewMode) {
                                    DocxViewMode.PAGINATED_PRINT -> DocxViewMode.MOBILE_REFLOW
                                    DocxViewMode.MOBILE_REFLOW -> DocxViewMode.EDIT_MODE
                                    DocxViewMode.EDIT_MODE -> DocxViewMode.PAGINATED_PRINT
                                }
                            },
                            label = {
                                Text(
                                    text = when (viewMode) {
                                        DocxViewMode.PAGINATED_PRINT -> "Page View"
                                        DocxViewMode.MOBILE_REFLOW -> "Reflow"
                                        DocxViewMode.EDIT_MODE -> "Edit"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ColorWordBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFE2E8F0)) // Office document viewer canvas background
        ) {
            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = ColorWordBlue)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Rendering Word document...",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val model = docxModel

                Column(modifier = Modifier.fillMaxSize()) {
                    // Search bar if active
                    AnimatedVisibility(visible = isSearchActive) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shadowElevation = 4.dp,
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Search text in document...", fontSize = 13.sp) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear")
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Main View Content based on ViewMode
                    when (viewMode) {
                        DocxViewMode.PAGINATED_PRINT -> {
                            // Professional WPS Office-grade A4 paginated view
                            val pages = model?.pages ?: emptyList()
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(Unit) {
                                        detectTransformGestures { _, _, zoom, _ ->
                                            zoomScale = (zoomScale * zoom).coerceIn(0.6f, 2.5f)
                                        }
                                    },
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                itemsIndexed(pages) { index, page ->
                                    LaunchedEffect(listState.firstVisibleItemIndex) {
                                        currentPageIndex = listState.firstVisibleItemIndex
                                    }
                                    DocxPageCard(
                                        page = page,
                                        totalPages = pages.size,
                                        zoomScale = zoomScale,
                                        searchQuery = searchQuery,
                                        onImageClick = { previewImageBitmap = it }
                                    )
                                }
                            }
                        }

                        DocxViewMode.MOBILE_REFLOW -> {
                            // Responsive mobile reading view
                            val elements = model?.elements ?: emptyList()
                            SelectionContainer {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.White)
                                        .padding(horizontal = 20.dp, vertical = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(elements) { element ->
                                        DocxElementRenderer(
                                            element = element,
                                            searchQuery = searchQuery,
                                            onImageClick = { previewImageBitmap = it }
                                        )
                                    }
                                }
                            }
                        }

                        DocxViewMode.EDIT_MODE -> {
                            // Interactive Word editor
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.White)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "Editing: $fileName",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorWordBlue
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = editableText,
                                    onValueChange = { editableText = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ColorWordBlue,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                    )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        scope.launch {
                                            val success = wordEngine.saveDocxText(context, uri, editableText.text)
                                            if (success) {
                                                Toast.makeText(context, "Word document saved successfully!", Toast.LENGTH_SHORT).show()
                                                viewMode = DocxViewMode.PAGINATED_PRINT
                                                // Reload
                                                val res = wordEngine.parseDocument(context, uri)
                                                if (res is DocumentResult.Success) {
                                                    docxModel = res.data.docxData
                                                }
                                            } else {
                                                Toast.makeText(context, "Unable to overwrite original file. Use Save As.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = ColorWordBlue),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.Save, contentDescription = "Save", tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Save Changes", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Fullscreen Exit Floating Button
            if (isFullScreen) {
                IconButton(
                    onClick = { isFullScreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(imageVector = Icons.Filled.FullscreenExit, contentDescription = "Exit Fullscreen", tint = Color.White)
                }
            }
        }
    }

    // Image Zoom Dialog
    if (previewImageBitmap != null) {
        Dialog(onDismissRequest = { previewImageBitmap = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Embedded Word Image",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { previewImageBitmap = null }) {
                            Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Image(
                        bitmap = previewImageBitmap!!.asImageBitmap(),
                        contentDescription = "Extracted Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Dimensions: ${previewImageBitmap!!.width} x ${previewImageBitmap!!.height} px",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    // Document Info Dialog
    if (showInfoDialog) {
        val model = docxModel
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("Document Properties", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoRow("File Name", fileName)
                    InfoRow("Format", "Microsoft Word Open XML (.docx)")
                    InfoRow("Pages", "${model?.pages?.size ?: 1}")
                    InfoRow("Word Count", "${model?.wordCount ?: 0}")
                    InfoRow("Characters", "${model?.characterCount ?: 0}")
                    InfoRow("Paragraphs", "${model?.paragraphCount ?: 0}")
                    InfoRow("Tables", "${model?.tableCount ?: 0}")
                    InfoRow("Embedded Images", "${model?.imageCount ?: 0}")
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Save As Dialog
    if (showSaveAsDialog) {
        SaveAsDialog(
            initialName = fileName,
            onDismiss = { showSaveAsDialog = false },
            onSave = { newNameWithExt ->
                showSaveAsDialog = false
                scope.launch {
                    val actualName = if (newNameWithExt.endsWith(".docx")) newNameWithExt else "$newNameWithExt.docx"
                    val ext = actualName.substringAfterLast('.', "docx")
                    val savedFile = File(context.getExternalFilesDir(null), actualName)
                    val plain = docxModel?.elements?.filterIsInstance<DocxElement.Paragraph>()?.joinToString("\n\n") { it.fullPlainText } ?: editableText.text
                    savedFile.writeText(plain)

                    val newDoc = DocumentItem(
                        uriString = Uri.fromFile(savedFile).toString(),
                        displayName = actualName,
                        extension = ext,
                        fileType = DocumentFileType.WORD,
                        sizeBytes = savedFile.length(),
                        dateModified = savedFile.lastModified()
                    )
                    repository.insertDocument(newDoc)
                    Toast.makeText(context, "Saved as $actualName", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
fun DocxPageCard(
    page: DocxPage,
    totalPages: Int,
    zoomScale: Float,
    searchQuery: String,
    onImageClick: (Bitmap) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(scaleX = zoomScale, scaleY = zoomScale)
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(4.dp))
            .testTag("docx_page_card_${page.pageNumber}"),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = page.headerText ?: "Word Document",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "PDF Office",
                    fontSize = 11.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Bold
                )
            }
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            // Page Content Elements
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (element in page.elements) {
                        DocxElementRenderer(
                            element = element,
                            searchQuery = searchQuery,
                            onImageClick = onImageClick
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

            // Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Page ${page.pageNumber} of $totalPages",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date()),
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun DocxElementRenderer(
    element: DocxElement,
    searchQuery: String,
    onImageClick: (Bitmap) -> Unit
) {
    when (element) {
        is DocxElement.Paragraph -> {
            DocxParagraphView(paragraph = element, searchQuery = searchQuery)
        }
        is DocxElement.Table -> {
            DocxTableView(table = element, searchQuery = searchQuery)
        }
        is DocxElement.InlineImage -> {
            DocxImageView(image = element, onImageClick = onImageClick)
        }
        is DocxElement.HorizontalRule -> {
            HorizontalDivider(
                color = Color(0xFFCBD5E1),
                thickness = element.thicknessDp.dp,
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }
        is DocxElement.PageBreak -> {
            // Visual subtle break line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFF94A3B8))
                Text(
                    text = " Page Break ",
                    fontSize = 10.sp,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFF94A3B8))
            }
        }
    }
}

@Composable
fun DocxParagraphView(
    paragraph: DocxElement.Paragraph,
    searchQuery: String
) {
    val annotated = buildAnnotatedString {
        for (run in paragraph.runs) {
            val text = run.text
            val isHighlight = searchQuery.isNotBlank() && text.contains(searchQuery, ignoreCase = true)

            var spanStyle = SpanStyle(
                fontSize = run.fontSizeSp.sp,
                fontWeight = if (run.isBold) FontWeight.Bold else FontWeight.Normal,
                fontStyle = if (run.isItalic) FontStyle.Italic else FontStyle.Normal,
                textDecoration = when {
                    run.isUnderline && run.isStrikethrough -> TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
                    run.isUnderline -> TextDecoration.Underline
                    run.isStrikethrough -> TextDecoration.LineThrough
                    else -> TextDecoration.None
                },
                color = run.color ?: Color(0xFF1E293B),
                background = if (isHighlight) Color(0xFFFEF08A) else (run.highlightColor ?: Color.Transparent)
            )

            withStyle(spanStyle) {
                append(text)
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = paragraph.topSpacingDp.dp,
                bottom = paragraph.bottomSpacingDp.dp,
                start = (paragraph.indentLevel * 16).dp
            ),
        verticalAlignment = Alignment.Top
    ) {
        if (paragraph.isBullet) {
            Text(
                text = "• ",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ColorWordBlue,
                modifier = Modifier.padding(end = 6.dp)
            )
        } else if (paragraph.isNumbered) {
            Text(
                text = "${paragraph.listIndex}. ",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = ColorWordBlue,
                modifier = Modifier.padding(end = 6.dp)
            )
        }

        Text(
            text = annotated,
            textAlign = paragraph.alignment,
            modifier = Modifier.weight(1f),
            lineHeight = (if (paragraph.isHeading) 26 else 22).sp
        )
    }
}

@Composable
fun DocxImageView(
    image: DocxElement.InlineImage,
    onImageClick: (Bitmap) -> Unit
) {
    if (image.bitmap != null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onImageClick(image.bitmap) },
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Image(
                    bitmap = image.bitmap.asImageBitmap(),
                    contentDescription = image.caption ?: "Document Image",
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(image.displayHeightDp.dp),
                    contentScale = ContentScale.Fit
                )
            }
            if (image.caption != null) {
                Text(
                    text = image.caption,
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun DocxTableView(
    table: DocxElement.Table,
    searchQuery: String
) {
    val scrollState = rememberScrollState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
    ) {
        Box(modifier = Modifier.horizontalScroll(scrollState)) {
            Column {
                for ((rIdx, row) in table.rows.withIndex()) {
                    Row(
                        modifier = Modifier
                            .background(if (row.isHeader) Color(0xFFF1F5F9) else if (rIdx % 2 == 1) Color(0xFFF8FAFC) else Color.White)
                            .border(width = 0.5.dp, color = Color(0xFFE2E8F0))
                    ) {
                        for (cell in row.cells) {
                            Box(
                                modifier = Modifier
                                    .width(140.dp)
                                    .border(width = 0.5.dp, color = Color(0xFFCBD5E1))
                                    .background(cell.backgroundColor ?: Color.Transparent)
                                    .padding(8.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (p in cell.paragraphs) {
                                        DocxParagraphView(paragraph = p, searchQuery = searchQuery)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
