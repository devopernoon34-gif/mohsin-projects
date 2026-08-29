package com.qappali.germanclassics.ui

import android.content.Intent
import android.os.Bundle
import android.view.animation.AlphaAnimation
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qappali.germanclassics.databinding.ActivityBookDetailsBinding
import com.qappali.germanclassics.entity.Book

class BookDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookDetailsBinding
    private lateinit var pref: com.qappali.germanclassics.utils.PrefManager
    private var currentBook: Book? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityBookDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.headerBar) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        pref = com.qappali.germanclassics.utils.PrefManager(this)
        
        @Suppress("DEPRECATION")
        currentBook = intent.getSerializableExtra("book") as? Book
        
        setupUI()

        binding.backBtn.setOnClickListener { finish() }
        
        binding.readNowBtn.setOnClickListener {
            currentBook?.let { book ->
                try {
                    val intent = Intent(this, ReaderActivity::class.java).apply {
                        putExtra("bookTitle", book.title)
                        putExtra("bookAuthor", book.author)
                        putExtra("pdfName", book.pdfName)
                    }
                    pref.saveString("last_book_title", book.title)
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                } catch (e: Exception) {
                    // ReaderActivity not restored yet
                }
            }
        }

        binding.shareBtn.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Check out this book: ${currentBook?.title} by ${currentBook?.author}")
            }
            startActivity(Intent.createChooser(shareIntent, "Share Book"))
        }

        binding.bookmarkBtn.setOnClickListener {
            binding.bookmarkBtn.animate().scaleX(1.1f).scaleY(1.1f).setDuration(150).withEndAction {
                binding.bookmarkBtn.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start()
            }.start()
        }

        // --- Entrance Animation ---
        val fadeIn = AlphaAnimation(0f, 1f).apply { duration = 800 }
        binding.detailPanel.startAnimation(fadeIn)
    }

    private fun setupUI() {
        currentBook?.let { book ->
            binding.imgMainCover.setImageResource(book.coverImage)
            binding.tvBookTitle.text = book.title
            binding.tvAuthorName.text = "by ${book.author}"
            binding.tvDetailCategory.text = book.category
            
            binding.tvPrice.text = "$${(15..45).random()}.00"
            binding.tvPages.text = "${(120..600).random()} Pages"
            binding.tvRating.text = "${(40..50).random().toFloat() / 10}"
            binding.tvLanguage.text = "ENG"
            
            // Description handling - usually comes from the book entity if available
            // binding.tvDescription.text = book.description 
        }
    }
}
