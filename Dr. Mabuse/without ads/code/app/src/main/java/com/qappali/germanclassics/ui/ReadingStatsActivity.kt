package com.qappali.germanclassics.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.qappali.germanclassics.adapter.StatsAdapter
import com.qappali.germanclassics.databinding.ActivityReadingStatsBinding
import com.qappali.germanclassics.utils.ReadingManager

class ReadingStatsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReadingStatsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityReadingStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.backBtn.setOnClickListener {
            finish()
        }

        loadStats()
    }

    private fun loadStats() {

        val manager = ReadingManager(this)
        val sessions = manager.getSessions()

        if (sessions.isEmpty()) {
            binding.tvEmpty.visibility = android.view.View.VISIBLE
            binding.recyclerView.visibility = android.view.View.GONE
            return
        }

        binding.tvEmpty.visibility = android.view.View.GONE
        binding.recyclerView.visibility = android.view.View.VISIBLE

        // RecyclerView
        val adapter = StatsAdapter(sessions)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        // Calculate totals
        var totalPages = 0

        sessions.forEach {
            totalPages += it.getInt("pages")
        }

        binding.tvTotalSessions.text = sessions.size.toString()
        binding.tvTotalPages.text = totalPages.toString()
    }
}