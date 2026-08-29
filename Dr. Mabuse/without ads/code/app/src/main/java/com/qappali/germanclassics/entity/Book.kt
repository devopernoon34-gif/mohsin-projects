package com.qappali.germanclassics.entity

import java.io.Serializable

data class Book(
    val title: String,
    val author: String,
    val pdfName: String,
    val coverImage: Int,
    val category: String = "Novels",
    val description: String = "This is a masterpiece that captures the essence of human emotion and societal complexities. Dive into a world of curated classics and modern reflections.",
    val language: String = "ENG",
    val hours: String = "4h 15m",
    val pages: Int = 320
) : Serializable
