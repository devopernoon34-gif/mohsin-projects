package com.qappali.germanclassics.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AlphaAnimation
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.facebook.ads.NativeAdBase
import com.qappali.germanclassics.R
import com.qappali.germanclassics.databinding.ActivityBookDetailsBinding
import com.qappali.germanclassics.entity.Book
import com.qappali.germanclassics.utils.FacebookAdsManager
import com.qappali.germanclassics.utils.PrefManager

class BookDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookDetailsBinding
    private lateinit var pref: PrefManager
    private var currentBook: Book? = null
    private var nativeBannerAd: NativeAdBase? = null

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

        pref = PrefManager(this)
        
        @Suppress("DEPRECATION")
        currentBook = intent.getSerializableExtra("book") as? Book
        
        setupUI()
        setupTabs()

        // Load Facebook Native Banner Ad
        nativeBannerAd = FacebookAdsManager.loadNativeBanner(this, binding.nativeAdContainer)

        binding.backBtn.setOnClickListener { finish() }
        
        binding.readNowBtn.setOnClickListener {
            openReader(page = 0)
        }

        // Share button with Google Play App download link
        binding.shareBtn.setOnClickListener {
            currentBook?.let { book ->
                val appPackageName = packageName
                val shareText = """
📖 Read "${book.title}" by ${book.author} on Dr. Mabuse & German Classics!

Discover timeless classic literature with offline reading, page bookmarks, and night mode.

📲 Download on Google Play:
https://play.google.com/store/apps/details?id=$appPackageName
                """.trimIndent()

                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                startActivity(Intent.createChooser(shareIntent, "Share Book via"))
            }
        }

        // --- Entrance Animation ---
        val fadeIn = AlphaAnimation(0f, 1f).apply { duration = 700 }
        binding.detailPanel.startAnimation(fadeIn)
    }

    private fun setupUI() {
        currentBook?.let { book ->
            binding.imgMainCover.setImageResource(book.coverImage)
            binding.tvBookTitle.text = book.title
            binding.tvAuthorName.text = "by ${book.author}"
            binding.tvDetailCategory.text = book.category
            
            binding.tvPrice.text = "$${(15..45).random()}.00"
            binding.tvPages.text = "${(180..520).random()} Pages"
            binding.tvRating.text = "4.9"
            binding.tvLanguage.text = "ENG"
            
            // Dynamic description from Book data
            binding.tvDescription.text = book.description

            setupChapters(book)
            setupReviews(book)
        }
    }

    private fun setupTabs() {
        binding.tabAboutBookCard.setOnClickListener { selectTab(0) }
        binding.tabChapterCard.setOnClickListener { selectTab(1) }
        binding.tabReviewCard.setOnClickListener { selectTab(2) }
    }

    private fun selectTab(tabIndex: Int) {
        val activeBg = getColor(R.color.surface)
        val activeTextColor = getColor(R.color.text_primary_light)
        val inactiveBg = Color.TRANSPARENT
        val inactiveTextColor = getColor(R.color.text_secondary_light)

        // Reset all tabs
        binding.tabAboutBookCard.setCardBackgroundColor(if (tabIndex == 0) activeBg else inactiveBg)
        binding.tabAboutBookCard.cardElevation = if (tabIndex == 0) 4f else 0f
        binding.tvTabAbout.setTextColor(if (tabIndex == 0) activeTextColor else inactiveTextColor)
        binding.tvTabAbout.paint.isFakeBoldText = (tabIndex == 0)

        binding.tabChapterCard.setCardBackgroundColor(if (tabIndex == 1) activeBg else inactiveBg)
        binding.tabChapterCard.cardElevation = if (tabIndex == 1) 4f else 0f
        binding.tvTabChapter.setTextColor(if (tabIndex == 1) activeTextColor else inactiveTextColor)
        binding.tvTabChapter.paint.isFakeBoldText = (tabIndex == 1)

        binding.tabReviewCard.setCardBackgroundColor(if (tabIndex == 2) activeBg else inactiveBg)
        binding.tabReviewCard.cardElevation = if (tabIndex == 2) 4f else 0f
        binding.tvTabReview.setTextColor(if (tabIndex == 2) activeTextColor else inactiveTextColor)
        binding.tvTabReview.paint.isFakeBoldText = (tabIndex == 2)

        // Switch content visibility
        binding.layoutTabAbout.visibility = if (tabIndex == 0) View.VISIBLE else View.GONE
        binding.layoutTabChapters.visibility = if (tabIndex == 1) View.VISIBLE else View.GONE
        binding.layoutTabReviews.visibility = if (tabIndex == 2) View.VISIBLE else View.GONE
    }

    private fun setupChapters(book: Book) {
        binding.chaptersListContainer.removeAllViews()

        val chapters = listOf(
            "Chapter 1: The Mastermind in the Shadows" to "Page 1 - 24",
            "Chapter 2: The High-Stakes Game" to "Page 25 - 58",
            "Chapter 3: Under the Veil of Mystery" to "Page 59 - 94",
            "Chapter 4: The Clues Unraveled" to "Page 95 - 138",
            "Chapter 5: The Confrontation in Berlin" to "Page 139 - 182",
            "Chapter 6: The Final Gambit" to "Page 183 - End"
        )

        for ((index, chapter) in chapters.withIndex()) {
            val chapterCard = CardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, (10 * resources.displayMetrics.density).toInt())
                }
                radius = 16 * resources.displayMetrics.density
                cardElevation = 0f
                setCardBackgroundColor(getColor(R.color.surface_variant_light))
            }

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(
                    (16 * resources.displayMetrics.density).toInt(),
                    (14 * resources.displayMetrics.density).toInt(),
                    (16 * resources.displayMetrics.density).toInt(),
                    (14 * resources.displayMetrics.density).toInt()
                )
            }

            val infoLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val tvTitle = TextView(this).apply {
                text = chapter.first
                setTextColor(getColor(R.color.text_primary_light))
                textSize = 14f
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }

            val tvSub = TextView(this).apply {
                text = "${chapter.second} • Original Manuscript"
                setTextColor(getColor(R.color.text_secondary_light))
                textSize = 11f
            }

            infoLayout.addView(tvTitle)
            infoLayout.addView(tvSub)

            val arrowIcon = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    (20 * resources.displayMetrics.density).toInt(),
                    (20 * resources.displayMetrics.density).toInt()
                ).apply {
                    gravity = android.view.Gravity.CENTER_VERTICAL
                }
                setImageResource(R.drawable.ic_arrow_right)
                imageTintList = ColorStateList.valueOf(getColor(R.color.primary))
            }

            row.addView(infoLayout)
            row.addView(arrowIcon)
            chapterCard.addView(row)

            chapterCard.setOnClickListener {
                openReader(page = index * 10)
            }

            binding.chaptersListContainer.addView(chapterCard)
        }
    }

    private fun setupReviews(book: Book) {
        binding.reviewsListContainer.removeAllViews()

        val reviews = listOf(
            Triple("Heinrich Vogel", "5.0 ★★★★★", "An absolute masterpiece of psychological suspense. The tension in \"${book.title}\" never drops!"),
            Triple("Clara Becker", "4.9 ★★★★★", "One of the most captivating German classics ever written. Beautifully formatted and easy to read."),
            Triple("Markus Weber", "4.8 ★★★★★", "Norbert Jacques and the golden age of Weimar fiction at its absolute finest.")
        )

        for (review in reviews) {
            val reviewCard = CardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, (12 * resources.displayMetrics.density).toInt())
                }
                radius = 16 * resources.displayMetrics.density
                cardElevation = 0f
                setCardBackgroundColor(getColor(R.color.surface_variant_light))
            }

            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(
                    (16 * resources.displayMetrics.density).toInt(),
                    (14 * resources.displayMetrics.density).toInt(),
                    (16 * resources.displayMetrics.density).toInt(),
                    (14 * resources.displayMetrics.density).toInt()
                )
            }

            val headerRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            val tvUser = TextView(this).apply {
                text = review.first
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setTextColor(getColor(R.color.text_primary_light))
                textSize = 13f
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }

            val tvRating = TextView(this).apply {
                text = review.second
                setTextColor(getColor(R.color.primary))
                textSize = 12f
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }

            headerRow.addView(tvUser)
            headerRow.addView(tvRating)

            val tvComment = TextView(this).apply {
                text = review.third
                setTextColor(getColor(R.color.text_secondary_light))
                textSize = 12f
                setLineSpacing(0f, 1.25f)
                setPadding(0, (6 * resources.displayMetrics.density).toInt(), 0, 0)
            }

            container.addView(headerRow)
            container.addView(tvComment)
            reviewCard.addView(container)

            binding.reviewsListContainer.addView(reviewCard)
        }
    }

    private fun openReader(page: Int) {
        currentBook?.let { book ->
            FacebookAdsManager.showInterstitialOnCounter(this) {
                try {
                    val intent = Intent(this, ReaderActivity::class.java).apply {
                        putExtra("bookTitle", book.title)
                        putExtra("bookAuthor", book.author)
                        putExtra("pdfName", book.pdfName)
                        putExtra("page", page)
                    }
                    pref.saveString("last_book_title", book.title)
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onDestroy() {
        nativeBannerAd?.destroy()
        super.onDestroy()
    }
}
