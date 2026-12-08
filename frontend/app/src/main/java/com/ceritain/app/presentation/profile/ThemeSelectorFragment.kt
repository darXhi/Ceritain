package com.ceritain.app.presentation.profile

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import com.ceritain.app.R
import com.ceritain.app.presentation.common.Stage2PageFragment

class ThemeSelectorFragment : Stage2PageFragment(R.layout.fragment_theme_selector) {
    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        line("Pilih tampilan yang nyaman untukmu.")
        space()
        val prefs = requireContext().getSharedPreferences("ceritain_ui", 0)
        val selected = prefs.getString("theme", "system")
        listOf(
            Triple("Sistem", "system", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
            Triple("Terang", "light", AppCompatDelegate.MODE_NIGHT_NO),
            Triple("Gelap", "dark", AppCompatDelegate.MODE_NIGHT_YES)
        ).forEach { (name, value, mode) ->
            card((if (selected == value) "✓ " else "") + name,
                if (value == "system") "Ikuti pengaturan perangkat" else "Gunakan mode " + name) {
                prefs.edit().putString("theme", value).apply()
                AppCompatDelegate.setDefaultNightMode(mode)
                if (selected == value) notice("Tema " + name + " sudah aktif")
            }
        }
    }
}
