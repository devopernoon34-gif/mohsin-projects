package com.qappali.germanclassics.adapter

import android.graphics.Bitmap
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.recyclerview.widget.RecyclerView
import com.qappali.germanclassics.R
import com.qappali.germanclassics.utils.ZoomableImageView
import java.io.File
import java.util.concurrent.Executors

class PdfPageAdapter(
    private val pdfFile: File,
    private var nightMode: Boolean = false
) : RecyclerView.Adapter<PdfPageAdapter.PageViewHolder>() {

    private val renderer: PdfRenderer
    private val pfd: ParcelFileDescriptor
    private val executor = Executors.newSingleThreadExecutor()

    init {
        pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
        renderer = PdfRenderer(pfd)
    }

    inner class PageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgPage: ZoomableImageView = view.findViewById(R.id.imgPage)
        val progressBar: ProgressBar = view.findViewById(R.id.progressBar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pdf_page, parent, false)
        return PageViewHolder(view)
    }

    private var sepiaMode: Boolean = false

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        holder.progressBar.visibility = View.VISIBLE
        holder.imgPage.setImageBitmap(null)
        
        applyFilters(holder.imgPage)

        executor.execute {
            try {
                val page = renderer.openPage(position)
                // Render at moderate quality for balanced performance/smoothness during zoom
                val scale = 2.0f 
                val bitmap = Bitmap.createBitmap(
                    (page.width * scale).toInt(),
                    (page.height * scale).toInt(),
                    Bitmap.Config.ARGB_8888
                )
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()

                holder.imgPage.post {
                    holder.imgPage.setImageBitmap(bitmap)
                    holder.progressBar.visibility = View.GONE
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun getItemCount(): Int = renderer.pageCount

    fun setNightMode(enabled: Boolean) {
        this.nightMode = enabled
        if (enabled) {
            this.sepiaMode = false
        }
        notifyDataSetChanged()
    }

    fun setSepiaMode(enabled: Boolean) {
        this.sepiaMode = enabled
        if (enabled) {
            this.nightMode = false
        }
        notifyDataSetChanged()
    }

    private fun applyFilters(imageView: ZoomableImageView) {
        if (nightMode) {
            // Improved High-Contrast Inversion
            val negativeMatrix = ColorMatrix(floatArrayOf(
                -1f, 0f, 0f, 0f, 255f,
                0f, -1f, 0f, 0f, 255f,
                0f, 0f, -1f, 0f, 255f,
                0f, 0f, 0f, 1f, 0f
            ))
            imageView.colorFilter = ColorMatrixColorFilter(negativeMatrix)
        } else if (sepiaMode) {
            // Sepia color filter matrix
            val sepiaMatrix = ColorMatrix(floatArrayOf(
                0.393f, 0.769f, 0.189f, 0f, 0f,
                0.349f, 0.686f, 0.168f, 0f, 0f,
                0.272f, 0.534f, 0.131f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ))
            imageView.colorFilter = ColorMatrixColorFilter(sepiaMatrix)
        } else {
            imageView.colorFilter = null
        }
    }

    fun close() {
        try {
            renderer.close()
            pfd.close()
            executor.shutdown()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
