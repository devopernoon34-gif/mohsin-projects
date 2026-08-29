package com.qappali.germanclassics.ui

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.qappali.germanclassics.R
import com.qappali.germanclassics.adapter.BookmarkAdapter
import com.qappali.germanclassics.databinding.ActivityBookmarksBinding
import com.qappali.germanclassics.entity.Bookmark
import com.qappali.germanclassics.utils.PrefManager
import com.google.android.material.snackbar.Snackbar
import java.io.File

class BookmarksActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookmarksBinding
    private lateinit var adapter: BookmarkAdapter
    private lateinit var pref: PrefManager
    private lateinit var allBookmarks: List<Bookmark>
    private val pdfCacheMap = mutableMapOf<String, File>()
    private var nativeAd: com.facebook.ads.NativeAdBase? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBookmarksBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        pref = PrefManager(this)

        // Load Native Banner Ad
        nativeAd = com.qappali.germanclassics.utils.FacebookAdsManager.loadNativeBanner(this, binding.nativeAdContainer)

        binding.backBtn.setOnClickListener { finish() }
        binding.bookmarksRcv.layoutManager = LinearLayoutManager(this)

        loadBookmarks()
        
        binding.btnRecent.setOnClickListener {
            updateFilterSelection(true)
            applyFilters(true)
        }
        binding.btnByChapter.setOnClickListener {
            updateFilterSelection(false)
            applyFilters(false)
        }

//        binding.bottomNav.selectedItemId = R.id.nav_bookmarks
//        binding.bottomNav.setOnItemSelectedListener {
//            when (it.itemId) {
//                R.id.nav_home -> finish()
//                R.id.nav_bookmarks -> {}
//                R.id.nav_settings -> {
//                    startActivity(Intent(this, SettingsActivity::class.java))
//                    finish()
//                }
//            }
//            true
//        }
    }

    private fun updateFilterSelection(isRecentSelected: Boolean) {
        if (isRecentSelected) {
            binding.btnRecent.setCardBackgroundColor(getColor(R.color.dark_grey))
            binding.btnRecent.findViewById<TextView>(R.id.btnRecent.let { 0 }).apply {
                 (binding.btnRecent.getChildAt(0) as TextView).setTextColor(getColor(R.color.white))
            }
            binding.btnByChapter.setCardBackgroundColor(getColor(R.color.surface_variant_light))
             (binding.btnByChapter.getChildAt(0) as TextView).setTextColor(getColor(R.color.text_primary_light))
        } else {
            binding.btnRecent.setCardBackgroundColor(getColor(R.color.surface_variant_light))
             (binding.btnRecent.getChildAt(0) as TextView).setTextColor(getColor(R.color.text_primary_light))
            binding.btnByChapter.setCardBackgroundColor(getColor(R.color.dark_grey))
             (binding.btnByChapter.getChildAt(0) as TextView).setTextColor(getColor(R.color.white))
        }
    }

    override fun onResume() {
        super.onResume()
        loadBookmarks()
    }

    private fun loadBookmarks() {
        allBookmarks = pref.getBookmarksList()
        applyFilters(true)
    }

    private fun applyFilters(recentFirst: Boolean) {
        var filteredList = if (recentFirst) {
            allBookmarks.sortedByDescending { it.timestamp }
        } else {
            allBookmarks.sortedBy { it.timestamp }
        }
        updateEmptyState(filteredList)
        setupAdapter(filteredList.toMutableList())
        binding.tvHighlightCount.text = "${allBookmarks.size} TOTAL SAVED FRAGMENTS"
    }

    private fun setupAdapter(filteredBookmarks: MutableList<Bookmark>) {
        adapter = BookmarkAdapter(
            bookmarks = filteredBookmarks,
            getCachedPdf = { pdfName -> getCachedPdf(pdfName) },
            onClick = { bookmark ->
                val intent = Intent(this, ReaderActivity::class.java)
                intent.putExtra("bookTitle", bookmark.bookTitle)
                intent.putExtra("bookAuthor", bookmark.author)
                intent.putExtra("pdfName", bookmark.pdfName)
                intent.putExtra("page", bookmark.page)
                startActivity(intent)
            },
            onDelete = { bookmark, position ->
                adapter.removeAt(position)
                pref.removeBookmark(bookmark.bookTitle, bookmark.page)
                allBookmarks = pref.getBookmarksList()
                updateEmptyState(adapter.bookmarks)

                Snackbar.make(binding.root, "Bookmark removed", Snackbar.LENGTH_LONG)
                    .setAction("UNDO") {
                        adapter.restoreAt(bookmark, position)
                        pref.saveBookmark(bookmark)
                        allBookmarks = pref.getBookmarksList()
                        updateEmptyState(adapter.bookmarks)
                    }
                    .show()
            }
        )
        binding.bookmarksRcv.adapter = adapter
    }

    private fun getCachedPdf(pdfName: String): File? {
        return try {
            pdfCacheMap.getOrPut(pdfName) {
                val f = File(cacheDir, pdfName)
                if (!f.exists()) {
                    assets.open(pdfName).use { input ->
                        f.outputStream().use { input.copyTo(it) }
                    }
                }
                f
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun updateEmptyState(bookmarks: List<Bookmark>) {
        if (bookmarks.isEmpty()) {
            binding.bookmarksRcv.visibility = android.view.View.GONE
        } else {
            binding.bookmarksRcv.visibility = android.view.View.VISIBLE
        }
    }

    override fun onDestroy() {
        nativeAd?.destroy()
        super.onDestroy()
    }
}