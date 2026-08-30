package com.example.ui.screens.docx

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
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
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertLink
import androidx.compose.material.icons.filled.InsertPageBreak
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StrikethroughS
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FormatShapes
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.ViewDay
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
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.testTag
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
 * Real Paginated Document Editor for New Blank Documents & DOCX Authoring.
 * Provides full Microsoft Word Mobile / WPS Office fidelity with paginated paper canvas,
 * live cursor typing, automatic multi-page flow, rich formatting, tables, images, shapes,
 * hyperlinks, page settings, and genuine OOXML DOCX export.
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
    val wordEngine = remember { WordDocumentEngine() }
    val db = remember { DocuProDatabase.getDatabase(context) }
    val repository = remember { DocumentRepository(context, db.documentDao(), db.annotationDao(), db.scanDao()) }

    var docTitle by remember { mutableStateOf(initialTitle) }
    var currentUriString by remember { mutableStateOf(documentUri) }

    // Document elements & layout configuration
    var elements by remember {
        mutableStateOf<List<DocxElement>>(
            initialModel?.elements?.ifEmpty { null } ?: listOf(
                DocxElement.Paragraph(
                    runs = listOf(DocxRun(text = "", fontSizeSp = 15f, color = Color(0xFF1E293B))),
                    alignment = TextAlign.Start,
                    lineSpacingMultiplier = 1.15f
                )
            )
        )
    }

    var pageSize by remember { mutableStateOf(initialModel?.pageSize ?: PageSizeOption.A4) }
    var orientation by remember { mutableStateOf(initialModel?.orientation ?: PageOrientationOption.PORTRAIT) }
    var pageMargin by remember { mutableStateOf(initialModel?.margin ?: PageMarginOption.NORMAL) }
    var headerText by remember { mutableStateOf(initialModel?.headerText ?: "") }
    var footerText by remember { mutableStateOf(initialModel?.footerText ?: "") }

    // Undo & Redo state stack
    var undoStack by remember { mutableStateOf<List<List<DocxElement>>>(emptyList()) }
    var redoStack by remember { mutableStateOf<List<List<DocxElement>>>(emptyList()) }

    fun pushHistory(newElements: List<DocxElement>) {
        undoStack = undoStack + listOf(elements)
        redoStack = emptyList()
        elements = newElements
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            val previous = undoStack.last()
            undoStack = undoStack.dropLast(1)
            redoStack = redoStack + listOf(elements)
            elements = previous
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            val next = redoStack.last()
            redoStack = redoStack.dropLast(1)
            undoStack = undoStack + listOf(elements)
            elements = next
        }
    }

    // Active selection & formatting tool state
    var activeElementIndex by remember { mutableIntStateOf(0) }
    var activeIsBold by remember { mutableStateOf(false) }
    var activeIsItalic by remember { mutableStateOf(false) }
    var activeIsUnderline by remember { mutableStateOf(false) }
    var activeIsStrike by remember { mutableStateOf(false) }
    var activeFontSizeSp by remember { mutableFloatStateOf(15f) }
    var activeTextColor by remember { mutableStateOf(Color(0xFF1E293B)) }
    var activeHighlightColor by remember { mutableStateOf<Color?>(null) }
    var activeAlignment by remember { mutableStateOf(TextAlign.Start) }
    var activeLineSpacing by remember { mutableFloatStateOf(1.15f) }

    // Modals and tool sheets
    var showInsertSheet by remember { mutableStateOf(false) }
    var showPageSettingsSheet by remember { mutableStateOf(false) }
    var showTableInsertDialog by remember { mutableStateOf(false) }
    var showShapeInsertDialog by remember { mutableStateOf(false) }
    var showLinkInsertDialog by remember { mutableStateOf(false) }
    var showColorPaletteDialog by remember { mutableStateOf(false) }
    var showHighlightPaletteDialog by remember { mutableStateOf(false) }
    var showSaveAsDialog by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    // Zoom level for document sheet (default 100%)
    var zoomScale by remember { mutableFloatStateOf(1.0f) }

    // Image Picker Launcher for inserting photos into document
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
                        val updated = elements.toMutableList()
                        val insertAt = (activeElementIndex + 1).coerceAtMost(updated.size)
                        updated.add(insertAt, newImg)
                        // Add an empty paragraph after image for continuation
                        updated.add(insertAt + 1, DocxElement.Paragraph(runs = listOf(DocxRun(text = ""))))
                        pushHistory(updated)
                        activeElementIndex = insertAt + 1
                        Toast.makeText(context, "Image inserted into document", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Could not insert image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Save genuine DOCX package
    fun saveDocument(saveAsName: String? = null) {
        scope.launch {
            isSaving = true
            try {
                val finalTitle = saveAsName ?: docTitle
                val docsDir = File(context.filesDir, "documents").apply { if (!exists()) mkdirs() }
                val targetFile = File(docsDir, if (finalTitle.endsWith(".docx")) finalTitle else "$finalTitle.docx")

                val modelToSave = DocxDocumentModel(
                    title = targetFile.name,
                    elements = elements,
                    pageSize = pageSize,
                    orientation = orientation,
                    margin = pageMargin,
                    headerText = headerText,
                    footerText = footerText,
                    wordCount = elements.filterIsInstance<DocxElement.Paragraph>().sumOf { it.fullPlainText.split("\\s+".toRegex()).count { w -> w.isNotBlank() } }
                )

                val success = wordEngine.saveDocxToFile(targetFile, modelToSave)
                if (success) {
                    val savedItem = DocumentItem(
                        uriString = Uri.fromFile(targetFile).toString(),
                        displayName = targetFile.name,
                        extension = "docx",
                        fileType = DocumentFileType.WORD,
                        sizeBytes = targetFile.length(),
                        dateModified = System.currentTimeMillis(),
                        filePath = targetFile.absolutePath
                    )
                    repository.insertDocument(savedItem)
                    docTitle = targetFile.name
                    currentUriString = savedItem.uriString
                    Toast.makeText(context, "Document saved: ${targetFile.name}", Toast.LENGTH_SHORT).show()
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

    // Dynamic pagination: Computes pages from elements based on page capacity
    val paginatedPages = remember(elements, pageSize, orientation, pageMargin) {
        computePages(elements, pageSize, orientation, pageMargin, headerText, footerText)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .testTag("blank_document_editor_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = docTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        Text(
                            text = "${pageSize.label.substringBefore(" ")} • ${orientation.label} • ${paginatedPages.size} Page${if (paginatedPages.size > 1) "s" else ""}",
                            fontSize = 11.sp,
                            color = ColorWordBlue
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Undo
                    IconButton(onClick = { undo() }, enabled = undoStack.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo",
                            tint = if (undoStack.isNotEmpty()) MaterialTheme.colorScheme.onSurface else Color.LightGray
                        )
                    }

                    // Redo
                    IconButton(onClick = { redo() }, enabled = redoStack.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Redo,
                            contentDescription = "Redo",
                            tint = if (redoStack.isNotEmpty()) MaterialTheme.colorScheme.onSurface else Color.LightGray
                        )
                    }

                    // Page Settings
                    IconButton(onClick = { showPageSettingsSheet = true }) {
                        Icon(imageVector = Icons.Filled.Settings, contentDescription = "Page Setup", tint = ColorWordBlue)
                    }

                    // Save / Export
                    IconButton(onClick = { showSaveAsDialog = true }) {
                        Icon(imageVector = Icons.Filled.Save, contentDescription = "Save Document", tint = ColorWordBlue)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            // Word Mobile / WPS Style Compact Quick Formatting Toolbar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(width = 0.5.dp, color = Color(0xFFE2E8F0))
            ) {
                // Secondary quick toolbar: Font Size & Alignment & Insert
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Insert Button
                    Button(
                        onClick = { showInsertSheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ColorWordBlue),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "Insert", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Insert", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Style selector (Normal, H1, H2, Title)
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("Normal" to 0, "H1" to 1, "H2" to 2, "Title" to 3).forEach { (label, level) ->
                            val isCurrentHeading = if (activeElementIndex in elements.indices) {
                                val elem = elements[activeElementIndex]
                                (elem as? DocxElement.Paragraph)?.headingLevel == level
                            } else false

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isCurrentHeading) ColorWordBlue else Color.Transparent)
                                    .clickable {
                                        if (activeElementIndex in elements.indices) {
                                            val elem = elements[activeElementIndex]
                                            if (elem is DocxElement.Paragraph) {
                                                val updated = elem.copy(
                                                    isHeading = level > 0,
                                                    headingLevel = level,
                                                    runs = elem.runs.map {
                                                        it.copy(
                                                            fontSizeSp = when (level) {
                                                                3 -> 22f
                                                                2 -> 18f
                                                                1 -> 16f
                                                                else -> 15f
                                                            },
                                                            isBold = level > 0
                                                        )
                                                    }
                                                )
                                                val list = elements.toMutableList()
                                                list[activeElementIndex] = updated
                                                pushHistory(list)
                                            }
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isCurrentHeading) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isCurrentHeading) Color.White else Color(0xFF334155)
                                )
                            }
                        }
                    }

                    // Font Size stepper
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                activeFontSizeSp = (activeFontSizeSp - 1f).coerceAtLeast(9f)
                                applyFormattingToActiveParagraph(elements, activeElementIndex) { run ->
                                    run.copy(fontSizeSp = activeFontSizeSp)
                                }?.let { pushHistory(it) }
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.Remove, contentDescription = "Decrease Font", modifier = Modifier.size(14.dp))
                        }
                        Text(
                            text = "${activeFontSizeSp.toInt()} pt",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = {
                                activeFontSizeSp = (activeFontSizeSp + 1f).coerceAtMost(36f)
                                applyFormattingToActiveParagraph(elements, activeElementIndex) { run ->
                                    run.copy(fontSizeSp = activeFontSizeSp)
                                }?.let { pushHistory(it) }
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.Add, contentDescription = "Increase Font", modifier = Modifier.size(14.dp))
                        }
                    }

                    // Line Spacing
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(1.0f, 1.15f, 1.5f, 2.0f).forEach { spacing ->
                            val isSelected = activeLineSpacing == spacing
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isSelected) ColorWordBlue else Color.Transparent)
                                    .clickable {
                                        activeLineSpacing = spacing
                                        if (activeElementIndex in elements.indices) {
                                            val elem = elements[activeElementIndex]
                                            if (elem is DocxElement.Paragraph) {
                                                val list = elements.toMutableList()
                                                list[activeElementIndex] = elem.copy(lineSpacingMultiplier = spacing)
                                                pushHistory(list)
                                            }
                                        }
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${spacing}x",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else Color(0xFF334155)
                                )
                            }
                        }
                    }
                }

                // Primary Quick Styling Bar: Bold, Italic, Underline, Strike, Color, Highlight, Alignments, Lists
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Bold
                    ToolbarIconButton(
                        icon = Icons.Filled.FormatBold,
                        isSelected = activeIsBold,
                        onClick = {
                            activeIsBold = !activeIsBold
                            applyFormattingToActiveParagraph(elements, activeElementIndex) { run ->
                                run.copy(isBold = activeIsBold)
                            }?.let { pushHistory(it) }
                        }
                    )

                    // Italic
                    ToolbarIconButton(
                        icon = Icons.Filled.FormatItalic,
                        isSelected = activeIsItalic,
                        onClick = {
                            activeIsItalic = !activeIsItalic
                            applyFormattingToActiveParagraph(elements, activeElementIndex) { run ->
                                run.copy(isItalic = activeIsItalic)
                            }?.let { pushHistory(it) }
                        }
                    )

                    // Underline
                    ToolbarIconButton(
                        icon = Icons.Filled.FormatUnderlined,
                        isSelected = activeIsUnderline,
                        onClick = {
                            activeIsUnderline = !activeIsUnderline
                            applyFormattingToActiveParagraph(elements, activeElementIndex) { run ->
                                run.copy(isUnderline = activeIsUnderline)
                            }?.let { pushHistory(it) }
                        }
                    )

                    // Strikethrough
                    ToolbarIconButton(
                        icon = Icons.Filled.StrikethroughS,
                        isSelected = activeIsStrike,
                        onClick = {
                            activeIsStrike = !activeIsStrike
                            applyFormattingToActiveParagraph(elements, activeElementIndex) { run ->
                                run.copy(isStrikethrough = activeIsStrike)
                            }?.let { pushHistory(it) }
                        }
                    )

                    // Text Color Picker
                    IconButton(
                        onClick = { showColorPaletteDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = Icons.Filled.FormatColorText, contentDescription = "Font Color", modifier = Modifier.size(16.dp))
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(3.dp)
                                    .background(activeTextColor)
                            )
                        }
                    }

                    // Highlight Color Picker
                    IconButton(
                        onClick = { showHighlightPaletteDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = Icons.Filled.FormatColorFill, contentDescription = "Highlight", modifier = Modifier.size(16.dp))
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(3.dp)
                                    .background(activeHighlightColor ?: Color.Transparent)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Alignments
                    ToolbarIconButton(
                        icon = Icons.AutoMirrored.Filled.FormatAlignLeft,
                        isSelected = activeAlignment == TextAlign.Start,
                        onClick = {
                            activeAlignment = TextAlign.Start
                            setAlignmentOnActive(elements, activeElementIndex, TextAlign.Start)?.let { pushHistory(it) }
                        }
                    )
                    ToolbarIconButton(
                        icon = Icons.Filled.FormatAlignCenter,
                        isSelected = activeAlignment == TextAlign.Center,
                        onClick = {
                            activeAlignment = TextAlign.Center
                            setAlignmentOnActive(elements, activeElementIndex, TextAlign.Center)?.let { pushHistory(it) }
                        }
                    )
                    ToolbarIconButton(
                        icon = Icons.AutoMirrored.Filled.FormatAlignRight,
                        isSelected = activeAlignment == TextAlign.End,
                        onClick = {
                            activeAlignment = TextAlign.End
                            setAlignmentOnActive(elements, activeElementIndex, TextAlign.End)?.let { pushHistory(it) }
                        }
                    )
                    ToolbarIconButton(
                        icon = Icons.Filled.FormatAlignJustify,
                        isSelected = activeAlignment == TextAlign.Justify,
                        onClick = {
                            activeAlignment = TextAlign.Justify
                            setAlignmentOnActive(elements, activeElementIndex, TextAlign.Justify)?.let { pushHistory(it) }
                        }
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    // Bullet list
                    ToolbarIconButton(
                        icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                        isSelected = if (activeElementIndex in elements.indices) (elements[activeElementIndex] as? DocxElement.Paragraph)?.isBullet == true else false,
                        onClick = {
                            toggleListType(elements, activeElementIndex, isBullet = true)?.let { pushHistory(it) }
                        }
                    )

                    // Numbered list
                    ToolbarIconButton(
                        icon = Icons.Filled.FormatListNumbered,
                        isSelected = if (activeElementIndex in elements.indices) (elements[activeElementIndex] as? DocxElement.Paragraph)?.isNumbered == true else false,
                        onClick = {
                            toggleListType(elements, activeElementIndex, isNumbered = true)?.let { pushHistory(it) }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        // MAIN WORKSPACE: THE LARGE WHITE PAGINATED DOCUMENT SHEET
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFE2E8F0))
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        zoomScale = (zoomScale * zoom).coerceIn(0.7f, 2.2f)
                    }
                }
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = zoomScale,
                        scaleY = zoomScale
                    ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Render each complete paginated paper sheet
                itemsIndexed(paginatedPages) { pageIdx, page ->
                    PaginatedSheetCanvas(
                        pageNumber = pageIdx + 1,
                        totalPages = paginatedPages.size,
                        pageSize = pageSize,
                        orientation = orientation,
                        pageMargin = pageMargin,
                        headerText = headerText,
                        footerText = footerText,
                        elements = page.elements,
                        allElements = elements,
                        activeElementIndex = activeElementIndex,
                        onElementClicked = { globalIdx ->
                            activeElementIndex = globalIdx
                        },
                        onUpdateParagraphText = { globalIdx, newText ->
                            val list = elements.toMutableList()
                            if (globalIdx in list.indices) {
                                val current = list[globalIdx]
                                if (current is DocxElement.Paragraph) {
                                    val runs = if (current.runs.isEmpty()) {
                                        listOf(DocxRun(text = newText, isBold = activeIsBold, isItalic = activeIsItalic, isUnderline = activeIsUnderline, isStrikethrough = activeIsStrike, fontSizeSp = activeFontSizeSp, color = activeTextColor, highlightColor = activeHighlightColor))
                                    } else {
                                        listOf(current.runs[0].copy(text = newText))
                                    }
                                    list[globalIdx] = current.copy(runs = runs)
                                    elements = list
                                }
                            }
                        },
                        onEnterPressed = { globalIdx ->
                            // Create new paragraph after Enter
                            val list = elements.toMutableList()
                            val insertAt = (globalIdx + 1).coerceAtMost(list.size)
                            val prevParagraph = list.getOrNull(globalIdx) as? DocxElement.Paragraph
                            val isBullet = prevParagraph?.isBullet == true
                            val isNumbered = prevParagraph?.isNumbered == true
                            val nextIndex = if (isNumbered) (prevParagraph?.listIndex ?: 1) + 1 else 1

                            val newP = DocxElement.Paragraph(
                                runs = listOf(
                                    DocxRun(
                                        text = "",
                                        isBold = activeIsBold,
                                        isItalic = activeIsItalic,
                                        isUnderline = activeIsUnderline,
                                        isStrikethrough = activeIsStrike,
                                        fontSizeSp = activeFontSizeSp,
                                        color = activeTextColor,
                                        highlightColor = activeHighlightColor
                                    )
                                ),
                                alignment = activeAlignment,
                                isBullet = isBullet,
                                isNumbered = isNumbered,
                                listIndex = nextIndex,
                                lineSpacingMultiplier = activeLineSpacing
                            )
                            list.add(insertAt, newP)
                            pushHistory(list)
                            activeElementIndex = insertAt
                        },
                        onDeleteElement = { globalIdx ->
                            if (elements.size > 1 && globalIdx in elements.indices) {
                                val list = elements.toMutableList()
                                list.removeAt(globalIdx)
                                pushHistory(list)
                                activeElementIndex = (globalIdx - 1).coerceAtLeast(0)
                            }
                        },
                        onUpdateTable = { globalIdx, updatedTable ->
                            val list = elements.toMutableList()
                            if (globalIdx in list.indices) {
                                list[globalIdx] = updatedTable
                                pushHistory(list)
                            }
                        },
                        onUpdateShape = { globalIdx, updatedShape ->
                            val list = elements.toMutableList()
                            if (globalIdx in list.indices) {
                                list[globalIdx] = updatedShape
                                pushHistory(list)
                            }
                        },
                        onUpdateImage = { globalIdx, updatedImg ->
                            val list = elements.toMutableList()
                            if (globalIdx in list.indices) {
                                list[globalIdx] = updatedImg
                                pushHistory(list)
                            }
                        }
                    )
                }

                // Add Page Button at the bottom of the document
                item {
                    Button(
                        onClick = {
                            val list = elements.toMutableList()
                            list.add(DocxElement.PageBreak(paginatedPages.size + 1))
                            list.add(DocxElement.Paragraph(runs = listOf(DocxRun(text = ""))))
                            pushHistory(list)
                            activeElementIndex = list.size - 1
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                    ) {
                        Icon(imageVector = Icons.Filled.InsertPageBreak, contentDescription = "Add Page", tint = ColorWordBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Insert Page Break", color = ColorWordBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }

    // ----------------- MODAL SHEETS & DIALOGS -----------------

    // Insert Menu Modal
    if (showInsertSheet) {
        ModalBottomSheet(
            onDismissRequest = { showInsertSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Insert into Document", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ColorWordBlue)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InsertOptionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.TableChart,
                        title = "Table",
                        subtitle = "Grid with rows & cols",
                        color = ColorWordBlue,
                        onClick = {
                            showInsertSheet = false
                            showTableInsertDialog = true
                        }
                    )
                    InsertOptionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.AddPhotoAlternate,
                        title = "Image",
                        subtitle = "From phone gallery",
                        color = Color(0xFF059669),
                        onClick = {
                            showInsertSheet = false
                            imagePickerLauncher.launch("image/*")
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InsertOptionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.FormatShapes,
                        title = "Shapes",
                        subtitle = "Rect, Circle, Arrow",
                        color = Color(0xFFD97706),
                        onClick = {
                            showInsertSheet = false
                            showShapeInsertDialog = true
                        }
                    )
                    InsertOptionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.Link,
                        title = "Hyperlink",
                        subtitle = "Web link or URL",
                        color = Color(0xFF7C3AED),
                        onClick = {
                            showInsertSheet = false
                            showLinkInsertDialog = true
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InsertOptionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.HorizontalRule,
                        title = "Divider",
                        subtitle = "Horizontal rule",
                        color = Color(0xFF64748B),
                        onClick = {
                            showInsertSheet = false
                            val list = elements.toMutableList()
                            val at = (activeElementIndex + 1).coerceAtMost(list.size)
                            list.add(at, DocxElement.HorizontalRule(thicknessDp = 2))
                            list.add(at + 1, DocxElement.Paragraph(runs = listOf(DocxRun(text = ""))))
                            pushHistory(list)
                            activeElementIndex = at + 1
                        }
                    )
                    InsertOptionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.InsertPageBreak,
                        title = "Page Break",
                        subtitle = "Start next page",
                        color = Color(0xFFDC2626),
                        onClick = {
                            showInsertSheet = false
                            val list = elements.toMutableList()
                            val at = (activeElementIndex + 1).coerceAtMost(list.size)
                            list.add(at, DocxElement.PageBreak(paginatedPages.size + 1))
                            list.add(at + 1, DocxElement.Paragraph(runs = listOf(DocxRun(text = ""))))
                            pushHistory(list)
                            activeElementIndex = at + 1
                        }
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Page Settings Modal
    if (showPageSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPageSettingsSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Page Setup & Layout", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ColorWordBlue)

                // Page Size
                Text("Page Size", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PageSizeOption.values().forEach { opt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (pageSize == opt) ColorWordBlue.copy(alpha = 0.1f) else Color(0xFFF8FAFC))
                                .clickable { pageSize = opt }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(opt.label, fontSize = 13.sp, fontWeight = if (pageSize == opt) FontWeight.Bold else FontWeight.Normal)
                            if (pageSize == opt) {
                                Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = ColorWordBlue, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Orientation
                Text("Orientation", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PageOrientationOption.values().forEach { opt ->
                        val isSelected = orientation == opt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) ColorWordBlue else Color(0xFFF1F5F9))
                                .clickable { orientation = opt }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(opt.label, color = if (isSelected) Color.White else Color(0xFF334155), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }

                // Margins
                Text("Margins", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PageMarginOption.values().forEach { opt ->
                        val isSelected = pageMargin == opt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) ColorWordBlue else Color(0xFFF1F5F9))
                                .clickable { pageMargin = opt }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(opt.label.substringBefore(" "), color = if (isSelected) Color.White else Color(0xFF334155), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                // Header & Footer
                Text("Header & Footer", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(
                    value = headerText,
                    onValueChange = { headerText = it },
                    label = { Text("Header Text (Top of every page)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = footerText,
                    onValueChange = { footerText = it },
                    label = { Text("Footer Text (Bottom of every page)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { showPageSettingsSheet = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorWordBlue),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Apply Page Settings", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Insert Table Dialog
    if (showTableInsertDialog) {
        var rowCount by remember { mutableIntStateOf(3) }
        var colCount by remember { mutableIntStateOf(3) }

        AlertDialog(
            onDismissRequest = { showTableInsertDialog = false },
            title = { Text("Insert Table", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Choose the initial grid dimensions for the table:")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Rows: $rowCount", fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { rowCount = (rowCount - 1).coerceAtLeast(1) }) {
                                Icon(imageVector = Icons.Filled.Remove, contentDescription = "Fewer rows")
                            }
                            IconButton(onClick = { rowCount = (rowCount + 1).coerceAtMost(12) }) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = "More rows")
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Columns: $colCount", fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { colCount = (colCount - 1).coerceAtLeast(1) }) {
                                Icon(imageVector = Icons.Filled.Remove, contentDescription = "Fewer cols")
                            }
                            IconButton(onClick = { colCount = (colCount + 1).coerceAtMost(8) }) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = "More cols")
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
                        val list = elements.toMutableList()
                        val at = (activeElementIndex + 1).coerceAtMost(list.size)
                        list.add(at, newTable)
                        list.add(at + 1, DocxElement.Paragraph(runs = listOf(DocxRun(text = ""))))
                        pushHistory(list)
                        activeElementIndex = at + 1
                        showTableInsertDialog = false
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

    // Insert Shape Dialog
    if (showShapeInsertDialog) {
        var selectedShapeType by remember { mutableStateOf(DocxShapeType.RECTANGLE) }
        var shapeLabel by remember { mutableStateOf("Process Step") }

        AlertDialog(
            onDismissRequest = { showShapeInsertDialog = false },
            title = { Text("Insert Shape", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select shape geometry:")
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
                        label = { Text("Shape Label / Text (Optional)") },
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
                            heightDp = 90,
                            strokeColor = Color(0xFF2563EB),
                            fillColor = Color(0xFFE0E7FF),
                            label = shapeLabel
                        )
                        val list = elements.toMutableList()
                        val at = (activeElementIndex + 1).coerceAtMost(list.size)
                        list.add(at, shape)
                        list.add(at + 1, DocxElement.Paragraph(runs = listOf(DocxRun(text = ""))))
                        pushHistory(list)
                        activeElementIndex = at + 1
                        showShapeInsertDialog = false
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

    // Insert Link Dialog
    if (showLinkInsertDialog) {
        var linkText by remember { mutableStateOf("") }
        var linkUrl by remember { mutableStateOf("https://") }

        AlertDialog(
            onDismissRequest = { showLinkInsertDialog = false },
            title = { Text("Insert Hyperlink", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = linkText,
                        onValueChange = { linkText = it },
                        label = { Text("Display Text") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = linkUrl,
                        onValueChange = { linkUrl = it },
                        label = { Text("URL Link (e.g. https://google.com)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (linkText.isNotBlank() && linkUrl.isNotBlank()) {
                            val newRun = DocxRun(
                                text = linkText,
                                isUnderline = true,
                                color = Color(0xFF2563EB),
                                hyperlink = linkUrl
                            )
                            val list = elements.toMutableList()
                            if (activeElementIndex in list.indices) {
                                val elem = list[activeElementIndex]
                                if (elem is DocxElement.Paragraph) {
                                    list[activeElementIndex] = elem.copy(runs = elem.runs + listOf(newRun))
                                }
                            }
                            pushHistory(list)
                        }
                        showLinkInsertDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorWordBlue)
                ) {
                    Text("Insert Link")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLinkInsertDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Text Color Palette Dialog
    if (showColorPaletteDialog) {
        val colors = listOf(
            Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF059669),
            Color(0xFFDC2626), Color(0xFFD97706), Color(0xFF7C3AED), Color(0xFF475569)
        )
        AlertDialog(
            onDismissRequest = { showColorPaletteDialog = false },
            title = { Text("Select Text Color", fontWeight = FontWeight.Bold) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    colors.forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(2.dp, if (activeTextColor == c) Color.Black else Color.Transparent, CircleShape)
                                .clickable {
                                    activeTextColor = c
                                    applyFormattingToActiveParagraph(elements, activeElementIndex) { run ->
                                        run.copy(color = c)
                                    }?.let { pushHistory(it) }
                                    showColorPaletteDialog = false
                                }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showColorPaletteDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Highlight Palette Dialog
    if (showHighlightPaletteDialog) {
        val hlColors = listOf(
            null to "None",
            Color(0xFFFEF08A) to "Yellow",
            Color(0xFFA7F3D0) to "Green",
            Color(0xFFBAE6FD) to "Blue",
            Color(0xFFFBCFE8) to "Pink"
        )
        AlertDialog(
            onDismissRequest = { showHighlightPaletteDialog = false },
            title = { Text("Text Highlight Color", fontWeight = FontWeight.Bold) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    hlColors.forEach { (c, label) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                activeHighlightColor = c
                                applyFormattingToActiveParagraph(elements, activeElementIndex) { run ->
                                    run.copy(highlightColor = c)
                                }?.let { pushHistory(it) }
                                showHighlightPaletteDialog = false
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(c ?: Color(0xFFF1F5F9))
                                    .border(1.dp, Color.Gray, CircleShape)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(label, fontSize = 10.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHighlightPaletteDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Save As Dialog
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
}

// ----------------- SUB-COMPONENTS & HELPERS -----------------

@Composable
private fun ToolbarIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(36.dp)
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

@Composable
private fun InsertOptionCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = color)
                Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/**
 * Authentic Paginated Paper Canvas.
 * Renders the white A4/Letter page sheet with realistic margins, elevation shadow,
 * headers, footers, and live editable text items.
 */
@Composable
private fun PaginatedSheetCanvas(
    pageNumber: Int,
    totalPages: Int,
    pageSize: PageSizeOption,
    orientation: PageOrientationOption,
    pageMargin: PageMarginOption,
    headerText: String,
    footerText: String,
    elements: List<DocxElement>,
    allElements: List<DocxElement>,
    activeElementIndex: Int,
    onElementClicked: (Int) -> Unit,
    onUpdateParagraphText: (Int, String) -> Unit,
    onEnterPressed: (Int) -> Unit,
    onDeleteElement: (Int) -> Unit,
    onUpdateTable: (Int, DocxElement.Table) -> Unit,
    onUpdateShape: (Int, DocxElement.Shape) -> Unit,
    onUpdateImage: (Int, DocxElement.InlineImage) -> Unit
) {
    val aspectRatio = if (orientation == PageOrientationOption.PORTRAIT) {
        pageSize.widthMm / pageSize.heightMm
    } else {
        pageSize.heightMm / pageSize.widthMm
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(2.dp))
            .background(Color.White),
        shape = RoundedCornerShape(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(pageMargin.paddingDp.dp)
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
                    text = headerText.ifBlank { "Microsoft Word Document" },
                    fontSize = 9.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Page $pageNumber",
                    fontSize = 9.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Medium
                )
            }

            HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Body Elements
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 480.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                elements.forEach { elem ->
                    val globalIdx = allElements.indexOf(elem)
                    val isSelected = activeElementIndex == globalIdx

                    when (elem) {
                        is DocxElement.Paragraph -> {
                            EditableParagraphBlock(
                                paragraph = elem,
                                isSelected = isSelected,
                                onSelect = { onElementClicked(globalIdx) },
                                onTextChange = { newText -> onUpdateParagraphText(globalIdx, newText) },
                                onEnter = { onEnterPressed(globalIdx) },
                                onDelete = { onDeleteElement(globalIdx) }
                            )
                        }

                        is DocxElement.Table -> {
                            EditableTableBlock(
                                table = elem,
                                isSelected = isSelected,
                                onSelect = { onElementClicked(globalIdx) },
                                onUpdateTable = { updated -> onUpdateTable(globalIdx, updated) },
                                onDelete = { onDeleteElement(globalIdx) }
                            )
                        }

                        is DocxElement.InlineImage -> {
                            EditableImageBlock(
                                image = elem,
                                isSelected = isSelected,
                                onSelect = { onElementClicked(globalIdx) },
                                onUpdateImage = { updated -> onUpdateImage(globalIdx, updated) },
                                onDelete = { onDeleteElement(globalIdx) }
                            )
                        }

                        is DocxElement.Shape -> {
                            EditableShapeBlock(
                                shape = elem,
                                isSelected = isSelected,
                                onSelect = { onElementClicked(globalIdx) },
                                onUpdateShape = { updated -> onUpdateShape(globalIdx, updated) },
                                onDelete = { onDeleteElement(globalIdx) }
                            )
                        }

                        is DocxElement.HorizontalRule -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clickable { onElementClicked(globalIdx) }
                            ) {
                                HorizontalDivider(
                                    thickness = elem.thicknessDp.dp,
                                    color = if (isSelected) ColorWordBlue else Color(0xFFCBD5E1)
                                )
                            }
                        }

                        is DocxElement.PageBreak -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE2E8F0))
                                Text(" --- Page Break --- ", fontSize = 10.sp, color = Color.Gray, fontStyle = FontStyle.Italic)
                                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE2E8F0))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 0.5.dp)

            // Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = footerText.ifBlank { "DocuPro Office Suite" },
                    fontSize = 9.sp,
                    color = Color.LightGray
                )
                Text(
                    text = "Page $pageNumber of $totalPages",
                    fontSize = 9.sp,
                    color = Color.LightGray,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Editable live paragraph block inside paper canvas.
 */
@Composable
private fun EditableParagraphBlock(
    paragraph: DocxElement.Paragraph,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onTextChange: (String) -> Unit,
    onEnter: () -> Unit,
    onDelete: () -> Unit
) {
    var rawText by remember(paragraph) { mutableStateOf(paragraph.fullPlainText) }

    val primaryRun = paragraph.runs.firstOrNull() ?: DocxRun(text = "")
    val fontSize = primaryRun.fontSizeSp.sp
    val fontWeight = if (primaryRun.isBold || paragraph.isHeading) FontWeight.Bold else FontWeight.Normal
    val fontStyle = if (primaryRun.isItalic) FontStyle.Italic else FontStyle.Normal
    val textDecoration = when {
        primaryRun.isUnderline && primaryRun.isStrikethrough -> TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
        primaryRun.isUnderline -> TextDecoration.Underline
        primaryRun.isStrikethrough -> TextDecoration.LineThrough
        else -> TextDecoration.None
    }
    val textColor = primaryRun.color ?: Color(0xFF1E293B)
    val highlightColor = primaryRun.highlightColor

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(if (isSelected) ColorWordBlue.copy(alpha = 0.05f) else Color.Transparent)
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = if (isSelected) ColorWordBlue.copy(alpha = 0.4f) else Color.Transparent,
                shape = RoundedCornerShape(4.dp)
            )
            .clickable { onSelect() }
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (paragraph.isBullet) {
            Text("• ", fontSize = fontSize, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.padding(end = 4.dp))
        } else if (paragraph.isNumbered) {
            Text("${paragraph.listIndex}. ", fontSize = fontSize, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.padding(end = 4.dp))
        }

        Box(modifier = Modifier.weight(1f)) {
            BasicTextField(
                value = rawText,
                onValueChange = {
                    rawText = it
                    onTextChange(it)
                },
                textStyle = TextStyle(
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    fontStyle = fontStyle,
                    textDecoration = textDecoration,
                    color = textColor,
                    textAlign = paragraph.alignment,
                    background = highlightColor ?: Color.Transparent
                ),
                cursorBrush = SolidColor(ColorWordBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = (paragraph.topSpacingDp).dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { onEnter() }),
                decorationBox = { innerTextField ->
                    if (rawText.isEmpty() && isSelected) {
                        Text(
                            text = if (paragraph.isHeading) "Heading..." else "Type text here...",
                            fontSize = fontSize,
                            color = Color.LightGray,
                            textAlign = paragraph.alignment
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}

/**
 * Editable table inside document.
 */
@Composable
private fun EditableTableBlock(
    table: DocxElement.Table,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onUpdateTable: (DocxElement.Table) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 1.5.dp else 0.5.dp,
                color = if (isSelected) ColorWordBlue else Color(0xFFCBD5E1),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable { onSelect() },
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
                                    fontSize = 12.sp,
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

            // Table structural controls when selected
            if (isSelected) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = {
                                // Add Row
                                val colCount = table.rows.firstOrNull()?.cells?.size ?: 3
                                val newCells = (0 until colCount).map {
                                    DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "")))))
                                }
                                val updated = table.rows + listOf(DocxTableRow(cells = newCells))
                                onUpdateTable(DocxElement.Table(rows = updated))
                            }
                        ) {
                            Text("+ Row", fontSize = 11.sp, color = ColorWordBlue)
                        }

                        TextButton(
                            onClick = {
                                // Add Col
                                val updated = table.rows.map { r ->
                                    val newCells = r.cells + listOf(DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = ""))))))
                                    r.copy(cells = newCells)
                                }
                                onUpdateTable(DocxElement.Table(rows = updated))
                            }
                        ) {
                            Text("+ Col", fontSize = 11.sp, color = ColorWordBlue)
                        }

                        if (table.rows.size > 1) {
                            TextButton(
                                onClick = {
                                    val updated = table.rows.dropLast(1)
                                    onUpdateTable(DocxElement.Table(rows = updated))
                                }
                            ) {
                                Text("- Row", fontSize = 11.sp, color = Color(0xFFDC2626))
                            }
                        }
                    }

                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete Table", tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

/**
 * Editable Image in document.
 */
@Composable
private fun EditableImageBlock(
    image: DocxElement.InlineImage,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onUpdateImage: (DocxElement.InlineImage) -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 1.5.dp else 0.dp,
                color = if (isSelected) ColorWordBlue else Color.Transparent,
                shape = RoundedCornerShape(4.dp)
            )
            .clickable { onSelect() }
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (image.bitmap != null) {
            Image(
                bitmap = image.bitmap.asImageBitmap(),
                contentDescription = image.caption ?: "Inserted Image",
                modifier = Modifier
                    .width(image.displayWidthDp.dp)
                    .height(image.displayHeightDp.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Fit
            )
        }

        if (isSelected) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Size: ", fontSize = 11.sp)
                    IconButton(
                        onClick = {
                            val newW = (image.displayWidthDp - 30).coerceAtLeast(120)
                            val newH = (image.displayHeightDp - 20).coerceAtLeast(80)
                            onUpdateImage(image.copy(displayWidthDp = newW, displayHeightDp = newH))
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Remove, contentDescription = "Smaller")
                    }
                    IconButton(
                        onClick = {
                            val newW = (image.displayWidthDp + 30).coerceAtMost(360)
                            val newH = (image.displayHeightDp + 20).coerceAtMost(300)
                            onUpdateImage(image.copy(displayWidthDp = newW, displayHeightDp = newH))
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "Larger")
                    }
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete Image", tint = Color(0xFFDC2626))
                }
            }
        }
    }
}

/**
 * Editable Shape block in document.
 */
@Composable
private fun EditableShapeBlock(
    shape: DocxElement.Shape,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onUpdateShape: (DocxElement.Shape) -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 1.5.dp else 0.dp,
                color = if (isSelected) ColorWordBlue else Color.Transparent,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable { onSelect() }
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(shape.widthDp.dp)
                .height(shape.heightDp.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (shape.shapeType) {
                    DocxShapeType.RECTANGLE -> {
                        drawRect(color = shape.fillColor)
                        drawRect(color = shape.strokeColor, style = Stroke(width = shape.strokeWidth))
                    }
                    DocxShapeType.CIRCLE -> {
                        drawOval(color = shape.fillColor)
                        drawOval(color = shape.strokeColor, style = Stroke(width = shape.strokeWidth))
                    }
                    DocxShapeType.LINE -> {
                        drawLine(
                            color = shape.strokeColor,
                            start = Offset(0f, size.height / 2),
                            end = Offset(size.width, size.height / 2),
                            strokeWidth = shape.strokeWidth * 2
                        )
                    }
                    DocxShapeType.ARROW -> {
                        drawLine(
                            color = shape.strokeColor,
                            start = Offset(0f, size.height / 2),
                            end = Offset(size.width - 20f, size.height / 2),
                            strokeWidth = shape.strokeWidth * 2
                        )
                        drawCircle(color = shape.strokeColor, radius = 10f, center = Offset(size.width - 10f, size.height / 2))
                    }
                }
            }

            if (shape.label.isNotBlank()) {
                Text(
                    text = shape.label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    textAlign = TextAlign.Center
                )
            }
        }

        if (isSelected) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete Shape", tint = Color(0xFFDC2626))
                }
            }
        }
    }
}

// ----------------- PAGINATION & FORMATTING LOGIC -----------------

private fun computePages(
    elements: List<DocxElement>,
    pageSize: PageSizeOption,
    orientation: PageOrientationOption,
    pageMargin: PageMarginOption,
    headerText: String,
    footerText: String
): List<DocxPage> {
    val pages = mutableListOf<DocxPage>()
    var currentElements = mutableListOf<DocxElement>()
    var currentWeight = 0
    val maxWeightPerPage = when (pageSize) {
        PageSizeOption.LEGAL -> 36
        PageSizeOption.A5 -> 18
        else -> 26
    }

    for (elem in elements) {
        val weight = when (elem) {
            is DocxElement.Paragraph -> {
                val len = elem.fullPlainText.length
                if (elem.isHeading) 3 else (len / 90).coerceIn(1, 6)
            }
            is DocxElement.Table -> elem.rows.size * 2
            is DocxElement.InlineImage -> 10
            is DocxElement.Shape -> 6
            is DocxElement.PageBreak -> 100
            is DocxElement.HorizontalRule -> 1
        }

        if (elem is DocxElement.PageBreak || (currentWeight + weight > maxWeightPerPage && currentElements.isNotEmpty())) {
            pages.add(
                DocxPage(
                    pageNumber = pages.size + 1,
                    elements = currentElements.toList(),
                    headerText = headerText,
                    footerText = footerText
                )
            )
            currentElements = mutableListOf()
            currentWeight = 0
            if (elem !is DocxElement.PageBreak) {
                currentElements.add(elem)
                currentWeight += weight
            }
        } else {
            currentElements.add(elem)
            currentWeight += weight
        }
    }

    if (currentElements.isNotEmpty() || pages.isEmpty()) {
        pages.add(
            DocxPage(
                pageNumber = pages.size + 1,
                elements = currentElements.toList(),
                headerText = headerText,
                footerText = footerText
            )
        )
    }

    return pages
}

private fun applyFormattingToActiveParagraph(
    elements: List<DocxElement>,
    activeIdx: Int,
    transform: (DocxRun) -> DocxRun
): List<DocxElement>? {
    if (activeIdx !in elements.indices) return null
    val current = elements[activeIdx]
    if (current is DocxElement.Paragraph) {
        val updatedRuns = if (current.runs.isEmpty()) {
            listOf(transform(DocxRun(text = "")))
        } else {
            current.runs.map { transform(it) }
        }
        val list = elements.toMutableList()
        list[activeIdx] = current.copy(runs = updatedRuns)
        return list
    }
    return null
}

private fun setAlignmentOnActive(
    elements: List<DocxElement>,
    activeIdx: Int,
    alignment: TextAlign
): List<DocxElement>? {
    if (activeIdx !in elements.indices) return null
    val current = elements[activeIdx]
    if (current is DocxElement.Paragraph) {
        val list = elements.toMutableList()
        list[activeIdx] = current.copy(alignment = alignment)
        return list
    }
    return null
}

private fun toggleListType(
    elements: List<DocxElement>,
    activeIdx: Int,
    isBullet: Boolean = false,
    isNumbered: Boolean = false
): List<DocxElement>? {
    if (activeIdx !in elements.indices) return null
    val current = elements[activeIdx]
    if (current is DocxElement.Paragraph) {
        val list = elements.toMutableList()
        val currentlyBullet = current.isBullet
        val currentlyNumbered = current.isNumbered

        val newBullet = if (isBullet) !currentlyBullet else false
        val newNumbered = if (isNumbered) !currentlyNumbered else false

        list[activeIdx] = current.copy(
            isBullet = newBullet,
            isNumbered = newNumbered,
            listIndex = if (newNumbered) 1 else 0
        )
        return list
    }
    return null
}
