package com.qappali.germanclassics.ui

import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.qappali.germanclassics.R
import com.qappali.germanclassics.adapter.PdfPageAdapter
import com.qappali.germanclassics.databinding.ActivityReadBinding
import com.qappali.germanclassics.entity.Bookmark
import com.qappali.germanclassics.utils.PrefManager
import com.qappali.germanclassics.utils.ReadingManager
import java.io.File

class ReaderActivity : AppCompatActivity() {

    private lateinit var pref: PrefManager
    private var totalPages = 0
    private var currentPage = 0
    private var nightMode = false
    private var sepiaMode = false
    private lateinit var bookTitle: String
    private lateinit var bookAuthor: String
    private lateinit var pdfName: String

    private lateinit var binding: ActivityReadBinding
    private var startTime: Long = 0
    private var pdfAdapter: PdfPageAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityReadBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
        
        startTime = System.currentTimeMillis()
        pref = PrefManager(this)

        bookTitle = intent.getStringExtra("bookTitle") ?: "South Horrors"
        bookAuthor = intent.getStringExtra("bookAuthor") ?: ""
        pdfName = intent.getStringExtra("pdfName") ?: "southern_horrors_classic_book.pdf"
        
        val themeMode = pref.getTheme()
        nightMode = when(themeMode) {
            1 -> false
            2 -> true
            else -> {
                val currentMode = resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
                currentMode == android.content.res.Configuration.UI_MODE_NIGHT_YES
            }
        }

        binding.tvBookTitleHeader.text = bookTitle

        initPdfViewer()

        // 1. Brightness seekbar logic
        binding.brightnessSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val lp = window.attributes
                    lp.screenBrightness = (progress.coerceAtLeast(10)) / 100f
                    window.attributes = lp
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // 2. Theme select buttons logic (White / Sepia)
        binding.btnThemeWhite.setOnClickListener {
            sepiaMode = false
            pdfAdapter?.setSepiaMode(false)
            binding.btnThemeWhite.setCardElevation(6f)
            binding.btnThemeSepia.setCardElevation(1f)
            Toast.makeText(this, "White theme applied", Toast.LENGTH_SHORT).show()
        }
        binding.btnThemeSepia.setOnClickListener {
            sepiaMode = true
            pdfAdapter?.setSepiaMode(true)
            binding.btnThemeSepia.setCardElevation(6f)
            binding.btnThemeWhite.setCardElevation(1f)
            Toast.makeText(this, "Sepia theme applied", Toast.LENGTH_SHORT).show()
        }

        // 3. Mock Font buttons click feedback
        binding.btnFontChoice.setOnClickListener {
            Toast.makeText(this, "Commissioner font applied", Toast.LENGTH_SHORT).show()
        }
        binding.btnFontSizeChoice.setOnClickListener {
            Toast.makeText(this, "Font size reset to default", Toast.LENGTH_SHORT).show()
        }

        binding.btnAudio.setOnClickListener {
            Toast.makeText(this, "Audio Player: Starting audiobook stream...", Toast.LENGTH_SHORT).show()
        }

        binding.bookmarkBtn.setOnClickListener { bookmarkBtnClick(it) }
        binding.tocBtn.setOnClickListener { showPageList() }

        binding.backBtn.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    private fun initPdfViewer() {
        val pdfFile = getCachedPdf(pdfName) ?: return
        
        pdfAdapter = PdfPageAdapter(pdfFile, nightMode)
        binding.viewPager.adapter = pdfAdapter
        
        totalPages = pdfAdapter?.itemCount ?: 0
        pref.saveTotalPages(bookTitle, totalPages)
        
        val startPage = intent.getIntExtra("page", pref.getLastPage(bookTitle))
        binding.viewPager.setCurrentItem(startPage, false)
        currentPage = startPage
        updatePageUI()
        updateBookmarkIcon()

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                currentPage = position
                pref.saveLastPage(bookTitle, position)
                updatePageUI()
                updateBookmarkIcon()
            }
        })
    }

    private fun getCachedPdf(pdfName: String): File? {
        return try {
            val f = File(cacheDir, pdfName)
            if (!f.exists()) {
                assets.open(pdfName).use { input ->
                    f.outputStream().use { input.copyTo(it) }
                }
            }
            f
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun updatePageUI() {
        binding.pageCount.text = "${currentPage + 1} / $totalPages"
    }

    fun bookmarkBtnClick(view: View) {
        if (pref.isBookmarked(bookTitle, currentPage)) {
            pref.removeBookmark(bookTitle, currentPage)
            Toast.makeText(this, "Bookmark removed", Toast.LENGTH_SHORT).show()
        } else {
            val bookmark = Bookmark(bookTitle, pdfName, currentPage, bookAuthor)
            pref.saveBookmark(bookmark)
            Toast.makeText(this, "Bookmark saved", Toast.LENGTH_SHORT).show()
        }
        updateBookmarkIcon()
    }

    private fun updateBookmarkIcon() {
        if (pref.isBookmarked(bookTitle, currentPage)) {
            binding.bookmarkBtn.setImageResource(R.drawable.ic_star_filled)
        } else {
            binding.bookmarkBtn.setImageResource(R.drawable.ic_star_empty)
        }
    }

    private fun showPageList() {
        if (totalPages == 0) return
        val pages = Array(totalPages) { "Page ${it + 1}" }
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Jump to Page")
            .setIcon(R.drawable.ic_read)
            .setItems(pages) { _, which ->
                binding.viewPager.setCurrentItem(which, true)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        val duration = (System.currentTimeMillis() - startTime) / 1000
        ReadingManager(this).saveSession(currentPage, duration)
        pdfAdapter?.close()
    }
}