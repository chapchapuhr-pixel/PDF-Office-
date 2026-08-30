package com.example.ui.screens.spreadsheet

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.DocuProDatabase
import com.example.data.engine.CellData
import com.example.data.engine.SheetData
import com.example.data.engine.SpreadsheetEngine
import com.example.data.engine.SpreadsheetModel
import com.example.data.model.DocumentFileType
import com.example.data.model.DocumentItem
import com.example.data.model.DocumentResult
import com.example.data.repository.DocumentRepository
import com.example.ui.components.SaveAsDialog
import com.example.ui.screens.docx.InfoRow
import com.example.ui.theme.ColorExcelGreen
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpreadsheetScreen(
    documentUri: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val engine = remember { SpreadsheetEngine() }
    val db = remember { DocuProDatabase.getDatabase(context) }
    val repository = remember { DocumentRepository(context, db.documentDao(), db.annotationDao(), db.scanDao()) }
    val uri = remember(documentUri) { Uri.parse(documentUri) }

    var spreadsheetModel by remember { mutableStateOf<SpreadsheetModel?>(null) }
    var currentSheetIndex by remember { mutableIntStateOf(0) }
    var selectedCell by remember { mutableStateOf<Pair<Int, Int>?>(Pair(0, 0)) }
    var formulaInput by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("Spreadsheet.xlsx") }
    var isFullScreen by remember { mutableStateOf(false) }
    var showSaveAsDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }

    // Search
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Zoom
    var zoomScale by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(documentUri) {
        isLoading = true
        val result = engine.parseDocument(context, uri)
        if (result is DocumentResult.Success) {
            spreadsheetModel = result.data.spreadsheetData ?: SpreadsheetModel(sheets = listOf(engine.createSampleBudgetSheet()))
            fileName = result.data.title
        } else {
            spreadsheetModel = SpreadsheetModel(sheets = listOf(engine.createSampleBudgetSheet()))
        }
        isLoading = false
    }

    val model = spreadsheetModel ?: SpreadsheetModel(sheets = listOf(engine.createSampleBudgetSheet()))
    val sheets = model.sheets.ifEmpty { listOf(engine.createSampleBudgetSheet()) }
    val currentSheet = sheets.getOrElse(currentSheetIndex.coerceIn(0, sheets.size - 1)) { sheets[0] }

    val horizontalScrollState = rememberScrollState()

    fun getColName(colIdx: Int): String {
        var n = colIdx
        var name = ""
        while (n >= 0) {
            name = ('A' + (n % 26)).toString() + name
            n = (n / 26) - 1
        }
        return name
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
                                modifier = Modifier.testTag("spreadsheet_title")
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = ColorExcelGreen.copy(alpha = 0.15f),
                                    modifier = Modifier.padding(end = 6.dp)
                                ) {
                                    Text(
                                        text = "XLSX",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ColorExcelGreen,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                                Text(
                                    text = "${currentSheet.rowCount} rows × ${currentSheet.columnCount} cols",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { isSearchActive = !isSearchActive }) {
                            Icon(
                                imageVector = if (isSearchActive) Icons.Filled.Close else Icons.Filled.Search,
                                contentDescription = "Search",
                                tint = if (isSearchActive) ColorExcelGreen else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = { isFullScreen = !isFullScreen }) {
                            Icon(imageVector = Icons.Filled.Fullscreen, contentDescription = "Full Screen")
                        }
                        IconButton(onClick = { showInfoDialog = true }) {
                            Icon(imageVector = Icons.Filled.Info, contentDescription = "Info")
                        }
                        IconButton(onClick = { showSaveAsDialog = true }) {
                            Icon(imageVector = Icons.Filled.Save, contentDescription = "Save")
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
                    modifier = Modifier.height(52.dp)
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
                            IconButton(onClick = { zoomScale = (zoomScale - 0.1f).coerceAtLeast(0.7f) }, modifier = Modifier.size(32.dp)) {
                                Icon(imageVector = Icons.Filled.Remove, contentDescription = "Zoom Out")
                            }
                            Text(
                                text = "${(zoomScale * 100).toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .clickable { zoomScale = 1.0f }
                            )
                            IconButton(onClick = { zoomScale = (zoomScale + 0.1f).coerceAtMost(2.0f) }, modifier = Modifier.size(32.dp)) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = "Zoom In")
                            }
                        }

                        // Selected Cell readout
                        if (selectedCell != null) {
                            val coord = "${getColName(selectedCell!!.second)}${selectedCell!!.first + 1}"
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = ColorExcelGreen.copy(alpha = 0.2f),
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "Cell: $coord",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorExcelGreen,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
                .background(Color(0xFFF8FAFC))
        ) {
            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = ColorExcelGreen)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Loading spreadsheet grid...", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Multi-sheet tab switcher if multiple sheets
                    if (sheets.size > 1) {
                        ScrollableTabRow(
                            selectedTabIndex = currentSheetIndex,
                            edgePadding = 12.dp,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = ColorExcelGreen
                        ) {
                            sheets.forEachIndexed { index, sheet ->
                                Tab(
                                    selected = currentSheetIndex == index,
                                    onClick = {
                                        currentSheetIndex = index
                                        selectedCell = Pair(0, 0)
                                    },
                                    text = { Text(sheet.name, fontWeight = if (currentSheetIndex == index) FontWeight.Bold else FontWeight.Normal) }
                                )
                            }
                        }
                    }

                    // Search bar
                    AnimatedVisibility(visible = isSearchActive) {
                        Surface(modifier = Modifier.fillMaxWidth(), shadowElevation = 2.dp) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Search spreadsheet values...", fontSize = 12.sp) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                                )
                            }
                        }
                    }

                    // Formula / Cell Input Bar
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color.White,
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val coord = selectedCell?.let { "${getColName(it.second)}${it.first + 1}" } ?: "A1"
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFFF1F5F9),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = coord,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorExcelGreen,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }

                            Icon(
                                imageVector = Icons.Filled.Functions,
                                contentDescription = "fx",
                                tint = Color(0xFF64748B),
                                modifier = Modifier
                                    .size(18.dp)
                                    .padding(end = 4.dp)
                            )

                            OutlinedTextField(
                                value = formulaInput,
                                onValueChange = { formulaInput = it },
                                placeholder = { Text("Value / Formula (e.g. =SUM(B1:B5))", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ColorExcelGreen,
                                    unfocusedBorderColor = Color(0xFFCBD5E1)
                                )
                            )

                            IconButton(
                                onClick = {
                                    if (selectedCell != null) {
                                        val updatedCells = currentSheet.cells.toMutableMap()
                                        updatedCells[selectedCell!!] = CellData(
                                            value = if (formulaInput.startsWith("=")) engine.evaluateSimpleFormula(formulaInput, updatedCells) else formulaInput,
                                            formula = if (formulaInput.startsWith("=")) formulaInput else null
                                        )
                                        val updatedSheet = currentSheet.copy(cells = updatedCells)
                                        val newSheets = sheets.toMutableList()
                                        newSheets[currentSheetIndex] = updatedSheet
                                        spreadsheetModel = SpreadsheetModel(sheets = newSheets)
                                        Toast.makeText(context, "Cell $coord updated", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.Check, contentDescription = "Apply", tint = ColorExcelGreen)
                            }
                        }
                    }

                    // Spreadsheet Grid (Virtualized Rows with Horizontally Scrolled Columns)
                    val colWidth = (100 * zoomScale).dp
                    val cellHeight = (36 * zoomScale).dp
                    val fontSize = (12 * zoomScale).sp

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                    ) {
                        Row(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
                            // Row Number Header Column
                            Column {
                                // Top-Left Corner Box
                                Box(
                                    modifier = Modifier
                                        .width(44.dp)
                                        .height(cellHeight)
                                        .background(Color(0xFFE2E8F0))
                                        .border(0.5.dp, Color(0xFFCBD5E1)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("#", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                                }

                                // Row Numbers
                                LazyColumn {
                                    items(currentSheet.rowCount) { rIdx ->
                                        Box(
                                            modifier = Modifier
                                                .width(44.dp)
                                                .height(cellHeight)
                                                .background(Color(0xFFF1F5F9))
                                                .border(0.5.dp, Color(0xFFCBD5E1)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${rIdx + 1}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF64748B)
                                            )
                                        }
                                    }
                                }
                            }

                            // Data Columns
                            Column {
                                // Column Headers (A, B, C...)
                                Row {
                                    for (cIdx in 0 until currentSheet.columnCount) {
                                        Box(
                                            modifier = Modifier
                                                .width(colWidth)
                                                .height(cellHeight)
                                                .background(Color(0xFFF1F5F9))
                                                .border(0.5.dp, Color(0xFFCBD5E1)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = getColName(cIdx),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF334155)
                                            )
                                        }
                                    }
                                }

                                // Grid Cells
                                LazyColumn {
                                    items(currentSheet.rowCount) { rIdx ->
                                        Row {
                                            for (cIdx in 0 until currentSheet.columnCount) {
                                                val cell = currentSheet.cells[Pair(rIdx, cIdx)]
                                                val isSelected = selectedCell == Pair(rIdx, cIdx)
                                                val cellVal = cell?.value ?: ""
                                                val isHighlight = searchQuery.isNotBlank() && cellVal.contains(searchQuery, ignoreCase = true)

                                                Box(
                                                    modifier = Modifier
                                                        .width(colWidth)
                                                        .height(cellHeight)
                                                        .background(
                                                            when {
                                                                isSelected -> ColorExcelGreen.copy(alpha = 0.2f)
                                                                isHighlight -> Color(0xFFFEF08A)
                                                                cell?.backgroundColor != null -> cell.backgroundColor
                                                                rIdx == 0 -> Color(0xFFF8FAFC)
                                                                else -> Color.White
                                                            }
                                                        )
                                                        .border(
                                                            width = if (isSelected) 2.dp else 0.5.dp,
                                                            color = if (isSelected) ColorExcelGreen else Color(0xFFE2E8F0)
                                                        )
                                                        .clickable {
                                                            selectedCell = Pair(rIdx, cIdx)
                                                            formulaInput = cell?.formula ?: cell?.value ?: ""
                                                        }
                                                        .padding(horizontal = 6.dp),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    Text(
                                                        text = cellVal,
                                                        fontSize = fontSize,
                                                        fontWeight = if (cell?.isBold == true || rIdx == 0) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isSelected) ColorExcelGreen else Color(0xFF1E293B),
                                                        maxLines = 1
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
            }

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

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("Spreadsheet Properties", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoRow("File Name", fileName)
                    InfoRow("Sheets", "${sheets.size}")
                    InfoRow("Active Sheet", currentSheet.name)
                    InfoRow("Rows", "${currentSheet.rowCount}")
                    InfoRow("Columns", "${currentSheet.columnCount}")
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showSaveAsDialog) {
        SaveAsDialog(
            initialName = fileName,
            onDismiss = { showSaveAsDialog = false },
            onSave = { newNameWithExt ->
                showSaveAsDialog = false
                scope.launch {
                    val actualName = if (newNameWithExt.endsWith(".xlsx") || newNameWithExt.endsWith(".xls") || newNameWithExt.endsWith(".csv")) {
                        newNameWithExt
                    } else {
                        "$newNameWithExt.xlsx"
                    }
                    val ext = actualName.substringAfterLast('.', "xlsx")
                    val savedFile = File(context.getExternalFilesDir(null), actualName)
                    val sb = StringBuilder()
                    for (r in 0 until currentSheet.rowCount) {
                        val rowVals = mutableListOf<String>()
                        for (c in 0 until currentSheet.columnCount) {
                            rowVals.add(currentSheet.cells[Pair(r, c)]?.value ?: "")
                        }
                        sb.append(rowVals.joinToString(",")).append("\n")
                    }
                    savedFile.writeText(sb.toString())

                    val doc = DocumentItem(
                        uriString = Uri.fromFile(savedFile).toString(),
                        displayName = actualName,
                        extension = ext,
                        fileType = DocumentFileType.EXCEL,
                        sizeBytes = savedFile.length(),
                        dateModified = savedFile.lastModified()
                    )
                    repository.insertDocument(doc)
                    Toast.makeText(context, "Saved as $actualName", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}
