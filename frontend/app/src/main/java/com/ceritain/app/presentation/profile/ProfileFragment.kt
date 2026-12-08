package com.ceritain.app.presentation.profile

import android.widget.LinearLayout
import com.google.android.material.imageview.ShapeableImageView
import androidx.lifecycle.lifecycleScope
import com.ceritain.app.R
import com.ceritain.app.core.preferences.UserPreferences
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProfileFragment : Stage2PageFragment(R.layout.fragment_profile) {
    override fun onResume() {
        super.onResume()
        content.removeAllViews()
        viewLifecycleOwner.lifecycleScope.launch {
            val prefs = UserPreferences.getInstance(requireContext())
            val preview = Stage2UiState.profilePreview
            val photo = ShapeableImageView(requireContext()).apply {
                ProfilePhoto.show(this)
                contentDescription = "Foto profil"
            }
            val size = (64 * resources.displayMetrics.density).toInt()
            content.addView(photo, LinearLayout.LayoutParams(size, size))
            space()
            card(preview?.name ?: prefs.fullName.first() ?: "Pengguna",
                preview?.email ?: prefs.email.first() ?: "",
                preview?.phone ?: prefs.phoneNumber.first() ?: "")
            button("Edit profil") { go(R.id.editProfileFragment) }
            button("Tema aplikasi") { go(R.id.themeSelectorFragment) }
            card("Tentang Ceritain", "Ruang aman untuk berbagi dan bertumbuh.")
        }
    }
}
