package com.qappali.germanclassics.utils

import android.content.Context
import java.nio.charset.Charset

object PdfMetadataHelper {

    /**
     * Attempts to extract Title and Author from PDF metadata using a "lite" scan approach.
     * Searches for /Title and /Author tags in the PDF stream.
     */
    fun extractMetadata(context: Context, pdfName: String): Pair<String, String> {
        return try {
            context.assets.open(pdfName).use { input ->
                val buffer = ByteArray(16384) // Scan first 16KB
                val read = input.read(buffer)
                val content = String(buffer, 0, read, Charset.forName("ISO-8859-1"))
                
                val title = findMetadataValue(content, "/Title") ?: pdfName.substringBefore(".")
                val author = findMetadataValue(content, "/Author") ?: "Classical Library"
                
                Pair(title, author)
            }
        } catch (e: Exception) {
            Pair(pdfName.substringBefore("."), "Unknown")
        }
    }

    private fun findMetadataValue(content: String, tag: String): String? {
        val index = content.indexOf(tag)
        if (index == -1) return null
        
        // PDF metadata is usually in (Value) or <HEXVALUE>
        val sub = content.substring(index + tag.length)
        val startParen = sub.indexOf('(')
        val endParen = sub.indexOf(')')
        
        if (startParen != -1 && endParen != -1 && startParen < endParen) {
            return sub.substring(startParen + 1, endParen).trim()
        }
        
        return null
    }
}
