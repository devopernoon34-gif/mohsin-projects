package com.qappali.germanclassics.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.qappali.germanclassics.R
import com.qappali.germanclassics.adapter.BookmarkAdapter
import com.qappali.germanclassics.databinding.FragmentBookmarksBinding
import com.qappali.germanclassics.entity.Bookmark
import com.qappali.germanclassics.utils.PrefManager
import com.google.android.material.snackbar.Snackbar
import java.io.File

class BookmarksFragment : Fragment() {

    private var _binding: FragmentBookmarksBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: BookmarkAdapter
    private lateinit var pref: PrefManager
    private lateinit var allBookmarks: List<Bookmark>
    private val pdfCacheMap = mutableMapOf<String, File>()
    private var nativeAd: com.facebook.ads.NativeAdBase? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookmarksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        pref = PrefManager(requireContext())
        binding.bookmarksRcv.layoutManager = LinearLayoutManager(requireContext())

        // Load Native Banner Ad
        nativeAd = com.qappali.germanclassics.utils.FacebookAdsManager.loadNativeBanner(requireContext(), binding.nativeAdContainer)

        loadBookmarks()

        binding.btnRecent.setOnClickListener {
            updateFilterSelection(true)
            applyFilters(true)
        }
        binding.btnByChapter.setOnClickListener {
            updateFilterSelection(false)
            applyFilters(false)
        }
    }

    private fun updateFilterSelection(isRecentSelected: Boolean) {
        if (isRecentSelected) {
            binding.btnRecent.setCardBackgroundColor(requireContext().getColor(R.color.primary))
            (binding.btnRecent.getChildAt(0) as TextView).setTextColor(requireContext().getColor(R.color.white))
            binding.btnByChapter.setCardBackgroundColor(requireContext().getColor(R.color.surface_variant_light))
            (binding.btnByChapter.getChildAt(0) as TextView).setTextColor(requireContext().getColor(R.color.text_primary_light))
        } else {
            binding.btnRecent.setCardBackgroundColor(requireContext().getColor(R.color.surface_variant_light))
            (binding.btnRecent.getChildAt(0) as TextView).setTextColor(requireContext().getColor(R.color.text_primary_light))
            binding.btnByChapter.setCardBackgroundColor(requireContext().getColor(R.color.primary))
            (binding.btnByChapter.getChildAt(0) as TextView).setTextColor(requireContext().getColor(R.color.white))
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
        val filteredList = if (recentFirst) {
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
                com.qappali.germanclassics.utils.FacebookAdsManager.showInterstitialOnCounter(requireActivity()) {
                    val intent = Intent(requireActivity(), ReaderActivity::class.java).apply {
                        putExtra("bookTitle", bookmark.bookTitle)
                        putExtra("bookAuthor", bookmark.author)
                        putExtra("pdfName", bookmark.pdfName)
                        putExtra("page", bookmark.page)
                    }
                    startActivity(intent)
                }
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
                val f = File(requireContext().cacheDir, pdfName)
                if (!f.exists()) {
                    requireContext().assets.open(pdfName).use { input ->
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
            binding.bookmarksRcv.visibility = View.GONE
        } else {
            binding.bookmarksRcv.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
