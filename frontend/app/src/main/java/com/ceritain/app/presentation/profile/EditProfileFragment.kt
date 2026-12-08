package com.ceritain.app.presentation.profile

import android.os.Bundle
import android.net.Uri
import android.view.View
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.ceritain.app.R
import com.ceritain.app.core.preferences.UserPreferences
import com.ceritain.app.presentation.common.ProfilePreview
import com.ceritain.app.presentation.common.Stage2PageFragment
import com.ceritain.app.presentation.common.Stage2UiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.google.android.material.imageview.ShapeableImageView

class EditProfileFragment : Stage2PageFragment(R.layout.fragment_edit_profile) {
    private var pendingPhoto: Uri? = null
    private var preview: ShapeableImageView? = null
    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            pendingPhoto = uri
            preview?.let { ProfilePhoto.show(it, uri) }
        }
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val photo = ShapeableImageView(requireContext()).apply {
            contentDescription = "Pratinjau foto profil"
            ProfilePhoto.show(this, pendingPhoto)
        }
        preview = photo
        content.addView(photo, LinearLayout.LayoutParams(dp(96), dp(96)))
        button("Edit foto profil") {
            pickPhoto.launch(PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly
            ))
        }
        line("Nama lengkap", 14f, true); space(6)
        val name = input("Nama lengkap")
        line("Nomor telepon", 14f, true); space(6)
        val phone = input("Nomor telepon")
        line("Email", 14f, true); space(6)
        val email = input("Email")
        viewLifecycleOwner.lifecycleScope.launch {
            val prefs = UserPreferences.getInstance(requireContext())
            val preview = Stage2UiState.profilePreview
            name.setText(preview?.name ?: prefs.fullName.first() ?: "")
            phone.setText(preview?.phone ?: prefs.phoneNumber.first() ?: "")
            email.setText(preview?.email ?: prefs.email.first() ?: "")
        }
        button("Simpan perubahan") {
            val fullName = name.text.toString().trim()
            val phoneNumber = phone.text.toString().trim()
            val address = email.text.toString().trim()
            if (fullName.isBlank()) name.error = "Nama wajib diisi"
            else if (phoneNumber.isBlank()) phone.error = "Nomor telepon wajib diisi"
            else if (!address.contains("@")) email.error = "Email tidak valid"
            else {
                if (pendingPhoto != null && !ProfilePhoto.save(requireContext(), pendingPhoto!!)) {
                    notice("Foto profil gagal disimpan")
                    return@button
                }
                Stage2UiState.profilePreview = ProfilePreview(fullName, phoneNumber, address)
                notice("Perubahan profil ditampilkan sebagai pratinjau")
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        preview = null
        super.onDestroyView()
    }
}
