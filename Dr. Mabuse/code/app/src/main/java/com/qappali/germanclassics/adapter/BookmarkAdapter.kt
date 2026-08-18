package com.qappali.germanclassics.adapter

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qappali.germanclassics.R
import com.qappali.germanclassics.entity.Bookmark
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class BookmarkAdapter(
    var bookmarks: MutableList<Bookmark>,
    private val getCachedPdf: (pdfName: String) -> File?,
    private val onClick: (bookmark: Bookmark) -> Unit,
    private val onDelete: (bookmark: Bookmark, position: Int) -> Unit
) : RecyclerView.Adapter<BookmarkAdapter.BookmarkViewHolder>() {
    private val executor = Executors.newFixedThreadPool(4)
    private val bitmapCache = mutableMapOf<String, Bitmap>()

    inner class BookmarkViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvBookTitle: TextView = view.findViewById(R.id.tvBookTitle)
        val tvPage: TextView = view.findViewById(R.id.tvPage)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvPageNum: TextView = view.findViewById(R.id.tvPageNum)
        val ivPagePreview: ImageView = view.findViewById(R.id.ivPagePreview)
        val btnDelete: View = view.findViewById(R.id.btnDelete)
        val btnShare: View = view.findViewById(R.id.btnShare)
        val btnRead: View = view.findViewById(R.id.btnRead)
        val tvChapter: TextView = view.findViewById(R.id.tvChapter)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookmarkViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_bookmark, parent, false)
        return BookmarkViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookmarkViewHolder, position: Int) {
        val bookmark = bookmarks[position]
        val actualBook = com.qappali.germanclassics.utils.BookProvider.getBookByTitle(bookmark.bookTitle)

        holder.tvBookTitle.text = bookmark.bookTitle
        holder.tvChapter.text = "Saved by ${actualBook?.author ?: "Anonymous"}"
        holder.tvPage.text = "\"Saved fragment from page ${bookmark.page + 1}\""
        
        val dateFormatted = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            .format(Date(bookmark.timestamp))
        holder.tvDate.text = dateFormatted.uppercase()
        holder.tvPageNum.text = "PAGE ${bookmark.page + 1}"

        val cacheKey = "${bookmark.pdfName}_${bookmark.page}"
        // Set fallback cover as default until PDF page renders
        actualBook?.let { holder.ivPagePreview.setImageResource(it.coverImage) }
        holder.ivPagePreview.tag = cacheKey

        if (bitmapCache.containsKey(cacheKey)) {
            holder.ivPagePreview.setImageBitmap(bitmapCache[cacheKey])
        } else {
            executor.execute {
                try {
                    val file = getCachedPdf(bookmark.pdfName)
                    if (file != null && file.exists()) {
                        val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                        val renderer = PdfRenderer(pfd)
                        val page = renderer.openPage(bookmark.page)
                        
                        val bitmap = Bitmap.createBitmap(500, 700, Bitmap.Config.ARGB_8888)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        
                        bitmapCache[cacheKey] = bitmap
                        
                        (holder.itemView.context as? android.app.Activity)?.runOnUiThread {
                            if (holder.ivPagePreview.tag == cacheKey) {
                                holder.ivPagePreview.setImageBitmap(bitmap)
                            }
                        }
                        
                        page.close()
                        renderer.close()
                        pfd.close()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        holder.itemView.setOnClickListener { onClick(bookmark) }
        holder.btnRead.setOnClickListener { onClick(bookmark) }
        holder.btnDelete.setOnClickListener { onDelete(bookmark, position) }
        holder.btnShare.setOnClickListener { 
            val shareText = "Insight from ${bookmark.bookTitle}:\n\n" +
                "\"${holder.tvPage.text}\"\n\n" +
                "Discover more timeless classics in 'The Modern Curator'. Download now: " +
                "https://play.google.com/store/apps/details?id=${holder.itemView.context.packageName}"
            
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            holder.itemView.context.startActivity(Intent.createChooser(intent, "Share Archive Quote"))
        }
    }

    override fun getItemCount(): Int = bookmarks.size

    fun removeAt(position: Int) {
        bookmarks.removeAt(position)
        notifyItemRemoved(position)
    }

    fun restoreAt(bookmark: Bookmark, position: Int) {
        bookmarks.add(position, bookmark)
        notifyItemInserted(position)
    }

    fun updateList(newList: List<Bookmark>) {
        bookmarks = newList.toMutableList()
        notifyDataSetChanged()
    }
}