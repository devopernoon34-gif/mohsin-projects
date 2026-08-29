package com.qappali.germanclassics.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.qappali.germanclassics.R
import com.qappali.germanclassics.databinding.FragmentCatalogBinding
import com.qappali.germanclassics.entity.Book
import com.qappali.germanclassics.adapter.PopularBookAdapter
import com.qappali.germanclassics.adapter.FeaturedBookAdapter
import com.qappali.germanclassics.utils.BookProvider

class CatalogFragment : Fragment() {

    private var _binding: FragmentCatalogBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
    }

    private fun setupUI() {
        val books = BookProvider.getBooks()

        // 1. Popular Books list
        val popularAdapter = PopularBookAdapter(books) { book ->
            openBookDetails(book)
        }
        binding.rvPopular.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = popularAdapter
        }

        // 2. Featured 4-Book ViewPager2 Slider (Manual user swipe only)
        val featuredBooks = books.take(4)
        if (featuredBooks.isNotEmpty()) {
            val sliderAdapter = com.qappali.germanclassics.adapter.FeaturedSliderAdapter(featuredBooks) { book ->
                openBookDetails(book)
            }
            binding.featuredViewPager.adapter = sliderAdapter

            val dots = listOf(binding.dot0, binding.dot1, binding.dot2, binding.dot3)
            binding.featuredViewPager.registerOnPageChangeCallback(object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    val density = resources.displayMetrics.density
                    dots.forEachIndexed { index, dotView ->
                        val layoutParams = dotView.layoutParams
                        if (index == position) {
                            layoutParams.width = (16 * density).toInt()
                            dotView.backgroundTintList = android.content.res.ColorStateList.valueOf(requireContext().getColor(R.color.primary))
                        } else {
                            layoutParams.width = (6 * density).toInt()
                            dotView.backgroundTintList = android.content.res.ColorStateList.valueOf(requireContext().getColor(R.color.indicator_grey))
                        }
                        dotView.layoutParams = layoutParams
                    }
                }
            })
        }

        // 3. Recent Arrivals list
        val recentAdapter = FeaturedBookAdapter(books.shuffled()) { book ->
            openBookDetails(book)
        }
        binding.rvRecent.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = recentAdapter
        }

        // Section header arrow clicks
        val openAll = View.OnClickListener {
            val intent = Intent(requireActivity(), CategoryBooksActivity::class.java).apply {
                putExtra("category", "All Books")
            }
            startActivity(intent)
            requireActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
        binding.headerPopular.setOnClickListener(openAll)
        binding.headerRecent.setOnClickListener(openAll)

        // Search redirection
        val startSearch = View.OnClickListener {
            val intent = Intent(requireActivity(), SearchActivity::class.java)
            startActivity(intent)
            requireActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
        binding.searchEditText.setOnClickListener(startSearch)
        binding.searchBarCard.setOnClickListener(startSearch)
        binding.btnFilter.setOnClickListener(startSearch)
        binding.profileCard.setOnClickListener {
            val intent = Intent(requireActivity(), SettingsActivity::class.java)
            startActivity(intent)
            requireActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    private fun openBookDetails(book: Book) {
        com.qappali.germanclassics.utils.FacebookAdsManager.showInterstitialOnCounter(requireActivity()) {
            val intent = Intent(requireActivity(), BookDetailsActivity::class.java).apply {
                putExtra("book", book)
            }
            startActivity(intent)
            requireActivity().overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
