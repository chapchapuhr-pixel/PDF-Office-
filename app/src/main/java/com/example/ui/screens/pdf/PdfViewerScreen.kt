package com.example.ui.screens.pdf

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Highlight
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.DocuProDatabase
import com.example.data.engine.PdfDocumentEngine
import com.example.data.model.AnnotationType
import com.example.data.model.PdfAnnotation
import com.example.data.repository.DocumentRepository
import com.example.ui.theme.ColorPdfRed
import com.example.ui.theme.PrimaryBlue600
import com.example.ui.theme.StarGold
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

import android.widget.Toast
import androidx.compose.material.icons.filled.Save
import com.example.data.model.DocumentFileType
import com.example.data.model.DocumentItem
import com.example.ui.components.SaveAsDialog
import com.example.ads.NativeDocumentAdCard
import java.io.File
import java.io.FileOutputStream

enum class PdfViewingMode {
    FIT_PAGE,
    CONTINUOUS_SCROLL
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(
    documentUri: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pdfEngine = remember { PdfDocumentEngine() }
    val db = remember { DocuProDatabase.getDatabase(context) }
    val repository = remember { DocumentRepository(context, db.documentDao(), db.annotationDao(), db.scanDao()) }

    var pdfFileName by remember {
        mutableStateOf(Uri.parse(documentUri).lastPathSegment?.substringAfterLast('/') ?: "Document.pdf")
    }
    var showSaveAsDialog by remember { mutableStateOf(false) }
    var pageCount by remember { mutableIntStateOf(1) }
    var pageBitmaps by remember { mutableStateOf<Map<Int, Bitmap>>(emptyMap()) }
    var isAnnotationMode by remember { mutableStateOf(false) }
    var selectedTool by remember { mutableStateOf(AnnotationType.PEN) }
    var activeColorHex by remember { mutableStateOf("#EF4444") }
    var strokeWidth by remember { mutableFloatStateOf(6f) }

    // Fit Page vs Continuous Scroll mode - Default is strictly FIT_PAGE per requirements
    var viewingMode by remember { mutableStateOf(PdfViewingMode.FIT_PAGE) }

    // Multi-touch two-finger pinch-to-zoom state
    var scale by remember { mutableFloatStateOf(1.0f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    // WPS style: controls overlay visibility (tap canvas to toggle bar visibility)
    var showOverlayControls by remember { mutableStateOf(true) }
    var isBookmarked by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }

    // Jump to page dialog
    var showJumpToPageDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { pageCount.coerceAtLeast(1) })
    val uri = remember(documentUri) { Uri.parse(documentUri) }

    var localAnnotations by remember { mutableStateOf<List<PdfAnnotation>>(emptyList()) }

    val density = androidx.compose.ui.platform.LocalDensity.current.density

    LaunchedEffect(documentUri) {
        val result = pdfEngine.parseDocument(context, uri)
        if (result is com.example.data.model.DocumentResult.Success) {
            pageCount = result.data.pageCount
        }

        val annotationsFlow = repository.getAnnotationsForDocument(documentUri)
        localAnnotations = annotationsFlow.first()

        val map = mutableMapOf<Int, Bitmap>()
        for (i in 0 until pageCount.coerceAtMost(25)) {
            val bmp = pdfEngine.renderPageBitmap(context, uri, i, targetWidth = 1400)
            if (bmp != null) map[i] = bmp
        }
        pageBitmaps = map
    }

    if (showSaveAsDialog) {
        SaveAsDialog(
            initialName = pdfFileName,
            onDismiss = { showSaveAsDialog = false },
            onSave = { newName ->
                showSaveAsDialog = false
                scope.launch {
                    try {
                        val docsDir = File(context.filesDir, "documents").apply { if (!exists()) mkdirs() }
                        val targetFile = File(docsDir, newName)
                        val targetUri = Uri.fromFile(targetFile)

                        // Copy PDF bytes from input stream to target file
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(targetFile).use { output ->
                                input.copyTo(output)
                            }
                        }

                        pdfFileName = newName
                        val doc = DocumentItem(
                            uriString = targetUri.toString(),
                            displayName = newName,
                            extension = "pdf",
                            fileType = DocumentFileType.PDF,
                            sizeBytes = targetFile.length().coerceAtLeast(100L),
                            dateModified = System.currentTimeMillis(),
                            filePath = targetFile.absolutePath,
                            isRecent = true,
                            lastOpenedTime = System.currentTimeMillis()
                        )
                        repository.insertDocument(doc)
                        Toast.makeText(context, "Saved as '$newName'", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error saving PDF: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    if (showJumpToPageDialog) {
        var targetPageText by remember { mutableStateOf((pagerState.currentPage + 1).toString()) }
        AlertDialog(
            onDismissRequest = { showJumpToPageDialog = false },
            title = { Text("Jump to Page", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter page number (1 to $pageCount):", fontSize = 13.sp)
                    OutlinedTextField(
                        value = targetPageText,
                        onValueChange = { targetPageText = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = targetPageText.toIntOrNull()
                        if (p != null && p in 1..pageCount) {
                            scope.launch {
                                if (viewingMode == PdfViewingMode.FIT_PAGE) {
                                    pagerState.animateScrollToPage(p - 1)
                                } else {
                                    listState.animateScrollToItem(p - 1)
                                }
                            }
                        }
                        showJumpToPageDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPdfRed)
                ) {
                    Text("Go")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpToPageDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Full Screen Immersive Document View with Transparent Overlay Top Bar
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E293B))
    ) {
        // Document Canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { showOverlayControls = !showOverlayControls },
                        onDoubleTap = {
                            scale = if (scale > 1.2f) 1.0f else 1.8f
                            offsetX = 0f
                            offsetY = 0f
                        }
                    )
                }
                .pointerInput(Unit) {
                    // Two-finger touch gesture for multi-touch pinch-to-zoom and pan
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.8f, 4.0f)
                        if (scale > 1f) {
                            offsetX += pan.x
                            offsetY += pan.y
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    }
                }
                .testTag("pdf_viewer_fullscreen_container")
        ) {
            if (viewingMode == PdfViewingMode.FIT_PAGE) {
                // FIT PAGE MODE (Default): One complete page at a time with exact proportional scale
                androidx.compose.foundation.pager.HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        )
                ) { pageIdx ->
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                top = if (showOverlayControls) 64.dp else 12.dp,
                                bottom = if (showOverlayControls) 64.dp else 12.dp,
                                start = 8.dp,
                                end = 8.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = pageBitmaps[pageIdx]
                        if (bmp != null) {
                            val bmpW = bmp.width.toFloat()
                            val bmpH = bmp.height.toFloat()
                            // Calculate largest proportional scale: scale = min(availW / bmpW, availH / bmpH)
                            val availW = constraints.maxWidth.toFloat()
                            val availH = constraints.maxHeight.toFloat()
                            val fitScale = minOf(availW / bmpW, availH / bmpH) * 0.98f

                            val displayW = (bmpW * fitScale / density).dp
                            val displayH = (bmpH * fitScale / density).dp

                            Card(
                                modifier = Modifier
                                    .width(displayW)
                                    .height(displayH)
                                    .shadow(8.dp, RoundedCornerShape(2.dp)),
                                shape = RoundedCornerShape(2.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "PDF Page ${pageIdx + 1}",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                    )

                                    var currentPath by remember { mutableStateOf(Path()) }
                                    val activeColor = Color(android.graphics.Color.parseColor(activeColorHex))

                                    Canvas(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .pointerInput(isAnnotationMode) {
                                                if (isAnnotationMode) {
                                                    detectTransformGestures { _, pan, _, _ ->
                                                        if (currentPath.isEmpty) {
                                                            currentPath.moveTo(pan.x, pan.y)
                                                        } else {
                                                            currentPath.lineTo(pan.x + pan.x, pan.y + pan.y)
                                                        }
                                                    }
                                                }
                                            }
                                    ) {
                                        drawPath(
                                            path = currentPath,
                                            color = activeColor,
                                            style = Stroke(width = strokeWidth)
                                        )
                                    }
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = ColorPdfRed)
                            }
                        }
                    }
                }
            } else {
                // CONTINUOUS SCROLL MODE
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    contentPadding = PaddingValues(top = if (showOverlayControls) 64.dp else 0.dp, bottom = 80.dp)
                ) {
                    items(pageCount) { pageIdx ->
                        val bmp = pageBitmaps[pageIdx]
                        Card(
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(0.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            if (bmp != null) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "PDF Page ${pageIdx + 1}",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(500.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = ColorPdfRed)
                                }
                            }
                        }
                    }

                    // Native Ad placed only AFTER the last page of the document
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            NativeDocumentAdCard()
                        }
                    }
                }
            }
        }

        // Floating Transparent Top Bar Overlay
        AnimatedVisibility(
            visible = showOverlayControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.55f))
            ) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    title = {
                        if (isSearching) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search text in PDF...", color = Color.White.copy(alpha = 0.7f)) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            )
                        } else {
                            val activeP = if (viewingMode == PdfViewingMode.FIT_PAGE) pagerState.currentPage + 1 else listState.firstVisibleItemIndex + 1
                            Column {
                                Text(
                                    text = uri.lastPathSegment?.substringAfterLast('/') ?: "PDF Document",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Page $activeP of $pageCount • ${if (viewingMode == PdfViewingMode.FIT_PAGE) "Fit Page" else "Continuous"}",
                                    fontSize = 11.sp,
                                    color = ColorPdfRed
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    actions = {
                        // Fit Page / Scroll Mode Switcher
                        IconButton(onClick = {
                            viewingMode = if (viewingMode == PdfViewingMode.FIT_PAGE) PdfViewingMode.CONTINUOUS_SCROLL else PdfViewingMode.FIT_PAGE
                        }) {
                            Icon(
                                imageVector = if (viewingMode == PdfViewingMode.FIT_PAGE) Icons.Outlined.NoteAdd else Icons.Filled.Bookmark,
                                contentDescription = "Toggle Fit Page / Scroll",
                                tint = Color.White
                            )
                        }

                        IconButton(onClick = { showJumpToPageDialog = true }) {
                            Icon(imageVector = Icons.Filled.Search, contentDescription = "Jump to Page", tint = Color.White)
                        }

                        IconButton(onClick = { showSaveAsDialog = true }) {
                            Icon(imageVector = Icons.Filled.Save, contentDescription = "Save As", tint = ColorPdfRed)
                        }

                        IconButton(onClick = { isAnnotationMode = !isAnnotationMode }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Annotate",
                                tint = if (isAnnotationMode) ColorPdfRed else Color.White
                            )
                        }
                    }
                )
            }
        }

        // Floating Bottom Page Badge (when Fit Page mode active)
        if (showOverlayControls && viewingMode == PdfViewingMode.FIT_PAGE) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable { showJumpToPageDialog = true }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Page ${pagerState.currentPage + 1} of $pageCount (Fit Page)",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Floating Bottom Bar Overlay (when annotation mode is enabled)
        AnimatedVisibility(
            visible = showOverlayControls && isAnnotationMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedTool = AnnotationType.PEN }) {
                        Icon(
                            imageVector = Icons.Filled.Brush,
                            contentDescription = "Pen",
                            tint = if (selectedTool == AnnotationType.PEN) ColorPdfRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { selectedTool = AnnotationType.HIGHLIGHT }) {
                        Icon(
                            imageVector = Icons.Outlined.Highlight,
                            contentDescription = "Highlight",
                            tint = if (selectedTool == AnnotationType.HIGHLIGHT) StarGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { selectedTool = AnnotationType.STICKY_NOTE }) {
                        Icon(
                            imageVector = Icons.Outlined.NoteAdd,
                            contentDescription = "Note",
                            tint = if (selectedTool == AnnotationType.STICKY_NOTE) ColorPdfRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { selectedTool = AnnotationType.SHAPE_RECT }) {
                        Icon(
                            imageVector = Icons.Outlined.CropSquare,
                            contentDescription = "Shape",
                            tint = if (selectedTool == AnnotationType.SHAPE_RECT) ColorPdfRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("#EF4444", "#3B82F6", "#10B981", "#F59E0B").forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(hex)))
                                    .clickable { activeColorHex = hex }
                            )
                        }
                    }
                }
            }
        }
    }
}

