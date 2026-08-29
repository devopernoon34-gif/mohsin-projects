package com.qappali.germanclassics.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.qappali.germanclassics.adapter.BookGridAdapter
import com.qappali.germanclassics.databinding.ActivityCategoryBooksBinding
import com.qappali.germanclassics.entity.Book
import com.qappali.germanclassics.utils.PrefManager

class CategoryBooksActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoryBooksBinding
    private lateinit var pref: PrefManager
    private lateinit var gridAdapter: BookGridAdapter
    private var allBooksInCategory = mutableListOf<Book>()
    private var nativeAd: com.facebook.ads.NativeAdBase? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityCategoryBooksBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
        pref = PrefManager(this)
        val category = intent.getStringExtra("category") ?: "Books"
        binding.bookshelfTitle.text = if (category == "All Books") "Your bookshelf" else category

        // Load Native Banner Ad
        nativeAd = com.qappali.germanclassics.utils.FacebookAdsManager.loadNativeBanner(this, binding.nativeAdContainer)

        setupBooks(category)
        
        binding.backBtn.setOnClickListener { finish() }
        binding.bookmarkBtn.setOnClickListener {
            startActivity(Intent(this, BookmarksActivity::class.java))
        }
        binding.profileCard.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun setupBooks(category: String) {
        allBooksInCategory = com.qappali.germanclassics.utils.BookProvider.getCategory(category).toMutableList()
        binding.tvBookCountBadge.text = "${allBooksInCategory.size} books"

        gridAdapter = BookGridAdapter(allBooksInCategory, pref) { book ->
            com.qappali.germanclassics.utils.FacebookAdsManager.showInterstitialOnCounter(this) {
                val intent = Intent(this, BookDetailsActivity::class.java)
                intent.putExtra("book", book)
                startActivity(intent)
            }
        }

        binding.booksRcv.layoutManager = GridLayoutManager(this, 2)
        binding.booksRcv.adapter = gridAdapter
    }

    override fun onDestroy() {
        nativeAd?.destroy()
        super.onDestroy()
    }
}
