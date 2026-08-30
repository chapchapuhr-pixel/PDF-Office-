package com.example.ui.screens.docx

import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StrikethroughS
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.ImeAction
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
import com.example.data.engine.DocxShapeType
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
    MOBILE_REFLOW,   // Clean mobile reading view with customizable themes
    EDIT_MODE        // Live WPS-style structured document editor
}

enum class ReadingTheme(val label: String, val bg: Color, val text: Color) {
    DEFAULT("White", Color.White, Color(0xFF1E293B)),
    SEPIA("Sepia", Color(0xFFFBF0D9), Color(0xFF5F4B32)),
    DARK("Night", Color(0xFF0F172A), Color(0xFFE2E8F0)),
    WARM("Warm", Color(0xFFFFFBEB), Color(0xFF451A03))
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

    // Reading settings
    var readingTheme by remember { mutableStateOf(ReadingTheme.DEFAULT) }
    var readingFontScale by remember { mutableFloatStateOf(1.0f) }

    // Search state
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Active page indicator
    var currentPageIndex by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()

    // Undo / Redo history for editing
    var undoStack by remember { mutableStateOf<List<List<DocxElement>>>(emptyList()) }
    var redoStack by remember { mutableStateOf<List<List<DocxElement>>>(emptyList()) }

    // Dialogs & Sheets
    var showInfoDialog by remember { mutableStateOf(false) }
    var showSaveAsDialog by remember { mutableStateOf(false) }
    var showInsertSheet by remember { mutableStateOf(false) }
    var showTableInsertDialog by remember { mutableStateOf(false) }
    var previewImageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Currently selected element for formatting in Edit Mode
    var selectedElementIndex by remember { mutableIntStateOf(-1) }
    var editingTableData by remember { mutableStateOf<Pair<Int, DocxElement.Table>?>(null) }

    // Image Picker for inserting images into document
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { pickedUri: Uri? ->
        if (pickedUri != null && docxModel != null) {
            try {
                context.contentResolver.openInputStream(pickedUri)?.use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    if (bitmap != null) {
                        val currentElements = docxModel!!.elements.toMutableList()
                        undoStack = undoStack + listOf(currentElements.toList())
                        redoStack = emptyList()

                        val newImg = DocxElement.InlineImage(
                            imageId = "img_${System.currentTimeMillis()}",
                            bitmap = bitmap,
                            originalWidthPx = bitmap.width,
                            originalHeightPx = bitmap.height,
                            displayWidthDp = 300,
                            displayHeightDp = (300f * bitmap.height / bitmap.width.coerceAtLeast(1)).toInt().coerceIn(120, 400),
                            caption = "Inserted Image"
                        )
                        currentElements.add(newImg)
                        docxModel = docxModel!!.copy(
                            elements = currentElements,
                            imageCount = docxModel!!.imageCount + 1
                        )
                        Toast.makeText(context, "Image inserted into document", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(documentUri) {
        isLoading = true
        val result = wordEngine.parseDocument(context, uri)
        if (result is DocumentResult.Success) {
            docxModel = result.data.docxData
            fileName = result.data.title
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
                                    text = if (viewMode == DocxViewMode.EDIT_MODE) "WPS Live Editor" else "Page ${currentPageIndex + 1} of $pageCount",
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
                        if (viewMode == DocxViewMode.EDIT_MODE) {
                            // Undo
                            IconButton(
                                onClick = {
                                    if (undoStack.isNotEmpty() && docxModel != null) {
                                        val previous = undoStack.last()
                                        redoStack = redoStack + listOf(docxModel!!.elements)
                                        undoStack = undoStack.dropLast(1)
                                        docxModel = docxModel!!.copy(elements = previous)
                                    }
                                },
                                enabled = undoStack.isNotEmpty()
                            ) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                            }

                            // Redo
                            IconButton(
                                onClick = {
                                    if (redoStack.isNotEmpty() && docxModel != null) {
                                        val next = redoStack.last()
                                        undoStack = undoStack + listOf(docxModel!!.elements)
                                        redoStack = redoStack.dropLast(1)
                                        docxModel = docxModel!!.copy(elements = next)
                                    }
                                },
                                enabled = redoStack.isNotEmpty()
                            ) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                            }

                            // Quick Save
                            IconButton(
                                onClick = {
                                    val model = docxModel ?: return@IconButton
                                    scope.launch {
                                        val success = wordEngine.saveDocxPackage(context, uri, model)
                                        if (success) {
                                            Toast.makeText(context, "Saved document successfully!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            showSaveAsDialog = true
                                        }
                                    }
                                }
                            ) {
                                Icon(imageVector = Icons.Filled.Save, contentDescription = "Save", tint = ColorWordBlue)
                            }
                        } else {
                            // Search Toggle
                            IconButton(onClick = { isSearchActive = !isSearchActive }) {
                                Icon(
                                    imageVector = if (isSearchActive) Icons.Filled.Close else Icons.Filled.Search,
                                    contentDescription = "Search",
                                    tint = if (isSearchActive) PrimaryBlue600 else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Mode Selector (Page / Reflow / Edit)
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

                        // Document Info
                        IconButton(onClick = { showInfoDialog = true }) {
                            Icon(imageVector = Icons.Filled.Info, contentDescription = "Document Info")
                        }

                        // Save As / Export to genuine DOCX
                        IconButton(onClick = { showSaveAsDialog = true }, modifier = Modifier.testTag("docx_save_button")) {
                            Icon(imageVector = Icons.Filled.Share, contentDescription = "Save As / Export")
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
                        if (viewMode == DocxViewMode.EDIT_MODE) {
                            // Edit Mode Toolbar Actions
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = { showInsertSheet = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = ColorWordBlue),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Insert", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Insert", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { viewMode = DocxViewMode.PAGINATED_PRINT }) {
                                    Icon(imageVector = Icons.Filled.Check, contentDescription = "Done", tint = ColorWordBlue)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Preview", color = ColorWordBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        } else if (viewMode == DocxViewMode.MOBILE_REFLOW) {
                            // Reflow Mode: Theme and Font controls
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ReadingTheme.values().forEach { theme ->
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .padding(2.dp)
                                            .clip(CircleShape)
                                            .background(theme.bg)
                                            .border(
                                                width = if (readingTheme == theme) 2.dp else 1.dp,
                                                color = if (readingTheme == theme) ColorWordBlue else Color.Gray,
                                                shape = CircleShape
                                            )
                                            .clickable { readingTheme = theme }
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { readingFontScale = (readingFontScale - 0.1f).coerceAtLeast(0.8f) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.Remove, contentDescription = "Font Smaller", modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = "${(readingFontScale * 100).toInt()}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { readingFontScale = (readingFontScale + 0.1f).coerceAtMost(1.6f) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Font Larger", modifier = Modifier.size(16.dp))
                                }
                            }
                        } else {
                            // Paginated Print Mode: Zoom & Page navigation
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
                        }

                        // Mode chip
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
                .background(if (viewMode == DocxViewMode.MOBILE_REFLOW) readingTheme.bg else Color(0xFFE2E8F0))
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
                    // Search bar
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

                    when (viewMode) {
                        DocxViewMode.PAGINATED_PRINT -> {
                            // Authentic Microsoft Word / WPS Print Preview pages - FIT PAGE Default
                            val pages = model?.pages ?: emptyList()
                            val pagePagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(Unit) {
                                        detectTransformGestures { _, _, zoom, _ ->
                                            zoomScale = (zoomScale * zoom).coerceIn(0.7f, 2.5f)
                                        }
                                    }
                            ) {
                                if (pages.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = ColorWordBlue)
                                    }
                                } else {
                                    androidx.compose.foundation.pager.HorizontalPager(
                                        state = pagePagerState,
                                        modifier = Modifier.fillMaxSize()
                                    ) { pageIdx ->
                                        val page = pages.getOrNull(pageIdx)
                                        if (page != null) {
                                            BoxWithConstraints(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 12.dp, vertical = 16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                val availW = maxWidth
                                                val availH = maxHeight
                                                
                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .graphicsLayer {
                                                            scaleX = zoomScale
                                                            scaleY = zoomScale
                                                        }
                                                        .shadow(elevation = 10.dp, shape = RoundedCornerShape(4.dp)),
                                                    shape = RoundedCornerShape(4.dp),
                                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 24.dp, vertical = 24.dp)
                                                    ) {
                                                        // Header
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(bottom = 8.dp),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = page.headerText ?: fileName,
                                                                fontSize = 11.sp,
                                                                color = Color.Gray,
                                                                fontWeight = FontWeight.Medium
                                                            )
                                                            Text(
                                                                text = "Page ${page.pageNumber} of ${pages.size}",
                                                                fontSize = 11.sp,
                                                                color = ColorWordBlue,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                                                        Spacer(modifier = Modifier.height(12.dp))

                                                        // Page Content Elements
                                                        SelectionContainer {
                                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                                for (element in page.elements) {
                                                                    DocxElementRenderer(
                                                                        element = element,
                                                                        searchQuery = searchQuery,
                                                                        onImageClick = { previewImageBitmap = it }
                                                                    )
                                                                }
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(16.dp))
                                                        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                                                        Spacer(modifier = Modifier.height(8.dp))

                                                        // Footer
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = page.footerText ?: "DocuPro Office Suite",
                                                                fontSize = 10.sp,
                                                                color = Color.LightGray
                                                            )
                                                            Text(
                                                                text = "Page ${page.pageNumber}",
                                                                fontSize = 10.sp,
                                                                color = Color.Gray
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Bottom Page Badge
                                if (pages.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 12.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.Black.copy(alpha = 0.6f))
                                            .padding(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "Page ${pagePagerState.currentPage + 1} of ${pages.size} (Fit Page)",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        DocxViewMode.MOBILE_REFLOW -> {
                            // Clean Continuous Reflow Reading Mode with eye comfort
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(readingTheme.bg)
                                    .padding(horizontal = 20.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val elements = model?.elements ?: emptyList()
                                items(elements) { element ->
                                    DocxReflowElementRenderer(
                                        element = element,
                                        theme = readingTheme,
                                        fontScale = readingFontScale,
                                        searchQuery = searchQuery,
                                        onImageClick = { previewImageBitmap = it }
                                    )
                                }
                            }
                        }

                        DocxViewMode.EDIT_MODE -> {
                            // WPS-STYLE LIVE STRUCTURED DOCUMENT EDITOR
                            val elements = model?.elements ?: emptyList()
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF1F5F9))
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = ColorWordBlue.copy(alpha = 0.08f)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(imageVector = Icons.Filled.Edit, contentDescription = null, tint = ColorWordBlue)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text("WPS Structured Document Editor", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColorWordBlue)
                                                Text("Tap any element below to edit text, change heading styles, format fonts, or manage tables.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }

                                itemsIndexed(elements) { index, element ->
                                    WpsElementEditorCard(
                                        index = index,
                                        element = element,
                                        isSelected = selectedElementIndex == index,
                                        onSelect = {
                                            selectedElementIndex = if (selectedElementIndex == index) -1 else index
                                        },
                                        onUpdateElement = { updated ->
                                            if (docxModel != null) {
                                                val list = docxModel!!.elements.toMutableList()
                                                undoStack = undoStack + listOf(list.toList())
                                                redoStack = emptyList()
                                                list[index] = updated
                                                docxModel = docxModel!!.copy(elements = list)
                                            }
                                        },
                                        onDelete = {
                                            if (docxModel != null) {
                                                val list = docxModel!!.elements.toMutableList()
                                                undoStack = undoStack + listOf(list.toList())
                                                redoStack = emptyList()
                                                list.removeAt(index)
                                                docxModel = docxModel!!.copy(elements = list)
                                                selectedElementIndex = -1
                                            }
                                        },
                                        onMoveUp = {
                                            if (index > 0 && docxModel != null) {
                                                val list = docxModel!!.elements.toMutableList()
                                                val item = list.removeAt(index)
                                                list.add(index - 1, item)
                                                docxModel = docxModel!!.copy(elements = list)
                                                selectedElementIndex = index - 1
                                            }
                                        },
                                        onMoveDown = {
                                            if (docxModel != null && index < docxModel!!.elements.size - 1) {
                                                val list = docxModel!!.elements.toMutableList()
                                                val item = list.removeAt(index)
                                                list.add(index + 1, item)
                                                docxModel = docxModel!!.copy(elements = list)
                                                selectedElementIndex = index + 1
                                            }
                                        },
                                        onEditTable = { table ->
                                            editingTableData = Pair(index, table)
                                        }
                                    )
                                }

                                item {
                                    Spacer(modifier = Modifier.height(60.dp))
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

    // Insert Elements Bottom Sheet
    if (showInsertSheet) {
        ModalBottomSheet(
            onDismissRequest = { showInsertSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Insert Document Element", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ColorWordBlue)
                HorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showInsertSheet = false
                            val current = docxModel?.elements?.toMutableList() ?: mutableListOf()
                            undoStack = undoStack + listOf(current.toList())
                            current.add(
                                DocxElement.Paragraph(
                                    runs = listOf(DocxRun(text = "New Section Title", isBold = true, fontSizeSp = 18f, color = Color(0xFF1E3A8A))),
                                    isHeading = true,
                                    headingLevel = 1
                                )
                            )
                            docxModel = docxModel?.copy(elements = current) ?: DocxDocumentModel(title = fileName, elements = current)
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Filled.Title, contentDescription = null, tint = ColorWordBlue)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Heading / Title", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showInsertSheet = false
                            val current = docxModel?.elements?.toMutableList() ?: mutableListOf()
                            undoStack = undoStack + listOf(current.toList())
                            current.add(
                                DocxElement.Paragraph(
                                    runs = listOf(DocxRun(text = "Type your paragraph text here..."))
                                )
                            )
                            docxModel = docxModel?.copy(elements = current) ?: DocxDocumentModel(title = fileName, elements = current)
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Outlined.Description, contentDescription = null, tint = ColorWordBlue)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Body Paragraph", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showInsertSheet = false
                            imagePickerLauncher.launch("image/*")
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = ColorWordBlue)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Image from Photos / Files", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showInsertSheet = false
                            showTableInsertDialog = true
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Filled.TableChart, contentDescription = null, tint = ColorWordBlue)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Table (Custom Rows & Columns)", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showInsertSheet = false
                            val current = docxModel?.elements?.toMutableList() ?: mutableListOf()
                            undoStack = undoStack + listOf(current.toList())
                            current.add(DocxElement.PageBreak())
                            docxModel = docxModel?.copy(elements = current) ?: DocxDocumentModel(title = fileName, elements = current)
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Filled.HorizontalRule, contentDescription = null, tint = ColorWordBlue)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Page Break", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }

    // Insert Table Dialog
    if (showTableInsertDialog) {
        var rowCountStr by remember { mutableStateOf("3") }
        var colCountStr by remember { mutableStateOf("3") }

        AlertDialog(
            onDismissRequest = { showTableInsertDialog = false },
            title = { Text("Insert Table", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = rowCountStr,
                        onValueChange = { rowCountStr = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Number of Rows (1-15)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = colCountStr,
                        onValueChange = { colCountStr = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Number of Columns (1-8)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rows = (rowCountStr.toIntOrNull() ?: 3).coerceIn(1, 15)
                        val cols = (colCountStr.toIntOrNull() ?: 3).coerceIn(1, 8)
                        val tableRows = mutableListOf<DocxTableRow>()

                        for (r in 0 until rows) {
                            val cells = mutableListOf<DocxTableCell>()
                            for (c in 0 until cols) {
                                val text = if (r == 0) "Header ${c + 1}" else "Row $r, Col ${c + 1}"
                                cells.add(
                                    DocxTableCell(
                                        paragraphs = listOf(
                                            DocxElement.Paragraph(
                                                runs = listOf(DocxRun(text = text, isBold = r == 0))
                                            )
                                        )
                                    )
                                )
                            }
                            tableRows.add(DocxTableRow(cells = cells, isHeader = r == 0))
                        }

                        val current = docxModel?.elements?.toMutableList() ?: mutableListOf()
                        undoStack = undoStack + listOf(current.toList())
                        current.add(DocxElement.Table(rows = tableRows))
                        docxModel = docxModel?.copy(elements = current, tableCount = (docxModel?.tableCount ?: 0) + 1) ?: DocxDocumentModel(title = fileName, elements = current)
                        showTableInsertDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorWordBlue)
                ) {
                    Text("Insert")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTableInsertDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Interactive Table Cell Editor Dialog
    if (editingTableData != null) {
        val (elemIdx, table) = editingTableData!!
        var activeTable by remember(table) { mutableStateOf(table) }

        Dialog(onDismissRequest = { editingTableData = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Edit Table Cells", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ColorWordBlue)
                        IconButton(onClick = { editingTableData = null }) {
                            Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(activeTable.rows) { rIdx, row ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = if (rIdx == 0) Color(0xFFF1F5F9) else Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = if (rIdx == 0) "Header Row" else "Row $rIdx",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    for ((cIdx, cell) in row.cells.withIndex()) {
                                        val cellText = cell.paragraphs.joinToString(" ") { it.fullPlainText }
                                        OutlinedTextField(
                                            value = cellText,
                                            onValueChange = { newText ->
                                                val updatedRows = activeTable.rows.toMutableList()
                                                val updatedCells = row.cells.toMutableList()
                                                updatedCells[cIdx] = DocxTableCell(
                                                    paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = newText, isBold = rIdx == 0)))),
                                                    backgroundColor = cell.backgroundColor
                                                )
                                                updatedRows[rIdx] = row.copy(cells = updatedCells)
                                                activeTable = activeTable.copy(rows = updatedRows)
                                            },
                                            label = { Text("Col ${cIdx + 1}", fontSize = 10.sp) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 2.dp),
                                            singleLine = true
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { editingTableData = null }) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (docxModel != null) {
                                    val list = docxModel!!.elements.toMutableList()
                                    undoStack = undoStack + listOf(list.toList())
                                    list[elemIdx] = activeTable
                                    docxModel = docxModel!!.copy(elements = list)
                                }
                                editingTableData = null
                                Toast.makeText(context, "Table updated", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ColorWordBlue)
                        ) {
                            Text("Save Table")
                        }
                    }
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
                        Text("Embedded Word Image", fontSize = 16.sp, fontWeight = FontWeight.Bold)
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

    // Save As Dialog (Produces a 100% Genuine DOCX Package)
    if (showSaveAsDialog) {
        SaveAsDialog(
            initialName = fileName,
            onDismiss = { showSaveAsDialog = false },
            onSave = { newNameWithExt ->
                showSaveAsDialog = false
                val actualName = if (newNameWithExt.endsWith(".docx")) newNameWithExt else "$newNameWithExt.docx"
                val model = docxModel ?: return@SaveAsDialog
                scope.launch {
                    val targetFile = File(context.getExternalFilesDir(null), actualName)
                    val success = wordEngine.saveDocxToFile(targetFile, model)
                    if (success) {
                        val newDoc = DocumentItem(
                            uriString = Uri.fromFile(targetFile).toString(),
                            displayName = actualName,
                            extension = "docx",
                            fileType = DocumentFileType.WORD,
                            sizeBytes = targetFile.length(),
                            dateModified = targetFile.lastModified()
                        )
                        repository.insertDocument(newDoc)
                        Toast.makeText(context, "Saved as genuine Microsoft Word document: $actualName", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Failed to save file", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}

/* -------------------------------------------------------------
   WPS STRUCTURED ELEMENT EDITOR CARD
   Provides rich interactive editing for paragraphs, headings,
   lists, colors, tables, and images.
   ------------------------------------------------------------- */

@Composable
fun WpsElementEditorCard(
    index: Int,
    element: DocxElement,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onUpdateElement: (DocxElement) -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEditTable: (DocxElement.Table) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFF8FAFC) else Color.White),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) ColorWordBlue else Color(0xFFE2E8F0)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header Bar with Element Type & Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = when (element) {
                        is DocxElement.Paragraph -> if (element.isHeading) Color(0xFFDBEAFE) else Color(0xFFF1F5F9)
                        is DocxElement.Table -> Color(0xFFDCFCE7)
                        is DocxElement.InlineImage -> Color(0xFFFEF3C7)
                        is DocxElement.Shape -> Color(0xFFE0E7FF)
                        is DocxElement.PageBreak -> Color(0xFFEDE9FE)
                        is DocxElement.HorizontalRule -> Color(0xFFF1F5F9)
                    }
                ) {
                    Text(
                        text = when (element) {
                            is DocxElement.Paragraph -> when {
                                element.isHeading -> "Heading ${element.headingLevel}"
                                element.isBullet -> "Bullet List"
                                element.isNumbered -> "Numbered List"
                                else -> "Paragraph"
                            }
                            is DocxElement.Table -> "Table (${element.rows.size} rows)"
                            is DocxElement.InlineImage -> "Image"
                            is DocxElement.Shape -> "Shape (${element.shapeType.label})"
                            is DocxElement.PageBreak -> "Page Break"
                            is DocxElement.HorizontalRule -> "Horizontal Line"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onMoveUp, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Filled.ArrowUpward, contentDescription = "Move Up", modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onMoveDown, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Filled.ArrowDownward, contentDescription = "Move Down", modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (element) {
                is DocxElement.Paragraph -> {
                    var textValue by remember(element) { mutableStateOf(element.fullPlainText) }

                    OutlinedTextField(
                        value = textValue,
                        onValueChange = { newText ->
                            textValue = newText
                            val updatedRun = if (element.runs.isNotEmpty()) {
                                element.runs.first().copy(text = newText)
                            } else {
                                DocxRun(text = newText)
                            }
                            onUpdateElement(element.copy(runs = listOf(updatedRun)))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = if (element.isHeading) 16.sp else 14.sp,
                            fontWeight = if (element.runs.any { it.isBold }) FontWeight.Bold else FontWeight.Normal,
                            fontStyle = if (element.runs.any { it.isItalic }) FontStyle.Italic else FontStyle.Normal,
                            color = element.runs.firstOrNull()?.color ?: Color(0xFF1E293B)
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ColorWordBlue,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )

                    if (isSelected) {
                        Spacer(modifier = Modifier.height(8.dp))
                        // Formatting controls toolbar
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Bold Toggle
                            item {
                                val isBold = element.runs.any { it.isBold }
                                IconButton(
                                    onClick = {
                                        val newRuns = element.runs.map { it.copy(isBold = !isBold) }
                                        onUpdateElement(element.copy(runs = newRuns))
                                    },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(if (isBold) Color(0xFFDBEAFE) else Color.Transparent, RoundedCornerShape(4.dp))
                                ) {
                                    Icon(imageVector = Icons.Filled.FormatBold, contentDescription = "Bold", tint = if (isBold) ColorWordBlue else Color.Gray)
                                }
                            }

                            // Italic Toggle
                            item {
                                val isItalic = element.runs.any { it.isItalic }
                                IconButton(
                                    onClick = {
                                        val newRuns = element.runs.map { it.copy(isItalic = !isItalic) }
                                        onUpdateElement(element.copy(runs = newRuns))
                                    },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(if (isItalic) Color(0xFFDBEAFE) else Color.Transparent, RoundedCornerShape(4.dp))
                                ) {
                                    Icon(imageVector = Icons.Filled.FormatItalic, contentDescription = "Italic", tint = if (isItalic) ColorWordBlue else Color.Gray)
                                }
                            }

                            // Underline Toggle
                            item {
                                val isUnderline = element.runs.any { it.isUnderline }
                                IconButton(
                                    onClick = {
                                        val newRuns = element.runs.map { it.copy(isUnderline = !isUnderline) }
                                        onUpdateElement(element.copy(runs = newRuns))
                                    },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(if (isUnderline) Color(0xFFDBEAFE) else Color.Transparent, RoundedCornerShape(4.dp))
                                ) {
                                    Icon(imageVector = Icons.Filled.FormatUnderlined, contentDescription = "Underline", tint = if (isUnderline) ColorWordBlue else Color.Gray)
                                }
                            }

                            // Style Selector: Heading 1, Heading 2, Normal
                            item {
                                FilterChip(
                                    selected = element.isHeading && element.headingLevel == 1,
                                    onClick = {
                                        val isH1 = element.isHeading && element.headingLevel == 1
                                        val newRuns = element.runs.map { it.copy(fontSizeSp = if (isH1) 15f else 18f, isBold = !isH1, color = if (isH1) Color(0xFF1E293B) else Color(0xFF1E3A8A)) }
                                        onUpdateElement(element.copy(isHeading = !isH1, headingLevel = if (isH1) 0 else 1, runs = newRuns))
                                    },
                                    label = { Text("H1", fontSize = 10.sp) }
                                )
                            }

                            item {
                                FilterChip(
                                    selected = element.isHeading && element.headingLevel == 2,
                                    onClick = {
                                        val isH2 = element.isHeading && element.headingLevel == 2
                                        val newRuns = element.runs.map { it.copy(fontSizeSp = if (isH2) 15f else 16f, isBold = !isH2, color = if (isH2) Color(0xFF1E293B) else Color(0xFF2563EB)) }
                                        onUpdateElement(element.copy(isHeading = !isH2, headingLevel = if (isH2) 0 else 2, runs = newRuns))
                                    },
                                    label = { Text("H2", fontSize = 10.sp) }
                                )
                            }

                            // Bullet list
                            item {
                                IconButton(
                                    onClick = {
                                        onUpdateElement(element.copy(isBullet = !element.isBullet, isNumbered = false))
                                    },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(if (element.isBullet) Color(0xFFDBEAFE) else Color.Transparent, RoundedCornerShape(4.dp))
                                ) {
                                    Icon(imageVector = Icons.AutoMirrored.Filled.FormatListBulleted, contentDescription = "Bullet", tint = if (element.isBullet) ColorWordBlue else Color.Gray)
                                }
                            }

                            // Numbered list
                            item {
                                IconButton(
                                    onClick = {
                                        onUpdateElement(element.copy(isNumbered = !element.isNumbered, isBullet = false))
                                    },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(if (element.isNumbered) Color(0xFFDBEAFE) else Color.Transparent, RoundedCornerShape(4.dp))
                                ) {
                                    Icon(imageVector = Icons.Filled.FormatListNumbered, contentDescription = "Numbered", tint = if (element.isNumbered) ColorWordBlue else Color.Gray)
                                }
                            }

                            // Alignment
                            item {
                                IconButton(
                                    onClick = {
                                        val nextAlign = when (element.alignment) {
                                            TextAlign.Start -> TextAlign.Center
                                            TextAlign.Center -> TextAlign.End
                                            TextAlign.End -> TextAlign.Justify
                                            else -> TextAlign.Start
                                        }
                                        onUpdateElement(element.copy(alignment = nextAlign))
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = when (element.alignment) {
                                            TextAlign.Center -> Icons.Filled.FormatAlignCenter
                                            TextAlign.End, TextAlign.Right -> Icons.AutoMirrored.Filled.FormatAlignRight
                                            TextAlign.Justify -> Icons.Filled.FormatAlignJustify
                                            else -> Icons.AutoMirrored.Filled.FormatAlignLeft
                                        },
                                        contentDescription = "Align",
                                        tint = ColorWordBlue
                                    )
                                }
                            }
                        }
                    }
                }

                is DocxElement.Table -> {
                    Column {
                        Text(
                            text = "Table with ${element.rows.size} rows and ${element.rows.firstOrNull()?.cells?.size ?: 0} columns",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onEditTable(element) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Table Cells & Structure", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                is DocxElement.InlineImage -> {
                    if (element.bitmap != null) {
                        Image(
                            bitmap = element.bitmap.asImageBitmap(),
                            contentDescription = "Image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                is DocxElement.PageBreak -> {
                    Text(
                        text = "------- Page Break -------",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is DocxElement.HorizontalRule -> {
                    HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 2.dp)
                }

                is DocxElement.Shape -> {
                    val cornerRadius = if (element.shapeType == DocxShapeType.CIRCLE) 40.dp else 4.dp
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(cornerRadius),
                            color = element.fillColor,
                            border = androidx.compose.foundation.BorderStroke(element.strokeWidth.dp, element.strokeColor),
                            modifier = Modifier
                                .width(element.widthDp.dp)
                                .height(element.heightDp.dp)
                        ) {
                            if (element.label.isNotBlank()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = element.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = element.strokeColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/* -------------------------------------------------------------
   REFLOW ELEMENT RENDERER (Reading Mode)
   ------------------------------------------------------------- */

@Composable
fun DocxReflowElementRenderer(
    element: DocxElement,
    theme: ReadingTheme,
    fontScale: Float,
    searchQuery: String,
    onImageClick: (Bitmap) -> Unit
) {
    when (element) {
        is DocxElement.Paragraph -> {
            val annotated = buildAnnotatedString {
                for (run in element.runs) {
                    val text = run.text
                    val isHighlight = searchQuery.isNotBlank() && text.contains(searchQuery, ignoreCase = true)
                    val style = SpanStyle(
                        fontSize = (run.fontSizeSp * fontScale).sp,
                        fontWeight = if (run.isBold) FontWeight.Bold else FontWeight.Normal,
                        fontStyle = if (run.isItalic) FontStyle.Italic else FontStyle.Normal,
                        textDecoration = if (run.isUnderline) TextDecoration.Underline else TextDecoration.None,
                        color = if (theme == ReadingTheme.DARK) Color(0xFFF1F5F9) else (run.color ?: theme.text),
                        background = if (isHighlight) Color(0xFFFEF08A) else (run.highlightColor ?: Color.Transparent)
                    )
                    withStyle(style) { append(text) }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp, horizontal = (element.indentLevel * 16).dp),
                verticalAlignment = Alignment.Top
            ) {
                if (element.isBullet) {
                    Text("• ", fontSize = (16 * fontScale).sp, fontWeight = FontWeight.Bold, color = ColorWordBlue)
                } else if (element.isNumbered) {
                    Text("${element.listIndex}. ", fontSize = (15 * fontScale).sp, fontWeight = FontWeight.Bold, color = ColorWordBlue)
                }
                Text(
                    text = annotated,
                    textAlign = element.alignment,
                    modifier = Modifier.weight(1f),
                    lineHeight = ((if (element.isHeading) 28 else 24) * fontScale).sp
                )
            }
        }
        is DocxElement.Table -> {
            DocxTableView(table = element, searchQuery = searchQuery)
        }
        is DocxElement.InlineImage -> {
            DocxImageView(image = element, onImageClick = onImageClick)
        }
        is DocxElement.Shape -> {
            val cornerRadius = if (element.shapeType == DocxShapeType.CIRCLE) 40.dp else 4.dp
            Surface(
                shape = RoundedCornerShape(cornerRadius),
                color = element.fillColor,
                border = androidx.compose.foundation.BorderStroke(element.strokeWidth.dp, element.strokeColor),
                modifier = Modifier
                    .padding(vertical = 6.dp)
                    .width(element.widthDp.dp)
                    .height(element.heightDp.dp)
            ) {
                if (element.label.isNotBlank()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = element.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = element.strokeColor)
                    }
                }
            }
        }
        is DocxElement.PageBreak -> {
            HorizontalDivider(color = Color(0xFF94A3B8).copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp))
        }
        is DocxElement.HorizontalRule -> {
            HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

/* -------------------------------------------------------------
   AUTHENTIC A4 / LETTER PAGINATED SHEET COMPOSABLES
   ------------------------------------------------------------- */

@Composable
fun DocxPageSheetView(
    page: DocxPage,
    totalPages: Int,
    zoomScale: Float,
    searchQuery: String,
    onImageClick: (Bitmap) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = zoomScale
                scaleY = zoomScale
            }
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(4.dp)),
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
        is DocxElement.Shape -> {
            val cornerRadius = if (element.shapeType == DocxShapeType.CIRCLE) 40.dp else 4.dp
            Surface(
                shape = RoundedCornerShape(cornerRadius),
                color = element.fillColor,
                border = androidx.compose.foundation.BorderStroke(element.strokeWidth.dp, element.strokeColor),
                modifier = Modifier
                    .padding(vertical = 6.dp)
                    .width(element.widthDp.dp)
                    .height(element.heightDp.dp)
            ) {
                if (element.label.isNotBlank()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = element.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = element.strokeColor)
                    }
                }
            }
        }
        is DocxElement.HorizontalRule -> {
            HorizontalDivider(
                color = Color(0xFFCBD5E1),
                thickness = element.thicknessDp.dp,
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }
        is DocxElement.PageBreak -> {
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

            val spanStyle = SpanStyle(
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
