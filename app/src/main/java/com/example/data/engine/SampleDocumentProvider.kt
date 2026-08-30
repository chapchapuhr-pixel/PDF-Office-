package com.example.data.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import com.example.data.model.DocumentFileType
import com.example.data.model.DocumentItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object SampleDocumentProvider {

    suspend fun createInitialSampleDocuments(context: Context): List<DocumentItem> = withContext(Dispatchers.IO) {
        val created = mutableListOf<DocumentItem>()
        val baseDir = context.getExternalFilesDir(null) ?: context.filesDir

        // 1. Executive Business Report (.docx)
        try {
            val docxFile = File(baseDir, "Executive_Business_Report.docx")
            if (!docxFile.exists() || docxFile.length() == 0L) {
                val docxModel = createExecutiveDocxModel()
                val engine = WordDocumentEngine()
                engine.saveDocxToFile(docxFile, docxModel)
            }
            if (docxFile.exists() && docxFile.length() > 0) {
                created.add(
                    DocumentItem(
                        uriString = android.net.Uri.fromFile(docxFile).toString(),
                        displayName = docxFile.name,
                        extension = "docx",
                        fileType = DocumentFileType.WORD,
                        sizeBytes = docxFile.length(),
                        dateModified = docxFile.lastModified(),
                        filePath = docxFile.absolutePath,
                        isStarred = true
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Project Overview & Guide (.pdf)
        try {
            val pdfFile = File(baseDir, "Project_Overview_Guide.pdf")
            if (!pdfFile.exists() || pdfFile.length() == 0L) {
                createSamplePdfFile(pdfFile)
            }
            if (pdfFile.exists() && pdfFile.length() > 0) {
                created.add(
                    DocumentItem(
                        uriString = android.net.Uri.fromFile(pdfFile).toString(),
                        displayName = pdfFile.name,
                        extension = "pdf",
                        fileType = DocumentFileType.PDF,
                        sizeBytes = pdfFile.length(),
                        dateModified = pdfFile.lastModified(),
                        filePath = pdfFile.absolutePath,
                        isStarred = true
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 3. Financial Forecast (.xlsx / spreadsheet)
        try {
            val xlsxFile = File(baseDir, "Financial_Forecast_2026.csv")
            if (!xlsxFile.exists() || xlsxFile.length() == 0L) {
                xlsxFile.writeText(
                    """Category,Q1 Budget ($),Q2 Budget ($),Q3 Budget ($),Q4 Budget ($),Total ($)
Product R&D,120000,135000,140000,150000,545000
Marketing & Sales,85000,90000,95000,110000,380000
Operations,45000,48000,50000,52000,195000
Infrastructure,30000,32000,35000,38000,135000
Customer Support,25000,27000,29000,31000,112000
Total Expenses,305000,332000,349000,381000,1367000"""
                )
            }
            if (xlsxFile.exists() && xlsxFile.length() > 0) {
                created.add(
                    DocumentItem(
                        uriString = android.net.Uri.fromFile(xlsxFile).toString(),
                        displayName = xlsxFile.name,
                        extension = "csv",
                        fileType = DocumentFileType.EXCEL,
                        sizeBytes = xlsxFile.length(),
                        dateModified = xlsxFile.lastModified(),
                        filePath = xlsxFile.absolutePath
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext created
    }

    private fun createExecutiveDocxModel(): DocxDocumentModel {
        val elements = listOf(
            DocxElement.Paragraph(
                runs = listOf(
                    DocxRun(
                        text = "Global Market Strategic Plan & Quarterly Review",
                        isBold = true,
                        fontSizeSp = 24f,
                        color = Color(0xFF0F172A)
                    )
                ),
                isHeading = true,
                headingLevel = 3,
                alignment = TextAlign.Center,
                topSpacingDp = 12,
                bottomSpacingDp = 6
            ),
            DocxElement.Paragraph(
                runs = listOf(
                    DocxRun(
                        text = "Enterprise Performance, Financial Outlook & Product Strategy",
                        isItalic = true,
                        fontSizeSp = 14f,
                        color = Color(0xFF64748B)
                    )
                ),
                alignment = TextAlign.Center,
                bottomSpacingDp = 16
            ),
            DocxElement.HorizontalRule(thicknessDp = 2),
            DocxElement.Paragraph(
                runs = listOf(
                    DocxRun(
                        text = "1. Executive Overview",
                        isBold = true,
                        fontSizeSp = 18f,
                        color = Color(0xFF1E3A8A)
                    )
                ),
                isHeading = true,
                headingLevel = 1,
                topSpacingDp = 16,
                bottomSpacingDp = 8
            ),
            DocxElement.Paragraph(
                runs = listOf(
                    DocxRun(
                        text = "The enterprise accomplished significant growth across all major sectors during the previous fiscal quarter. Strategic investments in high-fidelity mobile office software, cloud synchronization, and secure offline storage architectures have expanded our enterprise user base by 42% year-over-year."
                    )
                ),
                bottomSpacingDp = 8
            ),
            DocxElement.Paragraph(
                runs = listOf(
                    DocxRun(
                        text = "2. Key Objectives & Milestones",
                        isBold = true,
                        fontSizeSp = 18f,
                        color = Color(0xFF1E3A8A)
                    )
                ),
                isHeading = true,
                headingLevel = 1,
                topSpacingDp = 14,
                bottomSpacingDp = 8
            ),
            DocxElement.Paragraph(
                runs = listOf(
                    DocxRun(text = "Deliver WPS-standard high fidelity document layout rendering with zero binary corruption.")
                ),
                isBullet = true,
                bottomSpacingDp = 4
            ),
            DocxElement.Paragraph(
                runs = listOf(
                    DocxRun(text = "Implement real OpenXML (OOXML) file generation and multi-format document editing.")
                ),
                isBullet = true,
                bottomSpacingDp = 4
            ),
            DocxElement.Paragraph(
                runs = listOf(
                    DocxRun(text = "Provide segregated Safe Area encryption for sensitive corporate documents.")
                ),
                isBullet = true,
                bottomSpacingDp = 12
            ),
            DocxElement.Paragraph(
                runs = listOf(
                    DocxRun(
                        text = "3. Financial Allocation Summary",
                        isBold = true,
                        fontSizeSp = 18f,
                        color = Color(0xFF1E3A8A)
                    )
                ),
                isHeading = true,
                headingLevel = 1,
                topSpacingDp = 14,
                bottomSpacingDp = 8
            ),
            DocxElement.Table(
                rows = listOf(
                    DocxTableRow(
                        cells = listOf(
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "Department", isBold = true))))),
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "Q1 Allocation ($)", isBold = true))))),
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "Q2 Allocation ($)", isBold = true))))),
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "Status", isBold = true)))))
                        ),
                        isHeader = true
                    ),
                    DocxTableRow(
                        cells = listOf(
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "Engineering & R&D"))))),
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "$140,000"))))),
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "$165,000"))))),
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "Approved", color = Color(0xFF059669))))))
                        )
                    ),
                    DocxTableRow(
                        cells = listOf(
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "Cloud Infrastructure"))))),
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "$65,000"))))),
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "$72,000"))))),
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "Active", color = Color(0xFF2563EB))))))
                        )
                    ),
                    DocxTableRow(
                        cells = listOf(
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "Operations & Security"))))),
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "$35,000"))))),
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "$40,000"))))),
                            DocxTableCell(paragraphs = listOf(DocxElement.Paragraph(runs = listOf(DocxRun(text = "On Track", color = Color(0xFF059669))))))
                        )
                    )
                )
            ),
            DocxElement.Paragraph(
                runs = listOf(
                    DocxRun(
                        text = "4. Conclusion & Action Items",
                        isBold = true,
                        fontSizeSp = 18f,
                        color = Color(0xFF1E3A8A)
                    )
                ),
                isHeading = true,
                headingLevel = 1,
                topSpacingDp = 18,
                bottomSpacingDp = 8
            ),
            DocxElement.Paragraph(
                runs = listOf(
                    DocxRun(
                        text = "Teams are authorized to proceed with the Q2 expansion roadmap. All project deliverables will be tracked in weekly syncs and finalized within the secure enterprise documentation portal."
                    )
                ),
                bottomSpacingDp = 12
            )
        )

        return DocxDocumentModel(
            title = "Executive_Business_Report.docx",
            elements = elements,
            pages = listOf(
                DocxPage(
                    pageNumber = 1,
                    elements = elements,
                    headerText = "Executive Business Report",
                    footerText = "Page 1 of 1"
                )
            ),
            wordCount = 180,
            characterCount = 1240,
            paragraphCount = 8,
            tableCount = 1
        )
    }

    private fun createSamplePdfFile(file: File) {
        val pdfDoc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 at 72dpi
        val page = pdfDoc.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            color = AndroidColor.rgb(15, 23, 42)
            textSize = 20f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val headingPaint = Paint().apply {
            color = AndroidColor.rgb(30, 58, 138)
            textSize = 14f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val bodyPaint = Paint().apply {
            color = AndroidColor.rgb(51, 65, 85)
            textSize = 11f
            isAntiAlias = true
        }

        val linePaint = Paint().apply {
            color = AndroidColor.rgb(203, 213, 225)
            strokeWidth = 1.5f
        }

        // Draw header
        canvas.drawText("Project Overview & Architecture Guide", 40f, 60f, titlePaint)
        canvas.drawLine(40f, 75f, 555f, 75f, linePaint)

        // Section 1
        canvas.drawText("1. Document Engine Architecture", 40f, 110f, headingPaint)
        canvas.drawText("This application features an advanced multi-engine document processing pipeline.", 40f, 130f, bodyPaint)
        canvas.drawText("All file formats are identified using binary magic numbers to ensure 100% accuracy.", 40f, 146f, bodyPaint)

        // Section 2
        canvas.drawText("2. Office Open XML (DOCX) Standards", 40f, 180f, headingPaint)
        canvas.drawText("DOCX files are processed directly as zipped OpenXML packages without binary corruption.", 40f, 200f, bodyPaint)
        canvas.drawText("Elements including paragraphs, tables, images, and formatting are accurately preserved.", 40f, 216f, bodyPaint)

        // Section 3
        canvas.drawText("3. PDF Viewing & Annotations", 40f, 250f, headingPaint)
        canvas.drawText("Native Android PdfRenderer provides pixel-perfect vector rendering for all PDF files.", 40f, 270f, bodyPaint)
        canvas.drawText("Users can add highlighters, digital signatures, freehand drawing, and text stamps.", 40f, 286f, bodyPaint)

        // Footer
        canvas.drawLine(40f, 790f, 555f, 790f, linePaint)
        val footerPaint = Paint().apply {
            color = AndroidColor.GRAY
            textSize = 9f
            isAntiAlias = true
        }
        canvas.drawText("PDF Office Mobile Document Suite • Page 1", 40f, 810f, footerPaint)

        pdfDoc.finishPage(page)
        FileOutputStream(file).use { out ->
            pdfDoc.writeTo(out)
        }
        pdfDoc.close()
    }
}
