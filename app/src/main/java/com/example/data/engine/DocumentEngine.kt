package com.example.data.engine

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import com.example.data.model.DocumentFileType
import com.example.data.model.DocumentResult

interface DocumentEngine {
    fun canHandle(fileType: DocumentFileType): Boolean
    suspend fun parseDocument(context: Context, uri: Uri): DocumentResult<ParsedDocumentContent>
}

data class ParsedDocumentContent(
    val title: String,
    val fileType: DocumentFileType,
    val pageCount: Int = 1,
    val textContent: String = "",
    val isEditable: Boolean = false,
    val metadata: Map<String, String> = emptyMap(),
    val docxData: DocxDocumentModel? = null,
    val spreadsheetData: SpreadsheetModel? = null,
    val presentationData: PresentationModel? = null
)

/* ---------------- DOCX MODELS ---------------- */

enum class PageSizeOption(val label: String, val widthMm: Float, val heightMm: Float) {
    A4("A4 (210 × 297 mm)", 210f, 297f),
    LETTER("Letter (8.5 × 11 in)", 215.9f, 279.4f),
    LEGAL("Legal (8.5 × 14 in)", 215.9f, 355.6f),
    A5("A5 (148 × 210 mm)", 148f, 210f)
}

enum class PageOrientationOption(val label: String) {
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape")
}

enum class PageMarginOption(val label: String, val paddingDp: Int) {
    NORMAL("Normal (24 dp)", 24),
    NARROW("Narrow (12 dp)", 12),
    WIDE("Wide (36 dp)", 36)
}

enum class DocxShapeType(val label: String) {
    RECTANGLE("Rectangle"),
    CIRCLE("Circle / Oval"),
    LINE("Horizontal Line"),
    ARROW("Right Arrow")
}

data class DocxDocumentModel(
    val title: String,
    val elements: List<DocxElement> = emptyList(),
    val pages: List<DocxPage> = emptyList(),
    val imageMap: Map<String, Bitmap> = emptyMap(),
    val wordCount: Int = 0,
    val characterCount: Int = 0,
    val paragraphCount: Int = 0,
    val tableCount: Int = 0,
    val imageCount: Int = 0,
    val pageSize: PageSizeOption = PageSizeOption.A4,
    val orientation: PageOrientationOption = PageOrientationOption.PORTRAIT,
    val margin: PageMarginOption = PageMarginOption.NORMAL,
    val headerText: String = "",
    val footerText: String = ""
)

data class DocxPage(
    val pageNumber: Int,
    val elements: List<DocxElement> = emptyList(),
    val headerText: String? = null,
    val footerText: String? = null
)

sealed class DocxElement {
    data class Paragraph(
        val runs: List<DocxRun>,
        val alignment: TextAlign = TextAlign.Start,
        val isHeading: Boolean = false,
        val headingLevel: Int = 0, // 1: H1, 2: H2, 3: Title
        val isBullet: Boolean = false,
        val isNumbered: Boolean = false,
        val listIndex: Int = 1,
        val topSpacingDp: Int = 4,
        val bottomSpacingDp: Int = 4,
        val indentLevel: Int = 0,
        val lineSpacingMultiplier: Float = 1.15f
    ) : DocxElement() {
        val fullPlainText: String
            get() = runs.joinToString("") { it.text }
    }

    data class Table(
        val rows: List<DocxTableRow>
    ) : DocxElement()

    data class InlineImage(
        val imageId: String,
        val bitmap: Bitmap?,
        val originalWidthPx: Int = 0,
        val originalHeightPx: Int = 0,
        val displayWidthDp: Int = 300,
        val displayHeightDp: Int = 200,
        val caption: String? = null
    ) : DocxElement()

    data class Shape(
        val shapeType: DocxShapeType,
        val widthDp: Int = 240,
        val heightDp: Int = 80,
        val strokeColor: Color = Color(0xFF2563EB),
        val fillColor: Color = Color(0xFFE0E7FF),
        val strokeWidth: Float = 2f,
        val label: String = ""
    ) : DocxElement()

    data class PageBreak(val pageNumber: Int = 1) : DocxElement()
    data class HorizontalRule(val thicknessDp: Int = 1) : DocxElement()
}

data class DocxRun(
    val text: String,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val isStrikethrough: Boolean = false,
    val fontSizeSp: Float = 15f,
    val color: Color? = null,
    val highlightColor: Color? = null,
    val fontFamily: String? = null,
    val isSubscript: Boolean = false,
    val isSuperscript: Boolean = false,
    val hyperlink: String? = null
)

data class DocxTableRow(
    val cells: List<DocxTableCell>,
    val isHeader: Boolean = false
)

data class DocxTableCell(
    val paragraphs: List<DocxElement.Paragraph>,
    val backgroundColor: Color? = null,
    val colSpan: Int = 1,
    val rowSpan: Int = 1
)

/* ---------------- SPREADSHEET MODELS ---------------- */

data class SpreadsheetModel(
    val sheets: List<SheetData> = emptyList()
)

data class SheetData(
    val name: String,
    val rowCount: Int,
    val columnCount: Int,
    val cells: Map<Pair<Int, Int>, CellData> = emptyMap() // (row, col) -> Cell
)

data class CellData(
    val value: String,
    val formula: String? = null,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val align: String = "LEFT",
    val backgroundColor: Color? = null,
    val textColor: Color? = null
)

/* ---------------- PRESENTATION MODELS ---------------- */

data class PresentationModel(
    val slides: List<SlideData> = emptyList()
)

data class SlideData(
    val slideNumber: Int,
    val title: String,
    val bodyText: String,
    val bulletPoints: List<String> = emptyList(),
    val notes: String = "",
    val image: Bitmap? = null,
    val backgroundColorHex: String = "#FFFFFF"
)
