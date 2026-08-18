package com.qappali.germanclassics.utils

import android.content.Context
import com.qappali.germanclassics.entity.Bookmark
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.core.content.edit

class PrefManager(context: Context) {

    private val pref = context.getSharedPreferences("reader", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveLastPage(bookTitle: String, page: Int) {
        pref.edit { putInt("last_page_$bookTitle", page) }
        pref.edit { putString("last_book_title", bookTitle) }
    }

    fun getLastPage(bookTitle: String): Int {
        return pref.getInt("last_page_$bookTitle", 0)
    }

    fun saveTotalPages(bookTitle: String, total: Int) {
        pref.edit { putInt("total_pages_$bookTitle", total) }
    }

    fun getTotalPages(bookTitle: String): Int {
        return pref.getInt("total_pages_$bookTitle", 0)
    }

    fun saveBookmark(bookmark: Bookmark) {
        val bookmarks = getBookmarksList().toMutableList()
        // Check if already exists for this book and page
        if (!bookmarks.any { it.bookTitle == bookmark.bookTitle && it.page == bookmark.page }) {
            bookmarks.add(bookmark)
            saveBookmarksList(bookmarks)
        }
    }

    fun removeBookmark(bookTitle: String, page: Int) {
        val bookmarks = getBookmarksList().toMutableList()
        bookmarks.removeAll { it.bookTitle == bookTitle && it.page == page }
        saveBookmarksList(bookmarks)
    }

    fun isBookmarked(bookTitle: String, page: Int): Boolean {
        return getBookmarksList().any { it.bookTitle == bookTitle && it.page == page }
    }

    fun getBookmarksList(): List<Bookmark> {
        val json = pref.getString("bookmarks_v2", null) ?: return emptyList()
        val type = object : TypeToken<List<Bookmark>>() {}.type
        return gson.fromJson(json, type)
    }

    private fun saveBookmarksList(list: List<Bookmark>) {
        val json = gson.toJson(list)
        pref.edit { putString("bookmarks_v2", json) }
    }

    // Existing methods (simplified/adapted)
    fun saveBookmarks(bookmarks: Set<String>) {
        pref.edit { putStringSet("bookmarks", bookmarks) }
    }

    fun getBookmarks(): Set<String> {
        return pref.getStringSet("bookmarks", emptySet()) ?: emptySet()
    }

    fun saveUpdateNotification(enabled: Boolean) {
        pref.edit { putBoolean("update_notification", enabled) }
    }

    fun getUpdateNotification(): Boolean {
        return pref.getBoolean("update_notification", true)
    }

    fun saveReadReminder(enabled: Boolean) {
        pref.edit { putBoolean("read_reminder", enabled) }
    }

    fun getReadReminder(): Boolean {
        return pref.getBoolean("read_reminder", false)
    }

    fun saveString(key: String, value: String) {
        pref.edit { putString(key, value) }
    }

    fun getString(key: String, defaultValue: String): String {
        return pref.getString(key, defaultValue) ?: defaultValue
    }

    fun saveTheme(theme: Int) {
        pref.edit { putInt("theme_mode", theme) }
    }

    fun saveInt(key: String, value: Int) {
        pref.edit { putInt(key, value) }
    }

    fun getInt(key: String, defaultValue: Int): Int {
        return pref.getInt(key, defaultValue)
    }

    fun getTheme(): Int {
        return pref.getInt("theme_mode", -1) // -1 is MODE_NIGHT_FOLLOW_SYSTEM
    }
    
    fun getLastPage(): Int {
        val lastTitle = pref.getString("last_book_title", null) ?: return 0
        return getLastPage(lastTitle)
    }
}