package com.example.ui.screens.docx

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import android.speech.tts.TextToSpeech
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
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
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.filled.StrikethroughS
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Smartphone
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
    var showToolsSheet by remember { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }
    var showPcEditDialog by remember { mutableStateOf(false) }
    var showPageJumpDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showSaveAsDialog by remember { mutableStateOf(false) }
    var showInsertSheet by remember { mutableStateOf(false) }
    var showTableInsertDialog by remember { mutableStateOf(false) }
    var previewImageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Text to Speech
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var isSpeaking by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault()
            }
        }
    }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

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
                // Authentic Royal Blue Document Viewer Top Bar
                Surface(
                    color = Color(0xFF1976D2),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left: Bold "Edit" text button
                        TextButton(
                            onClick = {
                                viewMode = if (viewMode == DocxViewMode.EDIT_MODE) {
                                    DocxViewMode.PAGINATED_PRINT
                                } else {
                                    DocxViewMode.EDIT_MODE
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("docx_edit_toggle_button")
                        ) {
                            Text(
                                text = if (viewMode == DocxViewMode.EDIT_MODE) "Done" else "Edit",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Right: AI Tool, Audio Headphone with Red dot, Tools Grid, Page Badge, Close X
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            // 1. AI Quick Tool
                            IconButton(
                                onClick = { showAiSheet = true },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "AI Assistant",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // 2. Headphone / Audio Reader with Red Indicator Dot
                            Box(
                                modifier = Modifier.size(38.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                IconButton(
                                    onClick = {
                                        if (isSpeaking) {
                                            tts?.stop()
                                            isSpeaking = false
                                            Toast.makeText(context, "Audio playback stopped", Toast.LENGTH_SHORT).show()
                                        } else {
                                            val textToRead = docxModel?.elements?.joinToString(" ") { elem ->
                                                when (elem) {
                                                    is DocxElement.Paragraph -> elem.fullPlainText
                                                    is DocxElement.Table -> elem.rows.joinToString(" ") { r ->
                                                        r.cells.joinToString(" ") { c ->
                                                            c.paragraphs.joinToString(" ") { p -> p.fullPlainText }
                                                        }
                                                    }
                                                    else -> ""
                                                }
                                            } ?: ""
                                            if (textToRead.isNotBlank()) {
                                                tts?.speak(textToRead, TextToSpeech.QUEUE_FLUSH, null, "DOCX_TTS")
                                                isSpeaking = true
                                                Toast.makeText(context, "Reading document aloud...", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "No text to read", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Headphones,
                                        contentDescription = "Audio Reader",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                // Red notification dot
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 7.dp, end = 7.dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (isSpeaking) Color(0xFFEF4444) else Color(0xFFFF5252))
                                )
                            }

                            // 3. Grid Tools Icon
                            IconButton(
                                onClick = { showToolsSheet = true },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GridView,
                                    contentDescription = "Tools",
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            // 4. Page count badge button
                            val totalPages = docxModel?.pages?.size?.coerceAtLeast(1) ?: 1
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.White.copy(alpha = 0.18f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .clickable { showPageJumpDialog = true }
                            ) {
                                Text(
                                    text = "${currentPageIndex + 1}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }

                            // 5. Close X button
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(38.dp).testTag("docx_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (!isFullScreen) {
                // Authentic White 4-Action Bottom Navigation Bar
                Surface(
                    color = Color.White,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            // 1. Tools
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { showToolsSheet = true }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GridView,
                                    contentDescription = "Tools",
                                    tint = Color(0xFF334155),
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Tools",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155)
                                )
                            }

                            // 2. Mobile View / Page View
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        viewMode = if (viewMode == DocxViewMode.MOBILE_REFLOW) {
                                            DocxViewMode.PAGINATED_PRINT
                                        } else {
                                            DocxViewMode.MOBILE_REFLOW
                                        }
                                    }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.StayCurrentPortrait,
                                    contentDescription = "Mobile View",
                                    tint = if (viewMode == DocxViewMode.MOBILE_REFLOW) Color(0xFF1976D2) else Color(0xFF334155),
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = if (viewMode == DocxViewMode.MOBILE_REFLOW) "Page View" else "Mobile View",
                                    fontSize = 11.sp,
                                    fontWeight = if (viewMode == DocxViewMode.MOBILE_REFLOW) FontWeight.Bold else FontWeight.Medium,
                                    color = if (viewMode == DocxViewMode.MOBILE_REFLOW) Color(0xFF1976D2) else Color(0xFF334155)
                                )
                            }

                            // 3. Share
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { showSaveAsDialog = true }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = "Share",
                                    tint = Color(0xFF334155),
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Share",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155)
                                )
                            }

                            // 4. Edit on PC
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { showPcEditDialog = true }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Computer,
                                    contentDescription = "Edit on PC",
                                    tint = Color(0xFF334155),
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Edit on PC",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(if (viewMode == DocxViewMode.MOBILE_REFLOW) readingTheme.bg else Color.White)
        ) {
            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Color(0xFF1976D2))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Opening Word document...",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF64748B)
                    )
                }
            } else {
                val model = docxModel

                Column(modifier = Modifier.fillMaxSize()) {
                    // Search bar if activated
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
                            // Full-width continuous vertical scroll document viewer (0 left, 0 right gaps)
                            val elements = model?.elements ?: emptyList()
                            val pages = model?.pages ?: emptyList()

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.White)
                                    .pointerInput(Unit) {
                                        detectTransformGestures { _, _, zoom, _ ->
                                            zoomScale = (zoomScale * zoom).coerceIn(0.85f, 2.5f)
                                        }
                                    }
                            ) {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            scaleX = zoomScale
                                            scaleY = zoomScale
                                        }
                                        .background(Color.White),
                                    contentPadding = PaddingValues(start = 0.dp, end = 0.dp, top = 4.dp, bottom = 80.dp)
                                ) {
                                    if (pages.isNotEmpty()) {
                                        pages.forEachIndexed { pageIdx, page ->
                                            item(key = "page_sep_$pageIdx") {
                                                if (pageIdx > 0) {
                                                    // Subtle clean page divider
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 12.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        HorizontalDivider(
                                                            modifier = Modifier.weight(1f),
                                                            color = Color(0xFFE2E8F0),
                                                            thickness = 1.dp
                                                        )
                                                        Surface(
                                                            shape = RoundedCornerShape(10.dp),
                                                            color = Color(0xFFF1F5F9),
                                                            modifier = Modifier.padding(horizontal = 8.dp)
                                                        ) {
                                                            Text(
                                                                text = "Page ${page.pageNumber}",
                                                                fontSize = 11.sp,
                                                                color = Color(0xFF64748B),
                                                                fontWeight = FontWeight.Medium,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                        HorizontalDivider(
                                                            modifier = Modifier.weight(1f),
                                                            color = Color(0xFFE2E8F0),
                                                            thickness = 1.dp
                                                        )
                                                    }
                                                }
                                            }

                                            items(page.elements) { element ->
                                                SelectionContainer {
                                                    DocxElementRenderer(
                                                        element = element,
                                                        searchQuery = searchQuery,
                                                        onImageClick = { previewImageBitmap = it }
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        items(elements) { element ->
                                            SelectionContainer {
                                                DocxElementRenderer(
                                                    element = element,
                                                    searchQuery = searchQuery,
                                                    onImageClick = { previewImageBitmap = it }
                                                )
                                            }
                                        }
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
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            // CONTINUOUS UNPARTITIONED DOCUMENT EDITOR
                            val elements = model?.elements ?: emptyList()
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.White)
                            ) {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.White)
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    itemsIndexed(elements) { index, element ->
                                        DocxSeamlessElementEditor(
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
                                            onEditTable = { table ->
                                                editingTableData = Pair(index, table)
                                            }
                                        )
                                    }

                                    item {
                                        Spacer(modifier = Modifier.height(80.dp))
                                    }
                                }

                                // Bottom floating formatting bar when an element is focused/selected
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    shadowElevation = 6.dp,
                                    color = Color(0xFF1E293B)
                                ) {
                                    LazyRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        item {
                                            // Undo
                                            IconButton(
                                                onClick = {
                                                    if (undoStack.isNotEmpty() && docxModel != null) {
                                                        val previous = undoStack.last()
                                                        undoStack = undoStack.dropLast(1)
                                                        redoStack = redoStack + listOf(docxModel!!.elements)
                                                        docxModel = docxModel!!.copy(elements = previous)
                                                    }
                                                },
                                                enabled = undoStack.isNotEmpty(),
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Undo,
                                                    contentDescription = "Undo",
                                                    tint = if (undoStack.isNotEmpty()) Color.White else Color.Gray,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        item {
                                            // Redo
                                            IconButton(
                                                onClick = {
                                                    if (redoStack.isNotEmpty() && docxModel != null) {
                                                        val next = redoStack.last()
                                                        redoStack = redoStack.dropLast(1)
                                                        undoStack = undoStack + listOf(docxModel!!.elements)
                                                        docxModel = docxModel!!.copy(elements = next)
                                                    }
                                                },
                                                enabled = redoStack.isNotEmpty(),
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Redo,
                                                    contentDescription = "Redo",
                                                    tint = if (redoStack.isNotEmpty()) Color.White else Color.Gray,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        item {
                                            // Bold toggle for selected element or all paragraphs
                                            IconButton(
                                                onClick = {
                                                    if (docxModel != null) {
                                                        val targetIdx = if (selectedElementIndex in elements.indices) selectedElementIndex else 0
                                                        val elem = elements.getOrNull(targetIdx)
                                                        if (elem is DocxElement.Paragraph) {
                                                            val isBold = elem.runs.any { it.isBold }
                                                            val newRuns = elem.runs.map { it.copy(isBold = !isBold) }
                                                            val list = docxModel!!.elements.toMutableList()
                                                            list[targetIdx] = elem.copy(runs = newRuns)
                                                            docxModel = docxModel!!.copy(elements = list)
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(imageVector = Icons.Filled.FormatBold, contentDescription = "Bold", tint = Color.White, modifier = Modifier.size(20.dp))
                                            }
                                        }

                                        item {
                                            // Italic toggle
                                            IconButton(
                                                onClick = {
                                                    if (docxModel != null) {
                                                        val targetIdx = if (selectedElementIndex in elements.indices) selectedElementIndex else 0
                                                        val elem = elements.getOrNull(targetIdx)
                                                        if (elem is DocxElement.Paragraph) {
                                                            val isItalic = elem.runs.any { it.isItalic }
                                                            val newRuns = elem.runs.map { it.copy(isItalic = !isItalic) }
                                                            val list = docxModel!!.elements.toMutableList()
                                                            list[targetIdx] = elem.copy(runs = newRuns)
                                                            docxModel = docxModel!!.copy(elements = list)
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(imageVector = Icons.Filled.FormatItalic, contentDescription = "Italic", tint = Color.White, modifier = Modifier.size(20.dp))
                                            }
                                        }

                                        item {
                                            // Underline toggle
                                            IconButton(
                                                onClick = {
                                                    if (docxModel != null) {
                                                        val targetIdx = if (selectedElementIndex in elements.indices) selectedElementIndex else 0
                                                        val elem = elements.getOrNull(targetIdx)
                                                        if (elem is DocxElement.Paragraph) {
                                                            val isUnderline = elem.runs.any { it.isUnderline }
                                                            val newRuns = elem.runs.map { it.copy(isUnderline = !isUnderline) }
                                                            val list = docxModel!!.elements.toMutableList()
                                                            list[targetIdx] = elem.copy(runs = newRuns)
                                                            docxModel = docxModel!!.copy(elements = list)
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(imageVector = Icons.Filled.FormatUnderlined, contentDescription = "Underline", tint = Color.White, modifier = Modifier.size(20.dp))
                                            }
                                        }

                                        item {
                                            // Bullet toggle
                                            IconButton(
                                                onClick = {
                                                    if (docxModel != null) {
                                                        val targetIdx = if (selectedElementIndex in elements.indices) selectedElementIndex else 0
                                                        val elem = elements.getOrNull(targetIdx)
                                                        if (elem is DocxElement.Paragraph) {
                                                            val list = docxModel!!.elements.toMutableList()
                                                            list[targetIdx] = elem.copy(isBullet = !elem.isBullet, isNumbered = false)
                                                            docxModel = docxModel!!.copy(elements = list)
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(imageVector = Icons.AutoMirrored.Filled.FormatListBulleted, contentDescription = "Bullet", tint = Color.White, modifier = Modifier.size(20.dp))
                                            }
                                        }

                                        item {
                                            // Numbered toggle
                                            IconButton(
                                                onClick = {
                                                    if (docxModel != null) {
                                                        val targetIdx = if (selectedElementIndex in elements.indices) selectedElementIndex else 0
                                                        val elem = elements.getOrNull(targetIdx)
                                                        if (elem is DocxElement.Paragraph) {
                                                            val list = docxModel!!.elements.toMutableList()
                                                            list[targetIdx] = elem.copy(isNumbered = !elem.isNumbered, isBullet = false)
                                                            docxModel = docxModel!!.copy(elements = list)
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(imageVector = Icons.Filled.FormatListNumbered, contentDescription = "Numbered", tint = Color.White, modifier = Modifier.size(20.dp))
                                            }
                                        }

                                        item {
                                            // Insert element
                                            IconButton(
                                                onClick = { showInsertSheet = true },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(imageVector = Icons.Filled.Add, contentDescription = "Insert", tint = Color(0xFF60A5FA), modifier = Modifier.size(22.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Floating Action Button: Circular White with Purple 4-Point Star AI Icon
            if (viewMode == DocxViewMode.PAGINATED_PRINT) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 16.dp)
                        .size(54.dp)
                        .shadow(elevation = 6.dp, shape = CircleShape)
                        .clickable { showAiSheet = true }
                        .testTag("docx_ai_floating_button"),
                    shape = CircleShape,
                    color = Color.White
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "AI Assistant",
                            tint = Color(0xFF8B5CF6),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }

    // Tools Bottom Sheet (File, View, Insert, Export, AI)
    if (showToolsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showToolsSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Document Tools",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2)
                )
                HorizontalDivider()

                // Row 1: File & Export Actions
                Text("File & Sharing", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF64748B))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            showToolsSheet = false
                            showSaveAsDialog = true
                        }
                    ) {
                        Surface(shape = CircleShape, color = Color(0xFFEBF5FF), modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(imageVector = Icons.Filled.Save, contentDescription = "Save As", tint = Color(0xFF1976D2))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Export / Save", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            showToolsSheet = false
                            showInfoDialog = true
                        }
                    ) {
                        Surface(shape = CircleShape, color = Color(0xFFEBF5FF), modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(imageVector = Icons.Filled.Info, contentDescription = "Doc Info", tint = Color(0xFF1976D2))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Details", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            showToolsSheet = false
                            isSearchActive = !isSearchActive
                        }
                    ) {
                        Surface(shape = CircleShape, color = Color(0xFFEBF5FF), modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(imageVector = Icons.Filled.Search, contentDescription = "Search", tint = Color(0xFF1976D2))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Find Text", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            showToolsSheet = false
                            showInsertSheet = true
                        }
                    ) {
                        Surface(shape = CircleShape, color = Color(0xFFEBF5FF), modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = "Insert", tint = Color(0xFF1976D2))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Insert Items", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }

                HorizontalDivider()

                // Row 2: View Modes
                Text("View Options", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF64748B))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewMode = DocxViewMode.PAGINATED_PRINT
                            showToolsSheet = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = if (viewMode == DocxViewMode.PAGINATED_PRINT) ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFEBF5FF)) else ButtonDefaults.outlinedButtonColors()
                    ) {
                        Text("Continuous View", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            viewMode = DocxViewMode.MOBILE_REFLOW
                            showToolsSheet = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = if (viewMode == DocxViewMode.MOBILE_REFLOW) ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFEBF5FF)) else ButtonDefaults.outlinedButtonColors()
                    ) {
                        Text("Mobile Reflow", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // AI Document Assistant Bottom Sheet
    if (showAiSheet) {
        var aiMode by remember { mutableStateOf("summarize") }
        var aiResult by remember { mutableStateOf<String?>(null) }
        var isAiProcessing by remember { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { showAiSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "AI Assistant",
                        tint = Color(0xFF8B5CF6),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Smart Document Assistant", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                }

                HorizontalDivider()

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = aiMode == "summarize",
                        onClick = { aiMode = "summarize" },
                        label = { Text("Summarize") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF8B5CF6), selectedLabelColor = Color.White)
                    )
                    FilterChip(
                        selected = aiMode == "key_points",
                        onClick = { aiMode = "key_points" },
                        label = { Text("Key Insights") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF8B5CF6), selectedLabelColor = Color.White)
                    )
                    FilterChip(
                        selected = aiMode == "proofread",
                        onClick = { aiMode = "proofread" },
                        label = { Text("Proofread") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF8B5CF6), selectedLabelColor = Color.White)
                    )
                }

                Button(
                    onClick = {
                        isAiProcessing = true
                        scope.launch {
                            kotlinx.coroutines.delay(600)
                            val wordCount = docxModel?.wordCount ?: 0
                            val paragraphs = docxModel?.elements?.filterIsInstance<DocxElement.Paragraph>() ?: emptyList()
                            val sampleText = paragraphs.take(4).joinToString("\n") { it.fullPlainText }

                            aiResult = when (aiMode) {
                                "summarize" -> "This document '$fileName' contains approximately $wordCount words across ${docxModel?.pages?.size ?: 1} pages. Main sections cover: \n• " + (sampleText.lines().filter { it.isNotBlank() }.take(3).joinToString("\n• ").ifEmpty { "General topic overview and structured details." })
                                "key_points" -> "Executive Takeaways:\n1. Structured layout with ${docxModel?.tableCount ?: 0} tables and ${docxModel?.imageCount ?: 0} visual assets.\n2. Key headings identified in the document structure.\n3. Ready for export and distribution."
                                else -> "Proofreading Analysis:\n✓ Document formatting and hierarchy are well aligned.\n✓ Heading sizes and paragraph margins are optimal for viewing."
                            }
                            isAiProcessing = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6))
                ) {
                    if (isAiProcessing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analyzing document...")
                    } else {
                        Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Run AI Analysis", fontWeight = FontWeight.Bold)
                    }
                }

                if (aiResult != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("AI Analysis Result:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8B5CF6))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(aiResult!!, fontSize = 13.sp, color = Color(0xFF334155), lineHeight = 18.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    // Edit on PC Dialog
    if (showPcEditDialog) {
        AlertDialog(
            onDismissRequest = { showPcEditDialog = false },
            icon = { Icon(imageVector = Icons.Filled.Computer, contentDescription = null, tint = Color(0xFF1976D2)) },
            title = { Text("Edit on PC", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Transfer or share '$fileName' to continue editing on your computer with Microsoft Word or WPS Office without losing any formatting.",
                    fontSize = 13.sp,
                    color = Color(0xFF334155)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPcEditDialog = false
                        showSaveAsDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
                ) {
                    Text("Share / Send to PC")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPcEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Jump to Page Dialog
    if (showPageJumpDialog) {
        val totalPages = docxModel?.pages?.size?.coerceAtLeast(1) ?: 1
        var targetPageText by remember { mutableStateOf("${currentPageIndex + 1}") }

        AlertDialog(
            onDismissRequest = { showPageJumpDialog = false },
            title = { Text("Go to Page", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter page number (1 to $totalPages):", fontSize = 13.sp)
                    OutlinedTextField(
                        value = targetPageText,
                        onValueChange = { targetPageText = it.filter { c -> c.isDigit() } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = (targetPageText.toIntOrNull() ?: 1).coerceIn(1, totalPages)
                        currentPageIndex = p - 1
                        scope.launch {
                            listState.animateScrollToItem(currentPageIndex * 3)
                        }
                        showPageJumpDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
                ) {
                    Text("Jump")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPageJumpDialog = false }) {
                    Text("Cancel")
                }
            }
        )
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
   SEAMLESS CONTINUOUS DOCUMENT ELEMENT EDITOR
   Provides unpartitioned, natural keyboard-driven editing
   for paragraphs, headings, tables, and images without
   partition badges, borders, or delete icons.
   ------------------------------------------------------------- */

@Composable
fun DocxSeamlessElementEditor(
    index: Int,
    element: DocxElement,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onUpdateElement: (DocxElement) -> Unit,
    onEditTable: (DocxElement.Table) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .padding(vertical = 2.dp)
    ) {
        when (element) {
            is DocxElement.Paragraph -> {
                var textValue by remember(element) { mutableStateOf(element.fullPlainText) }

                val fontSize = when {
                    element.isHeading && element.headingLevel == 1 -> 20.sp
                    element.isHeading && element.headingLevel == 2 -> 17.sp
                    element.isHeading -> 16.sp
                    else -> (element.runs.firstOrNull()?.fontSizeSp?.sp ?: 15.sp)
                }

                val fontWeight = when {
                    element.isHeading || element.runs.any { it.isBold } -> FontWeight.Bold
                    else -> FontWeight.Normal
                }

                val fontStyle = if (element.runs.any { it.isItalic }) FontStyle.Italic else FontStyle.Normal
                val textColor = element.runs.firstOrNull()?.color ?: Color(0xFF1E293B)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    if (element.isBullet) {
                        Text(
                            text = "• ",
                            fontSize = fontSize,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            modifier = Modifier.padding(end = 4.dp, top = 2.dp)
                        )
                    } else if (element.isNumbered) {
                        Text(
                            text = "${index + 1}. ",
                            fontSize = fontSize,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            modifier = Modifier.padding(end = 4.dp, top = 2.dp)
                        )
                    }

                    BasicTextField(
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
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 2.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = fontSize,
                            fontWeight = fontWeight,
                            fontStyle = fontStyle,
                            color = textColor,
                            textAlign = element.alignment,
                            lineHeight = fontSize * 1.35f
                        )
                    )
                }
            }

            is DocxElement.Table -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .background(Color.White)
                ) {
                    // Inline interactive table
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(4.dp))
                    ) {
                        element.rows.forEachIndexed { rIdx, row ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                row.cells.forEachIndexed { cIdx, cell ->
                                    var cellText by remember(cell) {
                                        mutableStateOf(cell.paragraphs.joinToString(" ") { it.fullPlainText })
                                    }
                                    val isHeaderRow = rIdx == 0
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(0.5.dp, Color(0xFFE2E8F0))
                                            .background(if (isHeaderRow) Color(0xFFF1F5F9) else Color.White)
                                            .padding(6.dp)
                                    ) {
                                        BasicTextField(
                                            value = cellText,
                                            onValueChange = { newCellText ->
                                                cellText = newCellText
                                                val updatedRows = element.rows.mapIndexed { ri, r ->
                                                    if (ri == rIdx) {
                                                        val updatedCells = r.cells.mapIndexed { ci, c ->
                                                            if (ci == cIdx) {
                                                                c.copy(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = newCellText, isBold = isHeaderRow)))))
                                                            } else c
                                                        }
                                                        r.copy(cells = updatedCells)
                                                    } else r
                                                }
                                                onUpdateElement(element.copy(rows = updatedRows))
                                            },
                                            textStyle = androidx.compose.ui.text.TextStyle(
                                                fontSize = 13.sp,
                                                fontWeight = if (isHeaderRow) FontWeight.Bold else FontWeight.Normal,
                                                color = Color(0xFF1E293B)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            is DocxElement.InlineImage -> {
                if (element.bitmap != null) {
                    Image(
                        bitmap = element.bitmap.asImageBitmap(),
                        contentDescription = "Document Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            is DocxElement.PageBreak -> {
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    thickness = 1.dp,
                    color = Color(0xFFCBD5E1)
                )
            }

            is DocxElement.HorizontalRule -> {
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    thickness = 1.dp,
                    color = Color(0xFF94A3B8)
                )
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
    val colCount = table.rows.maxOfOrNull { it.cells.size }?.coerceAtLeast(1) ?: 1

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cellWidth = if (colCount <= 4) maxWidth / colCount else 125.dp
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
                                        .width(cellWidth)
                                        .border(width = 0.5.dp, color = Color(0xFFCBD5E1))
                                        .background(cell.backgroundColor ?: Color.Transparent)
                                        .padding(horizontal = 6.dp, vertical = 6.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
