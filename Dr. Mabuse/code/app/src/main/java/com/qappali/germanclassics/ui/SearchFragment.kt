package com.qappali.germanclassics.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.qappali.germanclassics.adapter.PopularBookAdapter
import com.qappali.germanclassics.databinding.FragmentSearchBinding
import com.qappali.germanclassics.entity.Book
import com.qappali.germanclassics.utils.BookProvider

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: PopularBookAdapter
    private lateinit var fullBooksList: List<Book>
    private var filteredList = mutableListOf<Book>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fullBooksList = BookProvider.getBooks()
        filteredList.addAll(fullBooksList)

        adapter = PopularBookAdapter(filteredList) { book ->
            com.qappali.germanclassics.utils.FacebookAdsManager.showInterstitialOnCounter(requireActivity()) {
                val intent = Intent(requireActivity(), BookDetailsActivity::class.java)
                intent.putExtra("book", book)
                startActivity(intent)
            }
        }

        binding.searchRcv.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.searchRcv.adapter = adapter

        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterBooks(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterBooks(query: String) {
        filteredList.clear()
        if (query.isEmpty()) {
            filteredList.addAll(fullBooksList)
        } else {
            fullBooksList.forEach { book ->
                if (book.title.contains(query, ignoreCase = true) ||
                    book.author.contains(query, ignoreCase = true)
                ) {
                    filteredList.add(book)
                }
            }
        }
        adapter.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
