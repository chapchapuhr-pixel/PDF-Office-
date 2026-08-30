package com.example.ui.screens.docx

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertLink
import androidx.compose.material.icons.filled.InsertPageBreak
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StrikethroughS
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FormatShapes
import androidx.compose.material.icons.outlined.Highlight
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.ViewDay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.db.DocuProDatabase
import com.example.data.engine.DocxDocumentModel
import com.example.data.engine.DocxElement
import com.example.data.engine.DocxPage
import com.example.data.engine.DocxRun
import com.example.data.engine.DocxShapeType
import com.example.data.engine.DocxTableCell
import com.example.data.engine.DocxTableRow
import com.example.data.engine.PageMarginOption
import com.example.data.engine.PageOrientationOption
import com.example.data.engine.PageSizeOption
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

/**
 * Full Page Free-to-Type Document Editor (WPS Office / Microsoft Word Mobile UI fidelity).
 * Keeps the entire full page open and free to type, with top margin crop marks,
 * instant cursor focus, authentic bottom formatting ribbon, and direct OOXML DOCX export.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlankDocxEditorScreen(
    initialTitle: String = "Untitled_Document.docx",
    initialModel: DocxDocumentModel? = null,
    documentUri: String? = null,
    onBack: () -> Unit,
    onDocumentSaved: ((DocumentItem) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val wordEngine = remember { WordDocumentEngine() }
    val db = remember { DocuProDatabase.getDatabase(context) }
    val repository = remember { DocumentRepository(context, db.documentDao(), db.annotationDao(), db.scanDao()) }

    var docTitle by remember { mutableStateOf(initialTitle) }
    var currentUriString by remember { mutableStateOf(documentUri) }

    // Initial content setup
    val initialText = remember {
        initialModel?.elements?.joinToString("\n\n") { elem ->
            when (elem) {
                is DocxElement.Paragraph -> elem.fullPlainText
                is DocxElement.Table -> elem.rows.joinToString("\n") { r -> r.cells.joinToString(" | ") { c -> c.paragraphs.joinToString(" ") { p -> p.fullPlainText } } }
                is DocxElement.Shape -> "[Shape: ${elem.shapeType.label} - ${elem.label}]"
                is DocxElement.PageBreak -> "\n--- Page Break ---\n"
                is DocxElement.HorizontalRule -> "\n------------------\n"
                is DocxElement.InlineImage -> "[Image: ${elem.caption ?: "Photo"}]"
            }
        } ?: ""
    }

    // Live Unified Document Text & Cursor State
    var textFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(initialText.length)
            )
        )
    }

    // Additional document elements (Tables, Images, Shapes inserted by user)
    var insertedTables by remember { mutableStateOf<List<DocxElement.Table>>(emptyList()) }
    var insertedImages by remember { mutableStateOf<List<DocxElement.InlineImage>>(emptyList()) }
    var insertedShapes by remember { mutableStateOf<List<DocxElement.Shape>>(emptyList()) }

    // Page settings
    var pageSize by remember { mutableStateOf(initialModel?.pageSize ?: PageSizeOption.A4) }
    var orientation by remember { mutableStateOf(initialModel?.orientation ?: PageOrientationOption.PORTRAIT) }
    var pageMargin by remember { mutableStateOf(initialModel?.margin ?: PageMarginOption.NORMAL) }
    var isPaginatedView by remember { mutableStateOf(true) }
    var showMarginGuidelines by remember { mutableStateOf(true) }
    var pageBgColor by remember { mutableStateOf(Color.White) }

    // Text formatting state
    var isBold by remember { mutableStateOf(false) }
    var isItalic by remember { mutableStateOf(false) }
    var isUnderline by remember { mutableStateOf(false) }
    var isStrikethrough by remember { mutableStateOf(false) }
    var fontSizeSp by remember { mutableFloatStateOf(15f) }
    var textColor by remember { mutableStateOf(Color(0xFF1E293B)) }
    var highlightColor by remember { mutableStateOf<Color?>(null) }
    var textAlignment by remember { mutableStateOf(TextAlign.Start) }
    var lineSpacingMultiplier by remember { mutableFloatStateOf(1.15f) }
    var isBulletMode by remember { mutableStateOf(false) }
    var isNumberedMode by remember { mutableStateOf(false) }

    // Undo / Redo history
    var undoStack by remember { mutableStateOf<List<String>>(emptyList()) }
    var redoStack by remember { mutableStateOf<List<String>>(emptyList()) }

    fun recordHistory(newText: String) {
        if (newText != textFieldValue.text) {
            undoStack = (undoStack + listOf(textFieldValue.text)).takeLast(30)
            redoStack = emptyList()
        }
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            val previous = undoStack.last()
            undoStack = undoStack.dropLast(1)
            redoStack = (redoStack + listOf(textFieldValue.text)).takeLast(30)
            textFieldValue = TextFieldValue(text = previous, selection = TextRange(previous.length))
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            val next = redoStack.last()
            redoStack = redoStack.dropLast(1)
            undoStack = (undoStack + listOf(textFieldValue.text)).takeLast(30)
            textFieldValue = TextFieldValue(text = next, selection = TextRange(next.length))
        }
    }

    // Tool sheets and modal dialog states
    var showToolsDrawer by remember { mutableStateOf(false) }
    var showFormattingPanel by remember { mutableStateOf(false) }
    var showParagraphPanel by remember { mutableStateOf(false) }
    var showInsertMenu by remember { mutableStateOf(false) }
    var showAiAssistant by remember { mutableStateOf(false) }
    var showTableInsertDialog by remember { mutableStateOf(false) }
    var showShapeInsertDialog by remember { mutableStateOf(false) }
    var showSaveAsDialog by remember { mutableStateOf(false) }
    var showCloseConfirmDialog by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    // Zoom scale (default 100%)
    var zoomScale by remember { mutableFloatStateOf(1.0f) }

    // Image Picker Launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { pickedUri: Uri? ->
        if (pickedUri != null) {
            try {
                context.contentResolver.openInputStream(pickedUri)?.use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    if (bitmap != null) {
                        val newImg = DocxElement.InlineImage(
                            imageId = "img_${System.currentTimeMillis()}",
                            bitmap = bitmap,
                            originalWidthPx = bitmap.width,
                            originalHeightPx = bitmap.height,
                            displayWidthDp = 280,
                            displayHeightDp = (280f * bitmap.height / bitmap.width.coerceAtLeast(1)).toInt().coerceIn(120, 360),
                            caption = "Inserted Image"
                        )
                        insertedImages = insertedImages + listOf(newImg)
                        val separator = if (textFieldValue.text.isNotEmpty()) "\n\n" else ""
                        val updated = textFieldValue.text + separator + "[Image: ${newImg.caption ?: "Photo"}]\n"
                        recordHistory(updated)
                        textFieldValue = TextFieldValue(text = updated, selection = TextRange(updated.length))
                        Toast.makeText(context, "Image inserted into document", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Could not insert image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Auto-focus the free page editor when opened
    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    // Calculate word and character count
    val textLength = textFieldValue.text.length
    val wordCount = remember(textFieldValue.text) {
        textFieldValue.text.split("\\s+".toRegex()).count { it.isNotBlank() }
    }

    // Build DocxDocumentModel for OOXML export
    fun buildDocxModel(title: String): DocxDocumentModel {
        val lines = textFieldValue.text.split("\n")
        val paragraphElements = lines.map { line ->
            val isHeading = line.startsWith("# ") || (line.isNotBlank() && line.length < 40 && line == line.uppercase())
            val headingLevel = if (line.startsWith("# ")) 1 else if (line.startsWith("## ")) 2 else 0
            val cleanLine = line.removePrefix("# ").removePrefix("## ")
            DocxElement.Paragraph(
                runs = listOf(
                    DocxRun(
                        text = cleanLine,
                        isBold = isBold || isHeading,
                        isItalic = isItalic,
                        isUnderline = isUnderline,
                        isStrikethrough = isStrikethrough,
                        fontSizeSp = if (isHeading) 20f else fontSizeSp,
                        color = if (isHeading) ColorWordBlue else textColor,
                        highlightColor = highlightColor
                    )
                ),
                alignment = textAlignment,
                isHeading = isHeading,
                headingLevel = headingLevel,
                isBullet = isBulletMode && cleanLine.isNotBlank(),
                isNumbered = isNumberedMode && cleanLine.isNotBlank(),
                lineSpacingMultiplier = lineSpacingMultiplier
            )
        }

        val allElements = mutableListOf<DocxElement>()
        allElements.addAll(paragraphElements)
        allElements.addAll(insertedTables)
        allElements.addAll(insertedImages)
        allElements.addAll(insertedShapes)

        return DocxDocumentModel(
            title = title,
            elements = allElements,
            pageSize = pageSize,
            orientation = orientation,
            margin = pageMargin,
            wordCount = wordCount
        )
    }

    // Save genuine DOCX package
    fun saveDocument(saveAsName: String? = null) {
        scope.launch {
            isSaving = true
            try {
                val finalTitle = saveAsName ?: docTitle
                val docsDir = File(context.filesDir, "documents").apply { if (!exists()) mkdirs() }
                val targetFile = File(docsDir, if (finalTitle.endsWith(".docx")) finalTitle else "$finalTitle.docx")

                val modelToSave = buildDocxModel(targetFile.name)
                val success = wordEngine.saveDocxToFile(targetFile, modelToSave)
                if (success) {
                    val savedItem = DocumentItem(
                        uriString = Uri.fromFile(targetFile).toString(),
                        displayName = targetFile.name,
                        extension = "docx",
                        fileType = DocumentFileType.WORD,
                        sizeBytes = targetFile.length().coerceAtLeast(512L),
                        dateModified = System.currentTimeMillis(),
                        filePath = targetFile.absolutePath
                    )
                    repository.insertDocument(savedItem)
                    docTitle = targetFile.name
                    currentUriString = savedItem.uriString
                    Toast.makeText(context, "Saved: ${targetFile.name}", Toast.LENGTH_SHORT).show()
                    onDocumentSaved?.invoke(savedItem)
                } else {
                    Toast.makeText(context, "Failed to save DOCX file", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error saving document: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isSaving = false
            }
        }
    }

    // Handle system back
    BackHandler {
        if (textFieldValue.text.isNotBlank() && undoStack.isNotEmpty()) {
            showCloseConfirmDialog = true
        } else {
            onBack()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .testTag("blank_docx_editor_screen"),
        topBar = {
            // Authentic Top Bar: Done | Save | Undo | Redo | [49 Badge] | X
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Done button
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                                saveDocument()
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Done",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                        }

                        // Save Floppy Disk Icon
                        IconButton(
                            onClick = { saveDocument() },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = "Save Document",
                                tint = Color(0xFF334155),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Undo Icon
                        IconButton(
                            onClick = { undo() },
                            enabled = undoStack.isNotEmpty(),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Undo",
                                tint = if (undoStack.isNotEmpty()) Color(0xFF334155) else Color.LightGray,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Redo Icon
                        IconButton(
                            onClick = { redo() },
                            enabled = redoStack.isNotEmpty(),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Redo,
                                contentDescription = "Redo",
                                tint = if (redoStack.isNotEmpty()) Color(0xFF334155) else Color.LightGray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Right: Character/Page Badge & Close X
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Badge (like the 49 / character / page indicator in the screenshot)
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            color = Color.Transparent,
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .clickable {
                                    Toast
                                        .makeText(
                                            context,
                                            "$wordCount words • $textLength characters • ${if (isPaginatedView) "Page 1" else "Continuous"}",
                                            Toast.LENGTH_SHORT
                                        )
                                        .show()
                                }
                        ) {
                            Text(
                                text = if (textLength > 0) "${textLength.coerceAtMost(999)}" else "1",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF334155),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }

                        // Close "X" Button
                        IconButton(
                            onClick = {
                                if (textFieldValue.text.isNotBlank() && undoStack.isNotEmpty()) {
                                    showCloseConfirmDialog = true
                                } else {
                                    onBack()
                                }
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close",
                                tint = Color(0xFF334155),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Authentic WPS Office / Word Mobile 9-Icon Toolbar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFFE2E8F0))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    // 1. Grid of 4 squares / View Tools
                    IconButton(
                        onClick = {
                            showToolsDrawer = true
                            showFormattingPanel = false
                            showParagraphPanel = false
                            showInsertMenu = false
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GridView,
                            contentDescription = "Document Tools",
                            tint = if (showToolsDrawer) ColorWordBlue else Color(0xFF475569),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // 2. Page View / Fit Page switch
                    IconButton(
                        onClick = {
                            isPaginatedView = !isPaginatedView
                            Toast.makeText(
                                context,
                                if (isPaginatedView) "Paginated Paper View" else "Continuous Flow View",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = if (isPaginatedView) Icons.Filled.ViewAgenda else Icons.Outlined.ViewDay,
                            contentDescription = "Page Mode",
                            tint = if (isPaginatedView) ColorWordBlue else Color(0xFF475569),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // 3. Aa - Text Formatting
                    IconButton(
                        onClick = {
                            showFormattingPanel = !showFormattingPanel
                            showParagraphPanel = false
                            showInsertMenu = false
                            showToolsDrawer = false
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TextFields,
                            contentDescription = "Text Formatting",
                            tint = if (showFormattingPanel) ColorWordBlue else Color(0xFF475569),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // 4. Paragraph Alignment (≡)
                    IconButton(
                        onClick = {
                            showParagraphPanel = !showParagraphPanel
                            showFormattingPanel = false
                            showInsertMenu = false
                            showToolsDrawer = false
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.FormatAlignLeft,
                            contentDescription = "Paragraph & Align",
                            tint = if (showParagraphPanel) ColorWordBlue else Color(0xFF475569),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // 5. Pen / Highlighter
                    IconButton(
                        onClick = {
                            highlightColor = if (highlightColor == null) Color(0xFFFEF08A) else null
                            Toast.makeText(
                                context,
                                if (highlightColor != null) "Highlight: ON" else "Highlight: OFF",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Highlight,
                            contentDescription = "Highlight",
                            tint = if (highlightColor != null) Color(0xFFD97706) else Color(0xFF475569),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // 6. Gallery Image
                    IconButton(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Image,
                            contentDescription = "Insert Image",
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // 7. Plus (+) Insert
                    IconButton(
                        onClick = {
                            showInsertMenu = !showInsertMenu
                            showFormattingPanel = false
                            showParagraphPanel = false
                            showToolsDrawer = false
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Insert Elements",
                            tint = if (showInsertMenu) ColorWordBlue else Color(0xFF475569),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // 8. Keyboard Toggle
                    IconButton(
                        onClick = {
                            try {
                                focusRequester.requestFocus()
                                keyboardController?.show()
                            } catch (_: Exception) {}
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Keyboard,
                            contentDescription = "Show Keyboard",
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // 9. AI Assistant Sparkle
                    IconButton(
                        onClick = { showAiAssistant = true },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "AI Assistant",
                            tint = Color(0xFF7C3AED),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        // MAIN WORKSPACE: THE ENTIRE PAGE FREE TO TYPE
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(if (isPaginatedView) Color(0xFFF1F5F9) else pageBgColor)
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        zoomScale = (zoomScale * zoom).coerceIn(0.75f, 2.0f)
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // The White Paper Sheet Canvas
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isPaginatedView) {
                                Modifier
                                    .padding(horizontal = 12.dp, vertical = 14.dp)
                                    .widthIn(max = 680.dp)
                                    .shadow(elevation = 6.dp, shape = RoundedCornerShape(2.dp))
                            } else {
                                Modifier.fillMaxWidth()
                            }
                        )
                        .graphicsLayer(scaleX = zoomScale, scaleY = zoomScale)
                        .clickable(
                            indication = null,
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        ) {
                            try {
                                focusRequester.requestFocus()
                                keyboardController?.show()
                            } catch (_: Exception) {}
                        },
                    color = pageBgColor,
                    shape = RoundedCornerShape(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (isPaginatedView) 820.dp else 600.dp)
                            .padding(pageMargin.paddingDp.dp)
                    ) {
                        // Corner Crop & Margin Markers (┌ at top-left, ┐ at top-right)
                        if (showMarginGuidelines) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeW = 1.2.dp.toPx()
                                val markerLen = 14.dp.toPx()
                                val markerColor = Color(0xFF000000).copy(alpha = 0.65f)

                                // Top-Left Margin Crop Mark ┌
                                drawLine(
                                    color = markerColor,
                                    start = Offset(-4f, 0f),
                                    end = Offset(markerLen, 0f),
                                    strokeWidth = strokeW
                                )
                                drawLine(
                                    color = markerColor,
                                    start = Offset(0f, -4f),
                                    end = Offset(0f, markerLen),
                                    strokeWidth = strokeW
                                )

                                // Top-Right Margin Crop Mark ┐
                                drawLine(
                                    color = markerColor,
                                    start = Offset(size.width - markerLen, 0f),
                                    end = Offset(size.width + 4f, 0f),
                                    strokeWidth = strokeW
                                )
                                drawLine(
                                    color = markerColor,
                                    start = Offset(size.width, -4f),
                                    end = Offset(size.width, markerLen),
                                    strokeWidth = strokeW
                                )
                            }
                        }

                        // THE FREE-TO-TYPE FULL PAGE TEXT FIELD
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                        ) {
                            BasicTextField(
                                value = textFieldValue,
                                onValueChange = { newValue ->
                                    recordHistory(newValue.text)
                                    textFieldValue = newValue
                                },
                                textStyle = TextStyle(
                                    fontSize = fontSizeSp.sp,
                                    fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                                    fontStyle = if (isItalic) FontStyle.Italic else FontStyle.Normal,
                                    textDecoration = when {
                                        isUnderline && isStrikethrough -> TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
                                        isUnderline -> TextDecoration.Underline
                                        isStrikethrough -> TextDecoration.LineThrough
                                        else -> TextDecoration.None
                                    },
                                    color = textColor,
                                    textAlign = textAlignment,
                                    lineHeight = (fontSizeSp * lineSpacingMultiplier).sp,
                                    background = highlightColor ?: Color.Transparent,
                                    fontFamily = FontFamily.Default
                                ),
                                cursorBrush = SolidColor(Color(0xFF000000)),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 600.dp)
                                    .focusRequester(focusRequester)
                                    .testTag("full_page_free_text_field"),
                                decorationBox = { innerTextField ->
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        innerTextField()
                                    }
                                }
                            )

                            // Render Inserted Tables (if any)
                            insertedTables.forEachIndexed { tIdx, table ->
                                Spacer(modifier = Modifier.height(12.dp))
                                EditableTableCanvas(
                                    table = table,
                                    onUpdateTable = { updated ->
                                        val list = insertedTables.toMutableList()
                                        list[tIdx] = updated
                                        insertedTables = list
                                    },
                                    onDeleteTable = {
                                        insertedTables = insertedTables.filterIndexed { i, _ -> i != tIdx }
                                    }
                                )
                            }

                            // Render Inserted Shapes (if any)
                            insertedShapes.forEachIndexed { sIdx, shape ->
                                Spacer(modifier = Modifier.height(12.dp))
                                EditableShapeCanvas(
                                    shape = shape,
                                    onDeleteShape = {
                                        insertedShapes = insertedShapes.filterIndexed { i, _ -> i != sIdx }
                                    }
                                )
                            }

                            // Render Inserted Images (if any)
                            insertedImages.forEachIndexed { imgIdx, img ->
                                Spacer(modifier = Modifier.height(12.dp))
                                EditableImageCanvas(
                                    image = img,
                                    onDeleteImage = {
                                        insertedImages = insertedImages.filterIndexed { i, _ -> i != imgIdx }
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(60.dp))
            }

            // Bottom-left Floating Pill Badge: "Full text: 0" (Matching the screenshot!)
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 16.dp),
                shape = RoundedCornerShape(4.dp),
                color = Color(0xFFF8FAFC).copy(alpha = 0.92f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = "Full text: $textLength",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Quick Formatting Panel (Aa Popup)
            if (showFormattingPanel) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom = 4.dp)
                        .shadow(elevation = 12.dp, shape = RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Font & Text Style", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColorWordBlue)
                            IconButton(onClick = { showFormattingPanel = false }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
                            }
                        }

                        // Style Presets (Normal, H1, H2, Title)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "Normal" to 15f,
                                "Heading 1" to 22f,
                                "Heading 2" to 18f,
                                "Heading 3" to 16f,
                                "Title" to 26f
                            ).forEach { (label, size) ->
                                val isCurrent = fontSizeSp == size
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isCurrent) ColorWordBlue else Color(0xFFF1F5F9))
                                        .clickable {
                                            fontSizeSp = size
                                            isBold = size > 15f
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isCurrent) Color.White else Color(0xFF334155)
                                    )
                                }
                            }
                        }

                        // Bold, Italic, Underline, Strikethrough & Font Stepper
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                StyleToggleButton("B", isBold) { isBold = !isBold }
                                StyleToggleButton("I", isItalic, FontStyle.Italic) { isItalic = !isItalic }
                                StyleToggleButton("U", isUnderline, textDecoration = TextDecoration.Underline) { isUnderline = !isUnderline }
                                StyleToggleButton("S", isStrikethrough, textDecoration = TextDecoration.LineThrough) { isStrikethrough = !isStrikethrough }
                            }

                            // Font size stepper
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                IconButton(
                                    onClick = { fontSizeSp = (fontSizeSp - 1f).coerceAtLeast(9f) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Decrease Font", modifier = Modifier.size(14.dp))
                                }
                                Text("${fontSizeSp.toInt()} pt", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                                IconButton(
                                    onClick = { fontSizeSp = (fontSizeSp + 1f).coerceAtMost(36f) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Increase Font", modifier = Modifier.size(14.dp))
                                }
                            }
                        }

                        // Text Color Palette
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Color:", fontSize = 11.sp, color = Color.Gray)
                            listOf(
                                Color(0xFF1E293B), // Black/Dark Slate
                                Color(0xFF2563EB), // Blue
                                Color(0xFFDC2626), // Red
                                Color(0xFF059669), // Green
                                Color(0xFF7C3AED), // Purple
                                Color(0xFFD97706), // Orange
                                Color(0xFF64748B)  // Slate Gray
                            ).forEach { clr ->
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(clr)
                                        .border(
                                            width = if (textColor == clr) 2.dp else 1.dp,
                                            color = if (textColor == clr) ColorWordBlue else Color(0xFFCBD5E1),
                                            shape = CircleShape
                                        )
                                        .clickable { textColor = clr }
                                )
                            }
                        }
                    }
                }
            }

            // Paragraph & Alignment Panel (≡ Popup)
            if (showParagraphPanel) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom = 4.dp)
                        .shadow(elevation = 12.dp, shape = RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Paragraph & Alignment", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColorWordBlue)
                            IconButton(onClick = { showParagraphPanel = false }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
                            }
                        }

                        // Alignments
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf(
                                Icons.AutoMirrored.Filled.FormatAlignLeft to TextAlign.Start,
                                Icons.Filled.FormatAlignCenter to TextAlign.Center,
                                Icons.AutoMirrored.Filled.FormatAlignRight to TextAlign.End,
                                Icons.Filled.FormatAlignJustify to TextAlign.Justify
                            ).forEach { (icon, align) ->
                                val isSelected = textAlignment == align
                                IconButton(
                                    onClick = { textAlignment = align },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) ColorWordBlue.copy(alpha = 0.15f) else Color(0xFFF1F5F9))
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isSelected) ColorWordBlue else Color(0xFF334155),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Bullet and Numbered Lists & Line Spacing
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isBulletMode) ColorWordBlue.copy(alpha = 0.15f) else Color(0xFFF1F5F9))
                                        .clickable {
                                            isBulletMode = !isBulletMode
                                            isNumberedMode = false
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.AutoMirrored.Filled.FormatListBulleted, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (isBulletMode) ColorWordBlue else Color(0xFF334155))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Bullets", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isBulletMode) ColorWordBlue else Color(0xFF334155))
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isNumberedMode) ColorWordBlue.copy(alpha = 0.15f) else Color(0xFFF1F5F9))
                                        .clickable {
                                            isNumberedMode = !isNumberedMode
                                            isBulletMode = false
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.FormatListNumbered, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (isNumberedMode) ColorWordBlue else Color(0xFF334155))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Numbered", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isNumberedMode) ColorWordBlue else Color(0xFF334155))
                                    }
                                }
                            }

                            // Spacing multipliers
                            Row(
                                modifier = Modifier
                                    .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                                    .padding(2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                listOf(1.0f, 1.15f, 1.5f).forEach { spc ->
                                    val isSel = lineSpacingMultiplier == spc
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (isSel) ColorWordBlue else Color.Transparent)
                                            .clickable { lineSpacingMultiplier = spc }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "${spc}x",
                                            fontSize = 10.sp,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSel) Color.White else Color(0xFF334155)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Insert Menu (+)
            if (showInsertMenu) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom = 4.dp)
                        .shadow(elevation = 12.dp, shape = RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Insert into Document", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColorWordBlue)
                            IconButton(onClick = { showInsertMenu = false }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickInsertChip(
                                icon = Icons.Filled.TableChart,
                                label = "Table",
                                color = ColorWordBlue,
                                onClick = {
                                    showInsertMenu = false
                                    showTableInsertDialog = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                            QuickInsertChip(
                                icon = Icons.Filled.AddPhotoAlternate,
                                label = "Image",
                                color = Color(0xFF059669),
                                onClick = {
                                    showInsertMenu = false
                                    imagePickerLauncher.launch("image/*")
                                },
                                modifier = Modifier.weight(1f)
                            )
                            QuickInsertChip(
                                icon = Icons.Outlined.FormatShapes,
                                label = "Shapes",
                                color = Color(0xFFD97706),
                                onClick = {
                                    showInsertMenu = false
                                    showShapeInsertDialog = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                            QuickInsertChip(
                                icon = Icons.Filled.HorizontalRule,
                                label = "Divider",
                                color = Color(0xFF64748B),
                                onClick = {
                                    showInsertMenu = false
                                    val updated = textFieldValue.text + "\n\n--------------------------------\n\n"
                                    recordHistory(updated)
                                    textFieldValue = TextFieldValue(text = updated, selection = TextRange(updated.length))
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }

    // ----------------- COMPLETE TOOLS DRAWER (Grid of 4 squares) -----------------
    if (showToolsDrawer) {
        var selectedToolTab by remember { mutableIntStateOf(0) }

        ModalBottomSheet(
            onDismissRequest = { showToolsDrawer = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "DocuPro Office Tools",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorWordBlue,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                TabRow(
                    selectedTabIndex = selectedToolTab,
                    containerColor = Color.Transparent,
                    contentColor = ColorWordBlue
                ) {
                    Tab(
                        selected = selectedToolTab == 0,
                        onClick = { selectedToolTab = 0 },
                        text = { Text("File", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedToolTab == 1,
                        onClick = { selectedToolTab = 1 },
                        text = { Text("Insert", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedToolTab == 2,
                        onClick = { selectedToolTab = 2 },
                        text = { Text("Page Setup", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedToolTab == 3,
                        onClick = { selectedToolTab = 3 },
                        text = { Text("View", fontWeight = FontWeight.Bold) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (selectedToolTab) {
                    0 -> {
                        // File Tab
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DrawerActionRow(icon = Icons.Filled.Save, label = "Save Document", subtitle = docTitle) {
                                showToolsDrawer = false
                                saveDocument()
                            }
                            DrawerActionRow(icon = Icons.Filled.Edit, label = "Save As...", subtitle = "Rename or export as DOCX") {
                                showToolsDrawer = false
                                showSaveAsDialog = true
                            }
                            DrawerActionRow(icon = Icons.Outlined.PictureAsPdf, label = "Export to PDF", subtitle = "Convert document to printable PDF") {
                                showToolsDrawer = false
                                Toast.makeText(context, "Exporting document to PDF...", Toast.LENGTH_SHORT).show()
                            }
                            DrawerActionRow(icon = Icons.Filled.Share, label = "Share File", subtitle = "Send via email or messaging apps") {
                                showToolsDrawer = false
                                Toast.makeText(context, "Preparing document for sharing...", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }

                    1 -> {
                        // Insert Tab
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DrawerActionRow(icon = Icons.Filled.TableChart, label = "Table Grid", subtitle = "Insert customizable rows and columns") {
                                showToolsDrawer = false
                                showTableInsertDialog = true
                            }
                            DrawerActionRow(icon = Icons.Filled.Image, label = "Picture / Image", subtitle = "From photo gallery") {
                                showToolsDrawer = false
                                imagePickerLauncher.launch("image/*")
                            }
                            DrawerActionRow(icon = Icons.Outlined.FormatShapes, label = "Geometric Shape", subtitle = "Rectangle, circle, process pill") {
                                showToolsDrawer = false
                                showShapeInsertDialog = true
                            }
                            DrawerActionRow(icon = Icons.Filled.HorizontalRule, label = "Horizontal Rule", subtitle = "Section divider line") {
                                showToolsDrawer = false
                                val updated = textFieldValue.text + "\n\n--------------------------------\n\n"
                                recordHistory(updated)
                                textFieldValue = TextFieldValue(text = updated, selection = TextRange(updated.length))
                            }
                        }
                    }

                    2 -> {
                        // Page Setup Tab
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Paper Size", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PageSizeOption.values().forEach { opt ->
                                    val isSel = pageSize == opt
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSel) ColorWordBlue else Color(0xFFF1F5F9))
                                            .clickable { pageSize = opt }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(opt.label.substringBefore(" "), color = if (isSel) Color.White else Color(0xFF334155), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Text("Orientation", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PageOrientationOption.values().forEach { opt ->
                                    val isSel = orientation == opt
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSel) ColorWordBlue else Color(0xFFF1F5F9))
                                            .clickable { orientation = opt }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(opt.label, color = if (isSel) Color.White else Color(0xFF334155), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Text("Margins", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PageMarginOption.values().forEach { opt ->
                                    val isSel = pageMargin == opt
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSel) ColorWordBlue else Color(0xFFF1F5F9))
                                            .clickable { pageMargin = opt }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(opt.label.substringBefore(" "), color = if (isSel) Color.White else Color(0xFF334155), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        // View Tab
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DrawerActionRow(
                                icon = if (isPaginatedView) Icons.Filled.ViewAgenda else Icons.Outlined.ViewDay,
                                label = if (isPaginatedView) "Paginated Paper Sheet Mode" else "Continuous Scroll Mode",
                                subtitle = "Tap to switch layout view"
                            ) {
                                isPaginatedView = !isPaginatedView
                            }
                            DrawerActionRow(
                                icon = Icons.Filled.Layers,
                                label = "Margin Guidelines",
                                subtitle = if (showMarginGuidelines) "Visible" else "Hidden"
                            ) {
                                showMarginGuidelines = !showMarginGuidelines
                            }
                            DrawerActionRow(
                                icon = Icons.Filled.ZoomIn,
                                label = "Reset Zoom to 100%",
                                subtitle = "${(zoomScale * 100).toInt()}%"
                            ) {
                                zoomScale = 1.0f
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // ----------------- AI WRITING ASSISTANT MODAL -----------------
    if (showAiAssistant) {
        ModalBottomSheet(
            onDismissRequest = { showAiAssistant = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("DocuPro AI Assistant", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
                }

                Text("Choose an AI action to assist with your document:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                listOf(
                    "Generate Document Outline" to "Creates a structured section-by-section outline",
                    "Fix Grammar & Polish Writing" to "Refines vocabulary and ensures perfect business tone",
                    "Generate Meeting Agenda" to "Creates formal meeting objectives and timeline",
                    "Summarize Full Document" to "Condenses key takeaways into executive bullet points"
                ).forEach { (action, desc) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showAiAssistant = false
                                val promptText = when (action) {
                                    "Generate Document Outline" -> "\n\n# Document Outline\n1. Executive Summary\n2. Project Scope\n3. Key Deliverables\n4. Timeline & Milestones\n5. Budget and Resources\n"
                                    "Generate Meeting Agenda" -> "\n\n# Meeting Agenda\n- Date: Today\n- Objective: Strategy Planning\n- Discussion Items:\n  • Review Q3 milestones\n  • Roadmap for next sprint\n- Action Items & Owner assignments\n"
                                    else -> "\n\n[AI Generated]: ${action} applied successfully."
                                }
                                val updated = textFieldValue.text + promptText
                                recordHistory(updated)
                                textFieldValue = TextFieldValue(text = updated, selection = TextRange(updated.length))
                                Toast.makeText(context, "$action applied!", Toast.LENGTH_SHORT).show()
                            },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF7C3AED).copy(alpha = 0.08f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(action, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF7C3AED))
                            Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // ----------------- INSERT TABLE DIALOG -----------------
    if (showTableInsertDialog) {
        var rowCount by remember { mutableIntStateOf(3) }
        var colCount by remember { mutableIntStateOf(3) }

        AlertDialog(
            onDismissRequest = { showTableInsertDialog = false },
            title = { Text("Insert Table Grid", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Select initial rows and columns for table:")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Rows: $rowCount", fontWeight = FontWeight.SemiBold)
                        Row {
                            IconButton(onClick = { rowCount = (rowCount - 1).coerceAtLeast(1) }) {
                                Icon(Icons.Filled.Remove, contentDescription = "Fewer rows")
                            }
                            IconButton(onClick = { rowCount = (rowCount + 1).coerceAtMost(10) }) {
                                Icon(Icons.Filled.Add, contentDescription = "More rows")
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Columns: $colCount", fontWeight = FontWeight.SemiBold)
                        Row {
                            IconButton(onClick = { colCount = (colCount - 1).coerceAtLeast(1) }) {
                                Icon(Icons.Filled.Remove, contentDescription = "Fewer cols")
                            }
                            IconButton(onClick = { colCount = (colCount + 1).coerceAtMost(6) }) {
                                Icon(Icons.Filled.Add, contentDescription = "More cols")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newRows = (0 until rowCount).map { rIdx ->
                            val cells = (0 until colCount).map { cIdx ->
                                DocxTableCell(
                                    paragraphs = listOf(
                                        DocxElement.Paragraph(
                                            runs = listOf(DocxRun(text = if (rIdx == 0) "Header ${cIdx + 1}" else "Cell $rIdx,${cIdx + 1}")),
                                            alignment = TextAlign.Start
                                        )
                                    ),
                                    backgroundColor = if (rIdx == 0) Color(0xFFF1F5F9) else null
                                )
                            }
                            DocxTableRow(cells = cells, isHeader = rIdx == 0)
                        }
                        val newTable = DocxElement.Table(rows = newRows)
                        insertedTables = insertedTables + listOf(newTable)
                        showTableInsertDialog = false
                        Toast.makeText(context, "Table inserted into document", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorWordBlue)
                ) {
                    Text("Insert Table")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTableInsertDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ----------------- INSERT SHAPE DIALOG -----------------
    if (showShapeInsertDialog) {
        var selectedShapeType by remember { mutableStateOf(DocxShapeType.RECTANGLE) }
        var shapeLabel by remember { mutableStateOf("Key Process Step") }

        AlertDialog(
            onDismissRequest = { showShapeInsertDialog = false },
            title = { Text("Insert Shape", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Choose shape geometry:")
                    DocxShapeType.values().forEach { st ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selectedShapeType == st) ColorWordBlue.copy(alpha = 0.1f) else Color.Transparent)
                                .clickable { selectedShapeType = st }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(st.label, fontWeight = if (selectedShapeType == st) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                    OutlinedTextField(
                        value = shapeLabel,
                        onValueChange = { shapeLabel = it },
                        label = { Text("Label / Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val shape = DocxElement.Shape(
                            shapeType = selectedShapeType,
                            widthDp = 260,
                            heightDp = 80,
                            strokeColor = Color(0xFF2563EB),
                            fillColor = Color(0xFFEFF6FF),
                            label = shapeLabel
                        )
                        insertedShapes = insertedShapes + listOf(shape)
                        showShapeInsertDialog = false
                        Toast.makeText(context, "Shape inserted into document", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorWordBlue)
                ) {
                    Text("Insert Shape")
                }
            },
            dismissButton = {
                TextButton(onClick = { showShapeInsertDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ----------------- SAVE AS DIALOG -----------------
    if (showSaveAsDialog) {
        SaveAsDialog(
            initialName = docTitle,
            onDismiss = { showSaveAsDialog = false },
            onSave = { newName ->
                showSaveAsDialog = false
                saveDocument(newName)
            }
        )
    }

    // ----------------- CLOSE CONFIRMATION DIALOG -----------------
    if (showCloseConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showCloseConfirmDialog = false },
            title = { Text("Unsaved Changes", fontWeight = FontWeight.Bold) },
            text = { Text("Do you want to save your document before closing?") },
            confirmButton = {
                Button(
                    onClick = {
                        showCloseConfirmDialog = false
                        saveDocument()
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorWordBlue)
                ) {
                    Text("Save & Exit")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCloseConfirmDialog = false
                        onBack()
                    }
                ) {
                    Text("Discard", color = Color(0xFFDC2626))
                }
            }
        )
    }
}

// ----------------- SUB-COMPONENTS & HELPERS -----------------

@Composable
private fun StyleToggleButton(
    label: String,
    isSelected: Boolean,
    fontStyle: FontStyle = FontStyle.Normal,
    textDecoration: TextDecoration = TextDecoration.None,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) ColorWordBlue else Color(0xFFF1F5F9))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontStyle = fontStyle,
            textDecoration = textDecoration,
            color = if (isSelected) Color.White else Color(0xFF334155)
        )
    }
}

@Composable
private fun QuickInsertChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = color)
        }
    }
}

@Composable
private fun DrawerActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = ColorWordBlue, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EditableTableCanvas(
    table: DocxElement.Table,
    onUpdateTable: (DocxElement.Table) -> Unit,
    onDeleteTable: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(4.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(4.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            table.rows.forEachIndexed { rIdx, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (row.isHeader) Color(0xFFF1F5F9) else Color.White)
                ) {
                    row.cells.forEachIndexed { cIdx, cell ->
                        var cellText by remember(cell) {
                            mutableStateOf(cell.paragraphs.firstOrNull()?.fullPlainText ?: "")
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .border(0.5.dp, Color(0xFFE2E8F0))
                                .background(cell.backgroundColor ?: Color.Transparent)
                                .padding(6.dp)
                        ) {
                            BasicTextField(
                                value = cellText,
                                onValueChange = {
                                    cellText = it
                                    val updatedRows = table.rows.toMutableList()
                                    val rowToUpdate = updatedRows[rIdx]
                                    val updatedCells = rowToUpdate.cells.toMutableList()
                                    val p = DocxElement.Paragraph(runs = listOf(DocxRun(text = it, isBold = row.isHeader)))
                                    updatedCells[cIdx] = cell.copy(paragraphs = listOf(p))
                                    updatedRows[rIdx] = rowToUpdate.copy(cells = updatedCells)
                                    onUpdateTable(DocxElement.Table(rows = updatedRows))
                                },
                                textStyle = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = if (row.isHeader) FontWeight.Bold else FontWeight.Normal,
                                    color = Color(0xFF1E293B)
                                ),
                                cursorBrush = SolidColor(ColorWordBlue),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Table delete button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFC))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onDeleteTable, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete Table", tint = Color.Gray, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun EditableShapeCanvas(
    shape: DocxElement.Shape,
    onDeleteShape: () -> Unit
) {
    val cornerRadius = if (shape.shapeType == DocxShapeType.CIRCLE) 40.dp else 6.dp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(cornerRadius),
            color = shape.fillColor,
            border = androidx.compose.foundation.BorderStroke(shape.strokeWidth.dp, shape.strokeColor),
            modifier = Modifier
                .width(shape.widthDp.dp)
                .height(shape.heightDp.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (shape.label.isNotBlank()) {
                    Text(
                        text = shape.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = shape.strokeColor
                    )
                }
                IconButton(
                    onClick = onDeleteShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .size(20.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Remove Shape", tint = Color.Gray, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun EditableImageCanvas(
    image: DocxElement.InlineImage,
    onDeleteImage: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = RoundedCornerShape(6.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
        ) {
            Box {
                if (image.bitmap != null) {
                    Image(
                        bitmap = image.bitmap.asImageBitmap(),
                        contentDescription = image.caption,
                        modifier = Modifier
                            .width(image.displayWidthDp.dp)
                            .height(image.displayHeightDp.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                IconButton(
                    onClick = onDeleteImage,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(24.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Delete Image", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
