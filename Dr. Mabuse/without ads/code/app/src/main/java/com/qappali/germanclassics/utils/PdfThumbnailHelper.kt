package com.qappali.germanclassics.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.widget.ImageView
import java.io.File
import java.util.concurrent.Executors

object PdfThumbnailHelper {

    private val executor = Executors.newFixedThreadPool(4)
    private val thumbnailCache = mutableMapOf<String, Bitmap>()

    /**
     * Renders the first page of the PDF as an ImageView cover.
     */
    fun loadThumbnail(context: Context, pdfName: String, imageView: ImageView) {
        val cacheKey = pdfName
        
        if (thumbnailCache.containsKey(cacheKey)) {
            imageView.setImageBitmap(thumbnailCache[cacheKey])
            return
        }

        imageView.tag = cacheKey
        
        executor.execute {
            try {
                val file = File(context.cacheDir, pdfName)
                if (!file.exists()) {
                    context.assets.open(pdfName).use { input ->
                        file.outputStream().use { input.copyTo(it) }
                    }
                }

                val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = PdfRenderer(pfd)
                val page = renderer.openPage(0) // Page 0 is the cover
                
                // Higher quality scale for cover
                val scale = 2.0f 
                val bitmap = Bitmap.createBitmap(
                    (page.width * scale).toInt(),
                    (page.height * scale).toInt(),
                    Bitmap.Config.ARGB_8888
                )
                
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                
                thumbnailCache[cacheKey] = bitmap
                
                (context as? android.app.Activity)?.runOnUiThread {
                    if (imageView.tag == cacheKey) {
                        imageView.setImageBitmap(bitmap)
                    }
                }
                
                page.close()
                renderer.close()
                pfd.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
