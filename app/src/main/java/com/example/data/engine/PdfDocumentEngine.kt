package com.example.data.engine

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import com.example.data.model.DocumentFileType
import com.example.data.model.DocumentResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class OrganizedPageItem(
    val originalIndex: Int,
    val rotationDegrees: Int = 0,
    val isDeleted: Boolean = false
)

class PdfDocumentEngine : DocumentEngine {

    override fun canHandle(fileType: DocumentFileType): Boolean {
        return fileType == DocumentFileType.PDF
    }

    override suspend fun parseDocument(context: Context, uri: Uri): DocumentResult<ParsedDocumentContent> = withContext(Dispatchers.IO) {
        try {
            val pfd = getFileDescriptor(context, uri) ?: return@withContext DocumentResult.Error("Unable to open PDF file descriptor")
            val pdfRenderer = PdfRenderer(pfd)
            val pageCount = pdfRenderer.pageCount
            pdfRenderer.close()
            pfd.close()

            val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "PDF Document"

            DocumentResult.Success(
                ParsedDocumentContent(
                    title = fileName,
                    fileType = DocumentFileType.PDF,
                    pageCount = pageCount,
                    textContent = "PDF Document with $pageCount page(s)",
                    isEditable = false,
                    metadata = mapOf("Pages" to pageCount.toString(), "Type" to "Portable Document Format")
                )
            )
        } catch (e: Exception) {
            DocumentResult.Error("Failed to parse PDF: ${e.message}", e)
        }
    }

    suspend fun getPdfPageCount(context: Context, uri: Uri): Int = withContext(Dispatchers.IO) {
        try {
            val pfd = getFileDescriptor(context, uri) ?: return@withContext 0
            val renderer = PdfRenderer(pfd)
            val count = renderer.pageCount
            renderer.close()
            pfd.close()
            count
        } catch (e: Exception) {
            0
        }
    }

    suspend fun renderPageBitmap(
        context: Context,
        uri: Uri,
        pageIndex: Int,
        targetWidth: Int = 1080
    ): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val pfd = getFileDescriptor(context, uri) ?: return@withContext null
            val renderer = PdfRenderer(pfd)
            if (pageIndex !in 0 until renderer.pageCount) {
                renderer.close()
                pfd.close()
                return@withContext null
            }

            val page = renderer.openPage(pageIndex)
            val aspectRatio = page.height.toFloat() / page.width.toFloat()
            val targetHeight = (targetWidth * aspectRatio).toInt().coerceAtLeast(100)

            val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(android.graphics.Color.WHITE)

            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()
            renderer.close()
            pfd.close()
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun createPdfFromImages(
        context: Context,
        imageUris: List<Uri>,
        outputFile: File,
        onProgress: ((current: Int, total: Int) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val pdfDocument = PdfDocument()
            val total = imageUris.size

            imageUris.forEachIndexed { index, uri ->
                onProgress?.invoke(index + 1, total)
                val bitmap = loadOptimizedBitmap(context, uri, maxDimension = 2048)
                if (bitmap != null) {
                    val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, index + 1).create()
                    val page = pdfDocument.startPage(pageInfo)
                    val canvas = page.canvas
                    canvas.drawBitmap(bitmap, 0f, 0f, null)
                    pdfDocument.finishPage(page)
                    bitmap.recycle()
                }
            }

            FileOutputStream(outputFile).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun createBlankPdf(outputFile: File, pageCount: Int = 1): Boolean = withContext(Dispatchers.IO) {
        try {
            val pdfDocument = PdfDocument()
            for (i in 0 until pageCount) {
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, i + 1).create() // A4 standard
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(android.graphics.Color.WHITE)

                val paint = Paint().apply {
                    color = android.graphics.Color.LTGRAY
                    textSize = 14f
                    isAntiAlias = true
                }
                canvas.drawText("Page ${i + 1}", 50f, 800f, paint)

                pdfDocument.finishPage(page)
            }

            FileOutputStream(outputFile).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun mergePdfs(
        context: Context,
        pdfUris: List<Uri>,
        outputFile: File,
        onProgress: ((currentDoc: Int, totalDocs: Int, docName: String) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val outputPdf = PdfDocument()
            var globalPageNumber = 1
            val totalDocs = pdfUris.size

            pdfUris.forEachIndexed { docIdx, uri ->
                val docName = uri.lastPathSegment?.substringAfterLast('/') ?: "Document ${docIdx + 1}"
                onProgress?.invoke(docIdx + 1, totalDocs, docName)

                val pfd = getFileDescriptor(context, uri)
                if (pfd != null) {
                    val renderer = PdfRenderer(pfd)
                    for (p in 0 until renderer.pageCount) {
                        val pdfPage = renderer.openPage(p)
                        val w = pdfPage.width
                        val h = pdfPage.height
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        val c = Canvas(bmp)
                        c.drawColor(android.graphics.Color.WHITE)
                        pdfPage.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        pdfPage.close()

                        val pageInfo = PdfDocument.PageInfo.Builder(w, h, globalPageNumber++).create()
                        val newPage = outputPdf.startPage(pageInfo)
                        newPage.canvas.drawBitmap(bmp, 0f, 0f, null)
                        outputPdf.finishPage(newPage)
                        bmp.recycle()
                    }
                    renderer.close()
                    pfd.close()
                }
            }

            FileOutputStream(outputFile).use { out ->
                outputPdf.writeTo(out)
            }
            outputPdf.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun splitPdf(
        context: Context,
        pdfUri: Uri,
        splitPages: List<Int>, // 0-based page indices
        outputFile: File,
        onProgress: ((current: Int, total: Int) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val pfd = getFileDescriptor(context, pdfUri) ?: return@withContext false
            val renderer = PdfRenderer(pfd)
            val outputPdf = PdfDocument()
            val total = splitPages.size

            splitPages.forEachIndexed { newIdx, originalIdx ->
                onProgress?.invoke(newIdx + 1, total)
                if (originalIdx in 0 until renderer.pageCount) {
                    val pdfPage = renderer.openPage(originalIdx)
                    val w = pdfPage.width
                    val h = pdfPage.height
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    val c = Canvas(bmp)
                    c.drawColor(android.graphics.Color.WHITE)
                    pdfPage.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    pdfPage.close()

                    val pageInfo = PdfDocument.PageInfo.Builder(w, h, newIdx + 1).create()
                    val page = outputPdf.startPage(pageInfo)
                    page.canvas.drawBitmap(bmp, 0f, 0f, null)
                    outputPdf.finishPage(page)
                    bmp.recycle()
                }
            }

            renderer.close()
            pfd.close()

            FileOutputStream(outputFile).use { out ->
                outputPdf.writeTo(out)
            }
            outputPdf.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun splitPdfToIndividualZip(
        context: Context,
        pdfUri: Uri,
        splitPages: List<Int>, // 0-based page indices
        outputZipFile: File,
        baseName: String = "split_page",
        onProgress: ((current: Int, total: Int) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val pfd = getFileDescriptor(context, pdfUri) ?: return@withContext false
            val renderer = PdfRenderer(pfd)
            val total = splitPages.size
            val tempPdfs = mutableListOf<File>()

            splitPages.forEachIndexed { newIdx, originalIdx ->
                onProgress?.invoke(newIdx + 1, total)
                if (originalIdx in 0 until renderer.pageCount) {
                    val singlePdf = PdfDocument()
                    val pdfPage = renderer.openPage(originalIdx)
                    val w = pdfPage.width
                    val h = pdfPage.height
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    val c = Canvas(bmp)
                    c.drawColor(android.graphics.Color.WHITE)
                    pdfPage.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    pdfPage.close()

                    val pageInfo = PdfDocument.PageInfo.Builder(w, h, 1).create()
                    val page = singlePdf.startPage(pageInfo)
                    page.canvas.drawBitmap(bmp, 0f, 0f, null)
                    singlePdf.finishPage(page)
                    bmp.recycle()

                    val singleFile = File(context.cacheDir, "${baseName}_page_${originalIdx + 1}.pdf")
                    FileOutputStream(singleFile).use { out ->
                        singlePdf.writeTo(out)
                    }
                    singlePdf.close()
                    tempPdfs.add(singleFile)
                }
            }

            renderer.close()
            pfd.close()

            // Package into ZIP
            ZipOutputStream(FileOutputStream(outputZipFile)).use { zipOut ->
                tempPdfs.forEach { file ->
                    FileInputStream(file).use { fis ->
                        val entry = ZipEntry(file.name)
                        zipOut.putNextEntry(entry)
                        fis.copyTo(zipOut)
                        zipOut.closeEntry()
                    }
                    file.delete()
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun compressPdf(
        context: Context,
        pdfUri: Uri,
        outputFile: File,
        targetWidthScale: Float = 0.7f,
        onProgress: ((current: Int, total: Int) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val pfd = getFileDescriptor(context, pdfUri) ?: return@withContext false
            val renderer = PdfRenderer(pfd)
            val outputPdf = PdfDocument()
            val total = renderer.pageCount

            for (p in 0 until renderer.pageCount) {
                onProgress?.invoke(p + 1, total)
                val pdfPage = renderer.openPage(p)
                val targetW = (pdfPage.width * targetWidthScale).toInt().coerceAtLeast(300)
                val targetH = (pdfPage.height * targetWidthScale).toInt().coerceAtLeast(400)

                val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.RGB_565)
                val c = Canvas(bmp)
                c.drawColor(android.graphics.Color.WHITE)
                pdfPage.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                pdfPage.close()

                val pageInfo = PdfDocument.PageInfo.Builder(targetW, targetH, p + 1).create()
                val page = outputPdf.startPage(pageInfo)
                page.canvas.drawBitmap(bmp, 0f, 0f, null)
                outputPdf.finishPage(page)
                bmp.recycle()
            }

            renderer.close()
            pfd.close()

            FileOutputStream(outputFile).use { out ->
                outputPdf.writeTo(out)
            }
            outputPdf.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun organizePdfPages(
        context: Context,
        pdfUri: Uri,
        organizedPages: List<OrganizedPageItem>,
        outputFile: File,
        onProgress: ((current: Int, total: Int) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val pfd = getFileDescriptor(context, pdfUri) ?: return@withContext false
            val renderer = PdfRenderer(pfd)
            val outputPdf = PdfDocument()

            val activePages = organizedPages.filterNot { it.isDeleted }
            val total = activePages.size

            activePages.forEachIndexed { newIdx, item ->
                onProgress?.invoke(newIdx + 1, total)
                val originalIdx = item.originalIndex
                if (originalIdx in 0 until renderer.pageCount) {
                    val pdfPage = renderer.openPage(originalIdx)
                    val rawW = pdfPage.width
                    val rawH = pdfPage.height

                    val rawBmp = Bitmap.createBitmap(rawW, rawH, Bitmap.Config.ARGB_8888)
                    val c = Canvas(rawBmp)
                    c.drawColor(android.graphics.Color.WHITE)
                    pdfPage.render(rawBmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    pdfPage.close()

                    val rotation = (item.rotationDegrees % 360 + 360) % 360
                    val finalBmp: Bitmap
                    val finalW: Int
                    val finalH: Int

                    if (rotation != 0) {
                        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
                        finalBmp = Bitmap.createBitmap(rawBmp, 0, 0, rawW, rawH, matrix, true)
                        finalW = finalBmp.width
                        finalH = finalBmp.height
                        rawBmp.recycle()
                    } else {
                        finalBmp = rawBmp
                        finalW = rawW
                        finalH = rawH
                    }

                    val pageInfo = PdfDocument.PageInfo.Builder(finalW, finalH, newIdx + 1).create()
                    val page = outputPdf.startPage(pageInfo)
                    page.canvas.drawBitmap(finalBmp, 0f, 0f, null)
                    outputPdf.finishPage(page)
                    finalBmp.recycle()
                }
            }

            renderer.close()
            pfd.close()

            FileOutputStream(outputFile).use { out ->
                outputPdf.writeTo(out)
            }
            outputPdf.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun reorderPdfPages(
        context: Context,
        pdfUri: Uri,
        newPageOrder: List<Int>,
        outputFile: File
    ): Boolean = organizePdfPages(
        context = context,
        pdfUri = pdfUri,
        organizedPages = newPageOrder.map { OrganizedPageItem(it, 0, false) },
        outputFile = outputFile
    )

    suspend fun saveFileToPublicDownloads(
        context: Context,
        sourceFile: File,
        destinationName: String,
        mimeType: String = "application/pdf"
    ): Uri? = withContext(Dispatchers.IO) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, destinationName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/PDF Office")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(sourceFile).use { input ->
                            input.copyTo(out)
                        }
                    }
                    return@withContext uri
                }
            }
            // Fallback for older devices / direct file
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val subDir = File(downloadsDir, "PDF Office").apply { if (!exists()) mkdirs() }
            val destFile = File(subDir, destinationName)
            FileInputStream(sourceFile).use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(destFile)
        } catch (e: Exception) {
            e.printStackTrace()
            Uri.fromFile(sourceFile)
        }
    }

    private fun getFileDescriptor(context: Context, uri: Uri): ParcelFileDescriptor? {
        return try {
            if (uri.scheme == "file") {
                ParcelFileDescriptor.open(File(uri.path!!), ParcelFileDescriptor.MODE_READ_ONLY)
            } else {
                context.contentResolver.openFileDescriptor(uri, "r")
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun loadOptimizedBitmap(context: Context, uri: Uri, maxDimension: Int = 2048): Bitmap? {
        return try {
            // First decode bounds
            var inputStream: InputStream? = context.contentResolver.openInputStream(uri) ?: return null
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeStream(inputStream, null, options)
            inputStream?.close()

            var sampleSize = 1
            val maxSide = Math.max(options.outWidth, options.outHeight)
            while (maxSide / sampleSize > maxDimension) {
                sampleSize *= 2
            }

            inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val bitmap = BitmapFactory.decodeStream(inputStream, null, decodeOptions)
            inputStream?.close()
            bitmap
        } catch (e: Exception) {
            null
        }
    }
}
