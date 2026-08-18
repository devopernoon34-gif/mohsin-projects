package com.qappali.germanclassics.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.qappali.germanclassics.adapter.PopularBookAdapter
import com.qappali.germanclassics.databinding.ActivitySearchBinding
import com.qappali.germanclassics.entity.Book
import com.qappali.germanclassics.utils.PrefManager

class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private lateinit var adapter: PopularBookAdapter
    private lateinit var fullBooksList: List<Book>
    private var filteredList = mutableListOf<Book>()
    private lateinit var pref: PrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
        pref = PrefManager(this)

        fullBooksList = com.qappali.germanclassics.utils.BookProvider.getBooks()

        filteredList.addAll(fullBooksList)

        adapter = PopularBookAdapter(filteredList) { book ->
            val intent = Intent(this, BookDetailsActivity::class.java)
            intent.putExtra("book", book)
            startActivity(intent)
        }

        binding.searchRcv.adapter = adapter

        binding.backBtn.setOnClickListener { finish() }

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
}
