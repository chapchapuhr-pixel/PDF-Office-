package com.example.data.engine

import android.content.Context
import android.net.Uri
import com.example.data.model.DocumentFileType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.util.zip.ZipInputStream

object DocumentFormatDetector {

    /**
     * Accurately detects the true file format using magic bytes / file signatures,
     * MIME types, and fallback extension inspection.
     * Never relies on extension alone.
     */
    suspend fun detectFileType(context: Context, uri: Uri, fallbackExtension: String? = null): DocumentFileType = withContext(Dispatchers.IO) {
        try {
            val headerBytes = ByteArray(16)
            var bytesRead = 0

            context.contentResolver.openInputStream(uri)?.use { stream ->
                bytesRead = stream.read(headerBytes, 0, 16)
            }

            if (bytesRead >= 4) {
                // Check PDF signature: %PDF (0x25 0x50 0x44 0x46)
                if (headerBytes[0] == 0x25.toByte() &&
                    headerBytes[1] == 0x50.toByte() &&
                    headerBytes[2] == 0x44.toByte() &&
                    headerBytes[3] == 0x46.toByte()
                ) {
                    return@withContext DocumentFileType.PDF
                }

                // Check PNG signature: \x89PNG (0x89 0x50 0x4E 0x47)
                if (headerBytes[0] == 0x89.toByte() &&
                    headerBytes[1] == 0x50.toByte() &&
                    headerBytes[2] == 0x4E.toByte() &&
                    headerBytes[3] == 0x47.toByte()
                ) {
                    return@withContext DocumentFileType.IMAGE
                }

                // Check JPEG signature: 0xFF 0xD8 0xFF
                if (headerBytes[0] == 0xFF.toByte() &&
                    headerBytes[1] == 0xD8.toByte() &&
                    headerBytes[2] == 0xFF.toByte()
                ) {
                    return@withContext DocumentFileType.IMAGE
                }

                // Check GIF signature: GIF87a / GIF89a
                if (headerBytes[0] == 'G'.code.toByte() &&
                    headerBytes[1] == 'I'.code.toByte() &&
                    headerBytes[2] == 'F'.code.toByte()
                ) {
                    return@withContext DocumentFileType.IMAGE
                }

                // Check WebP signature: RIFF....WEBP
                if (bytesRead >= 12 &&
                    headerBytes[0] == 'R'.code.toByte() &&
                    headerBytes[1] == 'I'.code.toByte() &&
                    headerBytes[2] == 'F'.code.toByte() &&
                    headerBytes[3] == 'F'.code.toByte() &&
                    headerBytes[8] == 'W'.code.toByte() &&
                    headerBytes[9] == 'E'.code.toByte() &&
                    headerBytes[10] == 'B'.code.toByte() &&
                    headerBytes[11] == 'P'.code.toByte()
                ) {
                    return@withContext DocumentFileType.IMAGE
                }

                // Check OLE2 Compound Document (Legacy DOC, XLS, PPT): 0xD0 0xCF 0x11 0xE0 0xA1 0xB1 0x1A 0xE1
                if (bytesRead >= 8 &&
                    headerBytes[0] == 0xD0.toByte() &&
                    headerBytes[1] == 0xCF.toByte() &&
                    headerBytes[2] == 0x11.toByte() &&
                    headerBytes[3] == 0xE0.toByte()
                ) {
                    val ext = (fallbackExtension ?: uri.lastPathSegment?.substringAfterLast('.', "") ?: "").lowercase()
                    return@withContext when (ext) {
                        "xls" -> DocumentFileType.EXCEL
                        "ppt" -> DocumentFileType.POWERPOINT
                        "doc" -> DocumentFileType.WORD
                        else -> DocumentFileType.WORD
                    }
                }

                // Check RTF signature: {\rtf
                if (headerBytes[0] == '{'.code.toByte() &&
                    headerBytes[1] == '\\'.code.toByte() &&
                    headerBytes[2] == 'r'.code.toByte() &&
                    headerBytes[3] == 't'.code.toByte()
                ) {
                    return@withContext DocumentFileType.TEXT
                }

                // Check Zip-based Office Open XML (DOCX, XLSX, PPTX): PK\x03\x04
                if (headerBytes[0] == 0x50.toByte() &&
                    headerBytes[1] == 0x4B.toByte() &&
                    headerBytes[2] == 0x03.toByte() &&
                    headerBytes[3] == 0x04.toByte()
                ) {
                    // Inspect zip entries to distinguish DOCX, XLSX, PPTX
                    val zipType = detectZipOfficeType(context, uri)
                    if (zipType != null) {
                        return@withContext zipType
                    }
                }
            }

            // MIME Type check
            val mimeType = context.contentResolver.getType(uri)
            if (mimeType != null) {
                when {
                    mimeType.contains("pdf", ignoreCase = true) -> return@withContext DocumentFileType.PDF
                    mimeType.contains("wordprocessingml", ignoreCase = true) || mimeType.contains("msword", ignoreCase = true) -> return@withContext DocumentFileType.WORD
                    mimeType.contains("spreadsheetml", ignoreCase = true) || mimeType.contains("excel", ignoreCase = true) || mimeType.contains("csv", ignoreCase = true) -> return@withContext DocumentFileType.EXCEL
                    mimeType.contains("presentationml", ignoreCase = true) || mimeType.contains("powerpoint", ignoreCase = true) -> return@withContext DocumentFileType.POWERPOINT
                    mimeType.startsWith("image/", ignoreCase = true) -> return@withContext DocumentFileType.IMAGE
                    mimeType.startsWith("text/", ignoreCase = true) -> return@withContext DocumentFileType.TEXT
                }
            }

            // Fallback to extension
            val ext = (fallbackExtension ?: uri.lastPathSegment?.substringAfterLast('.', "") ?: "").lowercase()
            when (ext) {
                "pdf" -> DocumentFileType.PDF
                "doc", "docx", "dot", "dotx", "odt" -> DocumentFileType.WORD
                "xls", "xlsx", "csv", "tsv", "ods" -> DocumentFileType.EXCEL
                "ppt", "pptx", "pps", "ppsx", "odp" -> DocumentFileType.POWERPOINT
                "png", "jpg", "jpeg", "webp", "gif", "bmp", "heic" -> DocumentFileType.IMAGE
                "txt", "rtf", "md", "json", "xml", "log", "html", "htm" -> DocumentFileType.TEXT
                else -> DocumentFileType.OTHER
            }
        } catch (e: Exception) {
            val ext = (fallbackExtension ?: uri.lastPathSegment?.substringAfterLast('.', "") ?: "").lowercase()
            when (ext) {
                "pdf" -> DocumentFileType.PDF
                "doc", "docx" -> DocumentFileType.WORD
                "xls", "xlsx", "csv" -> DocumentFileType.EXCEL
                "ppt", "pptx" -> DocumentFileType.POWERPOINT
                "png", "jpg", "jpeg", "webp", "gif" -> DocumentFileType.IMAGE
                "txt", "rtf", "md" -> DocumentFileType.TEXT
                else -> DocumentFileType.OTHER
            }
        }
    }

    private fun detectZipOfficeType(context: Context, uri: Uri): DocumentFileType? {
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ZipInputStream(stream).use { zip ->
                    var entry = zip.nextEntry
                    var count = 0
                    while (entry != null && count < 25) {
                        count++
                        val name = entry.name.lowercase()
                        if (name.startsWith("word/") || name.contains("word/document.xml")) {
                            return DocumentFileType.WORD
                        }
                        if (name.startsWith("xl/") || name.contains("xl/workbook.xml")) {
                            return DocumentFileType.EXCEL
                        }
                        if (name.startsWith("ppt/") || name.contains("ppt/presentation.xml")) {
                            return DocumentFileType.POWERPOINT
                        }
                        entry = zip.nextEntry
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore zip read errors
        }
        return null
    }
}
