package com.qappali.germanclassics.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import com.qappali.germanclassics.R
import com.qappali.germanclassics.databinding.FragmentSettingsBinding
import com.qappali.germanclassics.databinding.DialogThemeSelectionBinding
import com.qappali.germanclassics.utils.PrefManager

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var pref: PrefManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        pref = PrefManager(requireContext())
        setupUI()
    }

    private fun setupUI() {
        binding.btnTheme.setOnClickListener {
            showThemeDialog()
        }

        binding.btnRate.setOnClickListener {
            val uri = Uri.parse("market://details?id=${requireActivity().packageName}")
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        }

        binding.btnShareApp.setOnClickListener {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Read timeless classics with Lumina app! https://play.google.com/store/apps/details?id=${requireActivity().packageName}")
            }
            startActivity(Intent.createChooser(intent, "Share Lumina"))
        }

        binding.btnPrivacy.setOnClickListener {
            val url = "https://arsalhubp.blogspot.com/p/privacy-policy-southern-horrors-library.html"
            try {
                CustomTabsIntent.Builder().build().launchUrl(requireContext(), url.toUri())
            } catch (e: Exception) {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }
    }

    private fun showThemeDialog() {
        val dialogBinding = DialogThemeSelectionBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = AlertDialog.Builder(requireContext(), R.style.Theme_MyApplication_Dialog)
            .setView(dialogBinding.root)
            .create()

        val currentTheme = pref.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        
        when (currentTheme) {
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM -> dialogBinding.rbSystem.isChecked = true
            AppCompatDelegate.MODE_NIGHT_NO -> dialogBinding.rbLight.isChecked = true
            AppCompatDelegate.MODE_NIGHT_YES -> dialogBinding.rbDark.isChecked = true
        }

        dialogBinding.choiceSystem.setOnClickListener { dialogBinding.rbSystem.isChecked = true }
        dialogBinding.choiceLight.setOnClickListener { dialogBinding.rbLight.isChecked = true }
        dialogBinding.choiceDark.setOnClickListener { dialogBinding.rbDark.isChecked = true }

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        
        dialogBinding.btnOk.setOnClickListener {
            val mode = when {
                dialogBinding.rbSystem.isChecked -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                dialogBinding.rbLight.isChecked -> AppCompatDelegate.MODE_NIGHT_NO
                dialogBinding.rbDark.isChecked -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            
            pref.saveInt("theme_mode", mode)
            AppCompatDelegate.setDefaultNightMode(mode)
            dialog.dismiss()
            requireActivity().recreate()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
