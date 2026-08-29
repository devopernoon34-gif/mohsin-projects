package com.qappali.germanclassics.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.qappali.germanclassics.R
import com.qappali.germanclassics.adapter.PopularBookAdapter
import com.qappali.germanclassics.adapter.FavoriteAuthorAdapter
import com.qappali.germanclassics.adapter.FavoriteLibraryAdapter
import com.qappali.germanclassics.databinding.FragmentProfileBinding
import com.qappali.germanclassics.entity.Book
import com.qappali.germanclassics.utils.BookProvider

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
    }

    private fun setupUI() {
        val books = BookProvider.getBooks()

        // Profile details
        binding.profileAvatar.setImageResource(R.drawable.logo)
        binding.profileName.text = "Anna Petrovskaya"
        binding.profileLocation.text = "St. Petersburg"

        // Row "My Books" and chevrons open CategoryBooksActivity
        val openCategoryBooks = View.OnClickListener {
            val intent = Intent(requireActivity(), CategoryBooksActivity::class.java).apply {
                putExtra("category", "All Books")
            }
            startActivity(intent)
            requireActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
        binding.rowMyBooks.setOnClickListener(openCategoryBooks)
        binding.headerFavoriteBooks.setOnClickListener(openCategoryBooks)
        binding.headerFavoriteAuthors.setOnClickListener(openCategoryBooks)
        binding.headerFavoriteLibraries.setOnClickListener(openCategoryBooks)

        // 1. Favorite Books
        val favBooksAdapter = PopularBookAdapter(books.shuffled()) { book ->
            openBookDetails(book)
        }
        binding.rvFavBooks.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = favBooksAdapter
        }

        // 2. Favorite Authors (Custom Author Cards with Ribbons)
        val distinctAuthors = books.map { it.author }.distinct()
        val authorImages = listOf(
            R.drawable.logo,
            R.drawable.user_avatar,
            R.drawable.book_2,
            R.drawable.book_3
        )
        val authorsList = distinctAuthors.mapIndexed { index, name ->
            Pair(name, authorImages[index % authorImages.size])
        }
        val favAuthorsAdapter = FavoriteAuthorAdapter(authorsList) { authorName ->
            // Filter books by this author and show them
            val intent = Intent(requireActivity(), CategoryBooksActivity::class.java).apply {
                putExtra("category", "Author: $authorName")
            }
            startActivity(intent)
        }
        binding.rvFavAuthors.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = favAuthorsAdapter
        }

        // 3. Favorite Libraries
        val libraryImages = listOf(
            R.drawable.book_10,
            R.drawable.book_11,
            R.drawable.book_1
        )
        val favLibrariesAdapter = FavoriteLibraryAdapter(libraryImages)
        binding.rvFavLibraries.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = favLibrariesAdapter
        }
    }

    private fun openBookDetails(book: Book) {
        val intent = Intent(requireActivity(), BookDetailsActivity::class.java).apply {
            putExtra("book", book)
        }
        startActivity(intent)
        requireActivity().overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
