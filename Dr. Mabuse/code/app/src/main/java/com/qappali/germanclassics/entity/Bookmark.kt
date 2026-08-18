package com.qappali.germanclassics.entity

import java.io.Serializable

data class Bookmark(
    val bookTitle: String,
    val pdfName: String,
    val page: Int,
    val author: String = "",
    val timestamp: Long = System.currentTimeMillis()
) : Serializable
