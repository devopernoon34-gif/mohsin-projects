package com.qappali.germanclassics.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.facebook.ads.AdView
import com.qappali.germanclassics.R
import com.qappali.germanclassics.databinding.ActivityMainBinding
import com.qappali.germanclassics.utils.BookProvider
import com.qappali.germanclassics.utils.FacebookAdsManager
import com.qappali.germanclassics.utils.PrefManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var pref: PrefManager
    private var bannerAdView: AdView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, 0)
            insets
        }

        pref = PrefManager(this)

        // Load Facebook Banner Ad
        bannerAdView = FacebookAdsManager.loadBanner(this, binding.bannerContainer)

        // Setup bottom fragment navigation
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_catalog -> {
                    replaceFragment(CatalogFragment())
                    true
                }
                R.id.nav_search -> {
                    replaceFragment(SearchFragment())
                    true
                }
                R.id.nav_bookmarks -> {
                    replaceFragment(BookmarksFragment())
                    true
                }
                R.id.nav_profile -> {
                    replaceFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }

        // Set default fragment
        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.nav_catalog
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun launchReader() {
        val lastBookTitle = pref.getString("last_book_title", "")
        val books = BookProvider.getBooks()
        val book = books.find { it.title == lastBookTitle } ?: books.getOrNull(0)

        book?.let {
            val intent = Intent(this, ReaderActivity::class.java).apply {
                putExtra("bookTitle", it.title)
                putExtra("bookAuthor", it.author)
                putExtra("pdfName", it.pdfName)
            }
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    override fun onBackPressed() {
        if (binding.bottomNavigation.selectedItemId != R.id.nav_catalog) {
            binding.bottomNavigation.selectedItemId = R.id.nav_catalog
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        bannerAdView?.destroy()
        super.onDestroy()
    }
}